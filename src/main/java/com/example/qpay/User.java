package com.example.qpay;

public class User {

    private int id;
    private String username;
    private String role;
    private int customerId;

    public User(int id, String username, String role, int customerId) {

        this.id = id;
        this.username = username;
        this.role = role;
        this.customerId = customerId;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public int getCustomerId() {
        return customerId;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public boolean isCustomer() {
        return "CUSTOMER".equals(role);
    }
}