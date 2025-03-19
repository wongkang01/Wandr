package com.example.Wandr.Models;

import java.util.ArrayList;

interface ItemInterface {
    String getId();

    String getTitle();

    String getDescription();

    ArrayList<String> getTags();

    String getThumbnail();

    double getPrice();

    double getRating();

    User getOwner();

    class User {
        public String username, uuid;
        User(String username, String uuid) {
            this.username = username;
            this.uuid = uuid;
        }
    }

}
