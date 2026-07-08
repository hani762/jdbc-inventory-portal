package com.inventory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implements core database queries and transaction management using JDBC.
 */
public class InventoryService {

    /**
     * Authenticates a user in the database.
     * @return User object if successful, null otherwise
     */
    public User loginUser(String username, String password) {
        String sql = "SELECT id, username, password, role FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            stmt.setString(2, password);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Database error during login: " + e.getMessage());
        }
        return null;
    }

    /**
     * Registers a new user account.
     * @return true if registration was successful
     */
    public boolean registerUser(String username, String password, String role) {
        String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, role.toUpperCase());
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Database error during registration: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves all items from the inventory.
     */
    public List<Item> getAllItems() {
        List<Item> items = new ArrayList<>();
        String sql = "SELECT id, name, price, quantity FROM inventory";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                items.add(new Item(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("quantity")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Database error retrieving inventory: " + e.getMessage());
        }
        return items;
    }

    /**
     * Inserts a new item into the inventory database (Admin feature).
     */
    public boolean addItem(String name, double price, int quantity) {
        String sql = "INSERT INTO inventory (name, price, quantity) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, name);
            stmt.setDouble(2, price);
            stmt.setInt(3, quantity);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Database error adding item: " + e.getMessage());
            return false;
        }
    }

    /**
     * Increases the quantity of an existing item (Admin feature).
     */
    public boolean restockItem(int itemId, int quantity) {
        String sql = "UPDATE inventory SET quantity = quantity + ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, quantity);
            stmt.setInt(2, itemId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Database error restocking item: " + e.getMessage());
            return false;
        }
    }

    /**
     * Core Transaction Method demonstrating ACID Compliance.
     * Buys a specified quantity of an item under a single transaction.
     * If the inventory update or transaction log fails, the entire transaction is rolled back.
     */
    public boolean purchaseItem(int userId, int itemId, int quantityToBuy) {
        Connection conn = null;
        PreparedStatement checkStmt = null;
        PreparedStatement updateInventoryStmt = null;
        PreparedStatement insertTxStmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConfig.getConnection();
            
            // 1. Disable Auto-Commit to manually control the transaction boundaries
            conn.setAutoCommit(false);

            // 2. Fetch the item to check stock and retrieve price
            String checkSql = "SELECT name, price, quantity FROM inventory WHERE id = ? FOR UPDATE";
            checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, itemId);
            rs = checkStmt.executeQuery();

            if (!rs.next()) {
                System.out.println("Error: Item ID " + itemId + " not found.");
                conn.rollback(); // Rollback and exit
                return false;
            }

            String itemName = rs.getString("name");
            double price = rs.getDouble("price");
            int currentStock = rs.getInt("quantity");

            if (currentStock < quantityToBuy) {
                System.out.println("Error: Insufficient stock for " + itemName + ". Available: " + currentStock);
                conn.rollback(); // Rollback transaction
                return false;
            }

            // 3. Deduct stock from the inventory table
            String updateInventorySql = "UPDATE inventory SET quantity = quantity - ? WHERE id = ?";
            updateInventoryStmt = conn.prepareStatement(updateInventorySql);
            updateInventoryStmt.setInt(1, quantityToBuy);
            updateInventoryStmt.setInt(2, itemId);
            updateInventoryStmt.executeUpdate();

            // 4. Log the transaction details
            double totalCost = price * quantityToBuy;
            String insertTxSql = "INSERT INTO transactions (user_id, item_id, quantity, total_price) VALUES (?, ?, ?, ?)";
            insertTxStmt = conn.prepareStatement(insertTxSql);
            insertTxStmt.setInt(1, userId);
            insertTxStmt.setInt(2, itemId);
            insertTxStmt.setInt(3, quantityToBuy);
            insertTxStmt.setDouble(4, totalCost);
            insertTxStmt.executeUpdate();

            // 5. Commit the transaction if all operations succeeded
            conn.commit();
            System.out.println("Success: Purchased " + quantityToBuy + "x " + itemName + " for Rs. " + totalCost);
            return true;

        } catch (SQLException e) {
            System.err.println("SQLException encountered: " + e.getMessage());
            
            // 6. Rollback the database state in case of any database operations failure
            if (conn != null) {
                try {
                    System.out.println("Database Transaction failed. Rolling back changes to ensure consistency...");
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Rollback failed: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            // Clean up and close JDBC resources
            try {
                if (rs != null) rs.close();
                if (checkStmt != null) checkStmt.close();
                if (updateInventoryStmt != null) updateInventoryStmt.close();
                if (insertTxStmt != null) insertTxStmt.close();
                if (conn != null) {
                    conn.setAutoCommit(true); // Reset connection state before closing
                    conn.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing connection resources: " + e.getMessage());
            }
        }
    }
}
