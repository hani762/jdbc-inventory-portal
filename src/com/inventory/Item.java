package com.inventory;

/**
 * Entity class representing an item in the store's inventory.
 */
public class Item {
    private final int id;
    private final String name;
    private final double price;
    private final int quantity;

    public Item(int id, String name, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }
}
