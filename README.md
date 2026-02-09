# 🚀 GoAuth: High-Performance Minecraft Authentication

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)
![Go](https://img.shields.io/badge/Go-1.24-blue?style=for-the-badge&logo=go)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker)
![Redis](https://img.shields.io/badge/Redis-Cache-red?style=for-the-badge&logo=redis)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)

**GoAuth**, Minecraft sunucuları (Paper/Velocity) için tasarlanmış; ölçeklenebilir, mikroservis mimarili ve son derece hızlı bir kimlik doğrulama sistemidir.

Geleneksel pluginlerin aksine, veritabanı işlemlerini Java ana iş parçacığında (Main Thread) **yapmaz**. Tüm ağır yükü (Hashing, SQL I/O) **Go Backend** servisine yıkar ve iletişim için **NATS** mesajlaşma sistemini kullanır.

## 🌟 Özellikler

* **⚡ Şimşek Hızında:** Redis önbellekleme sayesinde anlık veri okuma ve "Session" yönetimi.
* **🛡️ Asenkron Mimari:** NATS (Request-Reply) kullanarak sunucuda **0 Lag** (TPS düşüşü yaşanmaz).
* **🔒 Yüksek Güvenlik:** Şifreler `bcrypt` algoritması ile izole edilmiş Go servisinde hashlenir.
* **🐳 Docker Ready:** Tek komutla (`docker-compose up`) tüm altyapı (MySQL, Redis, NATS, Go API) ayağa kalkar.
* **🔄 Ölçeklenebilir:** Birden fazla Minecraft sunucusu (Lobi, SkyBlock, Towny) aynı backend'e bağlanabilir.

## 🏗️ Mimari Tasarım

Sistem, modern mikroservis prensipleriyle çalışır:

```mermaid
graph LR
    Client[Paper Plugin] -- NATS (JSON) --> Backend[Go Service]
    Backend -- Read/Write --> Cache[(Redis Cache)]
    Backend -- Persist --> DB[(MySQL Database)]
```