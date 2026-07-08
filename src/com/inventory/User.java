package com.inventory;

/**
 * Entity class representing a User inside the system.
 */
public class User {
    private final int id;
    private final String username;
    private final String password;
    private final String role; // 'ADMIN' or 'CUSTOMER'

    public User(int id, String username, String password, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }
}
