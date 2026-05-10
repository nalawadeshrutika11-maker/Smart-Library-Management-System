package com.example.smartlibrary.model;

public class User {
    private String id, name, email, phone, uid;

    public User() {}

    public String getId() { return id != null ? id : ""; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name != null ? name : ""; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email != null ? email : ""; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone != null ? phone : ""; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getUid() { return uid != null ? uid : ""; }
    public void setUid(String uid) { this.uid = uid; }
}