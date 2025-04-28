package com.example.Wandr.Models;

/**
 * Interface for items that have a location.
 * Extends the base ItemInterface to add location functionality.
 */
public interface LocatedItemInterface extends ItemInterface {
    /**
     * Get the location of this item
     * @return the location string
     */
    String getLocation();
    
    /**
     * Set the location for this item
     * @param location the new location string
     */
    void setLocation(String location);
} 