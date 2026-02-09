package main

import (
	"context"
	"encoding/json"
	"log"
	"time"

	"github.com/nats-io/nats.go"
	"github.com/redis/go-redis/v9"
	"golang.org/x/crypto/bcrypt"
	"gorm.io/driver/mysql"
	"gorm.io/gorm"
)

type User struct {
	ID           uint   `gorm:"primaryKey"`
	Username     string `gorm:"uniqueIndex;size:16"`
	PasswordHash string
}

type AuthPacket struct {
	Username string `json:"username"`
	Password string `json:"password"`
}

var (
	db  *gorm.DB
	rdb *redis.Client
	ctx = context.Background()
)

func main() {
	dsn := "root:root_password@tcp(auth-mysql:3306)/server_auth?charset=utf8mb4&parseTime=True&loc=Local"
	var err error
	db, err := gorm.Open(mysql.Open(dsn), &gorm.Config{})
	if err != nil {
		log.Fatal("MySQL bağlantısı başarısız.")
	}
	db.AutoMigrate(&User{})

	rdb = redis.NewClient(&redis.Options{Addr: "auth-redis:6379"})
	nc, _ := nats.Connect("nats://auth-nats:4222")

	log.Println("Backend hazır, NATS dinleniyor...")

	nc.Subscribe("auth.login", func(m *nats.Msg) {
		var p AuthPacket
		json.Unmarshal(m.Data, &p)

		var user User
		if err := db.Where("username = ?", p.Username).First(&user).Error; err != nil {
			nc.Publish(m.Reply, []byte("USER_NOT_FOUND"))
			return
		}

		if err := bcrypt.CompareHashAndPassword([]byte(user.PasswordHash), []byte(p.Password)); err != nil {
			nc.Publish(m.Reply, []byte("WRONG_PASSWORD"))
		}

		rdb.Set(ctx, "session:"+p.Username, "true", time.Hour)
		nc.Publish(m.Reply, []byte("SUCCESS"))
	})

	nc.Subscribe("auth.register", func(msg *nats.Msg) {
		var p AuthPacket
		json.Unmarshal(msg.Data, &p)

		hash, _ := bcrypt.GenerateFromPassword([]byte(p.Password), bcrypt.DefaultCost)
		user := User{Username: p.Username, PasswordHash: string(hash)}

		if err := db.Create(&user).Error; err != nil {
			nc.Publish(msg.Reply, []byte("ALREADY_EXISTS"))
			return
		}

		rdb.Set(ctx, "session:"+p.Username, "true", time.Hour)
		nc.Publish(msg.Reply, []byte("SUCCESS"))
	})

	select {}
}
