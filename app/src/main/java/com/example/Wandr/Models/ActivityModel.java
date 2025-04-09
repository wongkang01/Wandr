package com.example.Wandr.Models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ActivityModel extends BaseItemModel {
    private String location;
    private String locationLink;

    // Constructor
    public ActivityModel(@NonNull User owner, @NonNull String activity_id, @NonNull String title, @NonNull List<String> tags,
                         @NonNull String description, @NonNull String location,
                         @Nullable String location_link, double rating,
                         double price, @Nullable String thumbnail) {
        validateOwner(owner);
        validateId(activity_id);
        validateTitle(title);
        validateDescription(description);
        validateRating(rating);
        validatePrice(price);
        
        this.location = location != null ? location.trim() : null;
        this.locationLink = location_link != null ? location_link.trim() : null;
        this.thumbnail = thumbnail != null ? thumbnail.trim() : null;
        setTags(new ArrayList<>(tags));
    }

    // Empty constructor for serialization
    public ActivityModel() {
        super();
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location != null ? location.trim() : null;
    }

    public String getLocationLink() {
        return locationLink;
    }

    public void setLocationLink(String locationLink) {
        this.locationLink = locationLink != null ? locationLink.trim() : null;
    }

    @Override
    public String toString() {
        return "ActivityModel{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", location='" + location + '\'' +
                ", locationLink='" + locationLink + '\'' +
                ", rating=" + rating +
                ", price=" + price +
                ", tags=" + tags +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ActivityModel that = (ActivityModel) o;
        return Objects.equals(location, that.location) &&
               Objects.equals(locationLink, that.locationLink);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), location, locationLink);
    }

    @Override
    public String getUsername() {
        return owner.getUsername();
    }
}