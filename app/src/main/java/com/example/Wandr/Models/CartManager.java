package com.example.Wandr.Models;

import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static CartManager instance;
    private List<CartItem> cartItems;
    private List<CartUpdateListener> listeners;

    private CartManager() {
        cartItems = new ArrayList<>();
        listeners = new ArrayList<>();
    }

    public static CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public interface CartUpdateListener {
        void onCartUpdated();
    }

    public void addListener(CartUpdateListener listener) {
        listeners.add(listener);
    }

    public void removeListener(CartUpdateListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (CartUpdateListener listener : listeners) {
            listener.onCartUpdated();
        }
    }

    public void addItem(Product product) {
        CartItem existingItem = findCartItem(product);
        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + 1);
        } else {
            cartItems.add(new CartItem(product, 1));
        }
        notifyListeners();
    }

    public void addItemWithQuantity(Product product, int quantity) {
        CartItem existingItem = findCartItem(product);
        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
        } else {
            cartItems.add(new CartItem(product, quantity));
        }
        notifyListeners();
    }

    public void removeItem(Product product) {
        CartItem item = findCartItem(product);
        if (item != null) {
            cartItems.remove(item);
            notifyListeners();
        }
    }

    public void updateQuantity(Product product, int quantity) {
        CartItem item = findCartItem(product);
        if (item != null) {
            if (quantity <= 0) {
                cartItems.remove(item);
            } else {
                item.setQuantity(quantity);
            }
            notifyListeners();
        }
    }

    private CartItem findCartItem(Product product) {
        for (CartItem item : cartItems) {
            if (item.getProduct().getId().equals(product.getId())) {
                return item;
            }
        }
        return null;
    }

    public List<CartItem> getCartItems() {
        return new ArrayList<>(cartItems);
    }

    public void clearCart() {
        cartItems.clear();
        notifyListeners();
    }

    public int getItemCount() {
        int count = 0;
        for (CartItem item : cartItems) {
            count += item.getQuantity();
        }
        return count;
    }

    public double getTotalPrice() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getTotalPrice();
        }
        return total;
    }

    public double getTotalConvertedPrice() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getTotalConvertedPrice();
        }
        return total;
    }
} 