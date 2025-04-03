package com.example.Wandr.Models;

public class CartItem {
    private Product product;
    private int quantity;

    // Empty constructor for Firestore
    public CartItem() {}

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    // Getters and Setters
    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getTotalPrice() {
        return product.getPrice() * quantity;
    }

    public double getTotalConvertedPrice() {
        return product.getConvertedPrice() > 0 ? 
            product.getConvertedPrice() * quantity : 
            product.getPrice() * quantity;
    }
} 