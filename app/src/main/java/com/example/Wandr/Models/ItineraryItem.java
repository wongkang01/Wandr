package com.example.Wandr.Models;

    import java.util.ArrayList;
    import java.util.List;
    import java.util.Objects;

    public class ItineraryItem extends BaseItemModel {
        private String location;
        private String priceRange;  // For storing "$", "$$", "$$$", etc.

        public ItineraryItem(String id, String title, String description, double rating,
                            String username, String thumbnail, String location,
                            List<String> tags, String priceRange) {
            validateId(id);
            validateTitle(title);
            validateDescription(description);
            validateRating(rating);

            if (username == null || username.trim().isEmpty()) {
                throw new IllegalArgumentException("Username cannot be null or empty");
            }

            this.owner = new User(username.trim(), id);
            this.thumbnail = thumbnail != null ? thumbnail.trim() : null;
            this.location = location != null ? location.trim() : null;
            this.priceRange = priceRange != null ? priceRange.trim() : "$";
            setTags(new ArrayList<>(tags));

            // Set price to 0 as we're not using it for itineraries
            this.price = 0;
        }

        public String getLocation() {
            return location;
        }

        public void setLocation(String location) {
            this.location = location != null ? location.trim() : null;
        }

        public String getPriceRange() {
            return priceRange;
        }

        public void setPriceRange(String priceRange) {
            this.priceRange = priceRange != null ? priceRange.trim() : "$";
        }

        @Override
        public String toString() {
            return "ItineraryItem{" +
                    "id='" + id + '\'' +
                    ", title='" + title + '\'' +
                    ", location='" + location + '\'' +
                    ", rating=" + rating +
                    ", priceRange=" + priceRange +
                    ", tags=" + tags +
                    '}';
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            if (!super.equals(o)) return false;
            ItineraryItem that = (ItineraryItem) o;
            return Objects.equals(location, that.location) &&
                   Objects.equals(priceRange, that.priceRange);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), location, priceRange);
        }
    }