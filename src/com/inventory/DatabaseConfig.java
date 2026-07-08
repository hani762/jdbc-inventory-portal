package com.inventory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.SQLException;

/**
 * Handles database configuration, JDBC Connection, and automatic database/schema initialization.
 */
public class DatabaseConfig {
    
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/inventory_db?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    /**
     * Attempts to establish a JDBC Connection to the MySQL database.
     * If the database does not exist, it will automatically initialize it.
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found in classpath.");
        }
        
        try {
            // Try connecting directly to the database
            return DriverManager.getConnection(DB_URL, USER, PASSWORD);
        } catch (SQLException e) {
            // MySQL error code 1049 corresponds to "Unknown database"
            if (e.getErrorCode() == 1049 || e.getMessage().contains("Unknown database")) {
                initializeDatabase();
                return DriverManager.getConnection(DB_URL, USER, PASSWORD);
            } else {
                throw e;
            }
        }
    }

    /**
     * Automatically creates the database and initializes tables and seed data if missing.
     */
    private static void initializeDatabase() {
        System.out.println("\n[System] Database 'inventory_db' not found. Initializing database and schemas...");
        try (Connection conn = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            
            // 1. Create DB
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS inventory_db");
            stmt.executeUpdate("USE inventory_db");
            
            // 2. Create Users Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users (" +
                "  id INT AUTO_INCREMENT PRIMARY KEY," +
                "  username VARCHAR(50) UNIQUE NOT NULL," +
                "  password VARCHAR(50) NOT NULL," +
                "  role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'CUSTOMER'))" +
                ")"
            );
            
            // 3. Create Inventory Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS inventory (" +
                "  id INT AUTO_INCREMENT PRIMARY KEY," +
                "  name VARCHAR(100) UNIQUE NOT NULL," +
                "  price DECIMAL(10,2) NOT NULL," +
                "  quantity INT NOT NULL CHECK (quantity >= 0)" +
                ")"
            );
            
            // 4. Create Transactions Table
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS transactions (" +
                "  id INT AUTO_INCREMENT PRIMARY KEY," +
                "  user_id INT NOT NULL," +
                "  item_id INT NOT NULL," +
                "  quantity INT NOT NULL CHECK (quantity > 0)," +
                "  total_price DECIMAL(10,2) NOT NULL," +
                "  transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE," +
                "  FOREIGN KEY (item_id) REFERENCES inventory(id) ON DELETE CASCADE" +
                ")"
            );
            
            // 5. Seed Users
            stmt.executeUpdate(
                "INSERT INTO users (username, password, role) " +
                "SELECT 'admin', 'admin123', 'ADMIN' " +
                "WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin')"
            );
            stmt.executeUpdate(
                "INSERT INTO users (username, password, role) " +
                "SELECT 'customer', 'customer123', 'CUSTOMER' " +
                "WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'customer')"
            );
            
            // 6. Seed Items
            stmt.executeUpdate(
                "INSERT INTO inventory (name, price, quantity) " +
                "SELECT 'Mechanical Keyboard', 2499.00, 15 " +
                "WHERE NOT EXISTS (SELECT 1 FROM inventory WHERE name = 'Mechanical Keyboard')"
            );
            stmt.executeUpdate(
                "INSERT INTO inventory (name, price, quantity) " +
                "SELECT 'Wireless Gaming Mouse', 1299.00, 30 " +
                "WHERE NOT EXISTS (SELECT 1 FROM inventory WHERE name = 'Wireless Gaming Mouse')"
            );
            stmt.executeUpdate(
                "INSERT INTO inventory (name, price, quantity) " +
                "SELECT '27-inch IPS Monitor', 14500.00, 10 " +
                "WHERE NOT EXISTS (SELECT 1 FROM inventory WHERE name = '27-inch IPS Monitor')"
            );
            
            System.out.println("[System] Database initialization completed successfully!");
        } catch (SQLException e) {
            System.err.println("[System Error] Failed to initialize database schemas: " + e.getMessage());
        }
    }
}
