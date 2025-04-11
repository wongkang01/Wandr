package com.example.Wandr.Models;

import java.util.ArrayList;
import java.util.List;

/**
 * Base interface for all items in the application.
 * Provides common functionality that all items should implement.
 */
public interface ItemInterface {
    /**
     * Get the unique identifier for this item
     * @return the item's ID
     */
    String getId();

    /**
     * Get the title of this item
     * @return the item's title
     */
    String getTitle();

    /**
     * Get the description of this item
     * @return the item's description
     */
    String getDescription();

    /**
     * Get the thumbnail URL for this item
     * @return the thumbnail URL
     */
    String getThumbnail();

    /**
     * Get the location of this item
     * @return the item's location
     */
    String getLocation();

    /**
     * Get the owner of this item
     * @return the owner user
     */
    User getOwner();

    /**
     * Get the tags associated with this item
     * @return list of tags
     */
    List<String> getTags();

    /**
     * Get the rating of this item
     * @return the rating value (0-5)
     */
    double getRating();

    /**
     * Get the price of this item
     * @return the price value
     */
    double getPrice();

    /**
     * Get the username associated with this item
     * @return the username
     */
    String getUsername();
} 