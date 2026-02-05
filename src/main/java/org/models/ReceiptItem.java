package org.models;

import java.io.Serializable;

public class ReceiptItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private String productName;
    private double price;
    private int quantity;

    public ReceiptItem(String productName, double price, int quantity) {
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
    }

    public String getProductName() {
        return productName;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return String.format("%s - %.2f x %d = %.2f", productName, price, quantity, price * quantity);
    }
}
