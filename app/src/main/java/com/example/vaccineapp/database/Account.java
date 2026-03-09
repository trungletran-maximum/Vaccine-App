package com.example.vaccineapp.database;

public class Account {
    public int id;
    public String username;
    public String password;
    public String fullname;

    public Account(int id, String username, String password, String fullname){
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullname = fullname;
    }
}
