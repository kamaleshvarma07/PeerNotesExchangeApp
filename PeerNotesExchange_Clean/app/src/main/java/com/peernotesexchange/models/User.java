package com.peernotesexchange.models;

public class User {
    private int id;
    private String fullName;
    private String email;
    private String password;
    private String joinDate;

    public User() {}

    public User(int id, String fullName, String email, String password, String joinDate) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.joinDate = joinDate;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getJoinDate() { return joinDate; }
    public void setJoinDate(String joinDate) { this.joinDate = joinDate; }
}
