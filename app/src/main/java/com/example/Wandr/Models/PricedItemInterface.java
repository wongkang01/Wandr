package com.example.Wandr.Models;

/**
 * Interface for items that have a price.
 * Extends the base ItemInterface to add pricing functionality.
 */
public interface PricedItemInterface extends ItemInterface {
    /**
     * Get the price of this item
     * @return the price value
     */
    double getPrice();
    
    /**
     * Set the price for this item
     * @param price the new price value
     */
    void setPrice(double price);
} 