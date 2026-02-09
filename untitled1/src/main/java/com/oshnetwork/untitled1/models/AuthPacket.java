package com.oshnetwork.untitled1.models;

public class AuthPacket {
    private String username;
    private String password;

    // Boş constructor (Gson için gerekli)
    public AuthPacket() {}

    // Parametreli constructor
    public AuthPacket(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Getter ve Setter metotları
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}