package com.example.Wandr.Models;

/**
 * Interface for items that can be rated.
 * Extends the base ItemInterface to add rating functionality.
 */
public interface RatedItemInterface extends ItemInterface {
    /**
     * Get the rating of this item
     * @return the rating value (0-5)
     */
    double getRating();
    
    /**
     * Set the rating for this item
     * @param rating the new rating value (0-5)
     */
    void setRating(double rating);
} 