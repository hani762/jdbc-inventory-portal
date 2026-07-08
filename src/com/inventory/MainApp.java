package com.inventory;

import java.util.List;
import java.util.Scanner;

/**
 * Main console application runner. Presents menus, collects inputs, and calls services.
 */
public class MainApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static final InventoryService service = new InventoryService();
    private static User currentUser = null;

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("      INVENTORY & TRANSACTION PORTAL (JDBC)       ");
        System.out.println("==================================================");

        boolean running = true;
        while (running) {
            if (currentUser == null) {
                running = showLoginMenu();
            } else if (currentUser.isAdmin()) {
                showAdminMenu();
            } else {
                showCustomerMenu();
            }
        }
        System.out.println("Thank you for using the Inventory & Transaction Portal!");
    }

    private static boolean showLoginMenu() {
        System.out.println("\n--- Welcome Menu ---");
        System.out.println("1. Login");
        System.out.println("2. Register New Customer Account");
        System.out.println("3. Exit");
        System.out.print("Select an option: ");
        
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                performLogin();
                break;
            case "2":
                performRegistration();
                break;
            case "3":
                return false;
            default:
                System.out.println("Invalid option. Please enter 1, 2, or 3.");
        }
        return true;
    }

    private static void performLogin() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password: ");
        String password = scanner.nextLine().trim();

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Username and password cannot be empty.");
            return;
        }

        User user = service.loginUser(username, password);
        if (user != null) {
            currentUser = user;
            System.out.println("Login successful! Welcome, " + currentUser.getUsername() + " (" + currentUser.getRole() + ").");
        } else {
            System.out.println("Invalid username or password. Please try again.");
        }
    }

    private static void performRegistration() {
        System.out.print("Enter new username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter new password: ");
        String password = scanner.nextLine().trim();

        if (username.isEmpty() || password.isEmpty()) {
            System.out.println("Username and password cannot be empty.");
            return;
        }

        boolean success = service.registerUser(username, password, "CUSTOMER");
        if (success) {
            System.out.println("Registration successful! You can now log in.");
        } else {
            System.out.println("Registration failed. Username may already exist.");
        }
    }

    private static void showCustomerMenu() {
        System.out.println("\n--- Customer Portal ---");
        System.out.println("1. View Available Products");
        System.out.println("2. Purchase Product");
        System.out.println("3. Logout");
        System.out.print("Select an option: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                displayInventory();
                break;
            case "2":
                performPurchase();
                break;
            case "3":
                logout();
                break;
            default:
                System.out.println("Invalid option. Enter 1, 2, or 3.");
        }
    }

    private static void showAdminMenu() {
        System.out.println("\n--- Administrative Portal ---");
        System.out.println("1. View Full Inventory");
        System.out.println("2. Add New Product");
        System.out.println("3. Restock Existing Product");
        System.out.println("4. Logout");
        System.out.print("Select an option: ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                displayInventory();
                break;
            case "2":
                performAddNewItem();
                break;
            case "3":
                performRestock();
                break;
            case "4":
                logout();
                break;
            default:
                System.out.println("Invalid option. Enter 1, 2, 3, or 4.");
        }
    }

    private static void displayInventory() {
        List<Item> items = service.getAllItems();
        if (items.isEmpty()) {
            System.out.println("No items found in the inventory database.");
            return;
        }

        System.out.println("\n=======================================================");
        System.out.printf("%-5s | %-25s | %-10s | %-8s\n", "ID", "Product Name", "Price (Rs)", "Stock");
        System.out.println("-------------------------------------------------------");
        for (Item item : items) {
            System.out.printf("%-5d | %-25s | Rs. %-7.2f | %-8d\n",
                    item.getId(), item.getName(), item.getPrice(), item.getQuantity());
        }
        System.out.println("=======================================================");
    }

    private static void performPurchase() {
        displayInventory();
        System.out.print("Enter Product ID to purchase: ");
        int itemId = readIntegerInput();
        if (itemId == -1) return;

        System.out.print("Enter Quantity to purchase: ");
        int qty = readIntegerInput();
        if (qty <= 0) {
            System.out.println("Invalid quantity. Must buy 1 or more.");
            return;
        }

        System.out.println("Initializing secure database transaction...");
        boolean success = service.purchaseItem(currentUser.getId(), itemId, qty);
        if (success) {
            System.out.println("Transaction completed successfully.");
        } else {
            System.out.println("Transaction failed. System state rolled back safely.");
        }
    }

    private static void performAddNewItem() {
        System.out.print("Enter Product Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Product name cannot be empty.");
            return;
        }

        System.out.print("Enter Price (Rs.): ");
        double price = readDoubleInput();
        if (price < 0) {
            System.out.println("Invalid price.");
            return;
        }

        System.out.print("Enter Initial Stock Quantity: ");
        int stock = readIntegerInput();
        if (stock < 0) {
            System.out.println("Invalid stock quantity.");
            return;
        }

        boolean success = service.addItem(name, price, stock);
        if (success) {
            System.out.println("Product '" + name + "' added successfully!");
        } else {
            System.out.println("Failed to add product. (Name may already exist)");
        }
    }

    private static void performRestock() {
        displayInventory();
        System.out.print("Enter Product ID to restock: ");
        int itemId = readIntegerInput();
        if (itemId == -1) return;

        System.out.print("Enter Quantity to add to stock: ");
        int qty = readIntegerInput();
        if (qty <= 0) {
            System.out.println("Restock quantity must be positive.");
            return;
        }

        boolean success = service.restockItem(itemId, qty);
        if (success) {
            System.out.println("Stock updated successfully!");
        } else {
            System.out.println("Failed to update stock. Verify the Product ID.");
        }
    }

    private static void logout() {
        currentUser = null;
        System.out.println("Logged out successfully.");
    }

    // Helper inputs reading to prevent Scanner crash on bad formats
    private static int readIntegerInput() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Input must be a valid integer.");
            return -1;
        }
    }

    private static double readDoubleInput() {
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Error: Input must be a valid number.");
            return -1.0;
        }
    }
}
