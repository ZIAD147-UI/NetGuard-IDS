/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
 

/**
 *
 * @author ziad
 */
package com.netguard.model;

public class User {

    private int    id;
    private String username;
    private String passwordHash;

    public User() {}

    public User(int id, String username, String passwordHash) {
        this.id           = id;
        this.username     = username;
        this.passwordHash = passwordHash;
    }

    public int    getId()           { return id; }
    public String getUsername()     { return username; }
    public String getPasswordHash() { return passwordHash; }

    public void setId(int id)                     { this.id = id; }
    public void setUsername(String username)       { this.username = username; }
    public void setPasswordHash(String hash)       { this.passwordHash = hash; }

    @Override
    public String toString() {
        return "User{id=" + id + ", username=" + username + "}";
    }
}
