package com.example.Wandr.Models;

import java.util.List;

interface ItemInterface {
    String getId();
    String getTitle();

    void setTitle(String title);
    List<String> getTags();
    void setTags(List<String> tags);

    String getDescription();
    String getLocation();
    String getLocationLink();
    double getRating();
    double getPrice();
    String getCoverPhoto();

}
