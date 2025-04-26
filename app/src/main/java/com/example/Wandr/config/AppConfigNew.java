package com.example.Wandr.config;

import com.example.Wandr.R;
import com.example.Wandr.navigation.NavigationItem;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class AppConfigNew {
    // === Instance fields (all final) ===
    private final String token;
    private final String apiUrl;
    private final Map<Integer, Integer> selectedIcons;
    private final Map<Integer, Integer> unselectedIcons;

    // Private constructor: only Builder can call
    private AppConfigNew(Builder b) {
        this.token           = b.token;
        this.apiUrl          = b.apiUrl;
        this.selectedIcons   = Collections.unmodifiableMap(new HashMap<>(b.selectedIcons));
        this.unselectedIcons = Collections.unmodifiableMap(new HashMap<>(b.unselectedIcons));
    }

    // === Public getters ===
    public String getToken() {
        return token;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public Map<Integer, Integer> getSelectedIcons() {
        return selectedIcons;
    }

    public Map<Integer, Integer> getUnselectedIcons() {
        return unselectedIcons;
    }

    // === Builder entry point ===
    public static Builder builder() {
        return new Builder();
    }

    // === Builder class ===
    public static final class Builder {
        private String token;
        private String apiUrl;
        private final Map<Integer, Integer> selectedIcons   = new HashMap<>();
        private final Map<Integer, Integer> unselectedIcons = new HashMap<>();

        private Builder() {
            // optional: set hard‐coded defaults here,
            // or force callers to call initDefaults() explicitly
        }

        /** Pre-loads the same defaults you had in your static initializer. */
        public Builder initDefaults() {
            // Your JWT:
            this.token  = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJLRTFwdDJhcVlZaHRYb05QeE9HVUxYM2ZuNVgyIiwiZW1haWwiOiJ3b25uYXR1bjEwQGdtYWlsLmNvbSJ9.Vetno3kTuQxE_ZxvlVD3qWPYo-iWl0GQ_A9gguacb00";
            this.apiUrl = "http://34.87.159.201:8080";

            // Home
            addSelectedIcon(NavigationItem.HOME.getMenuItemId(),       R.drawable.home_48px_filled);
            addUnselectedIcon(NavigationItem.HOME.getMenuItemId(),     R.drawable.home_48px);

            // Explore
            addSelectedIcon(NavigationItem.EXPLORE.getMenuItemId(),    R.drawable.search_48px_filled);
            addUnselectedIcon(NavigationItem.EXPLORE.getMenuItemId(),  R.drawable.search_48px);

            // Upload
            addSelectedIcon(NavigationItem.UPLOAD.getMenuItemId(),     R.drawable.add_48px_filled);
            addUnselectedIcon(NavigationItem.UPLOAD.getMenuItemId(),   R.drawable.add_48px);

            // Shop
            addSelectedIcon(NavigationItem.SHOP.getMenuItemId(),       R.drawable.shopping_cart_48px_filled);
            addUnselectedIcon(NavigationItem.SHOP.getMenuItemId(),     R.drawable.shopping_cart_48px);

            // Profile
            addSelectedIcon(NavigationItem.PROFILE.getMenuItemId(),    R.drawable.person_48px_filled);
            addUnselectedIcon(NavigationItem.PROFILE.getMenuItemId(),  R.drawable.person_48px);

            return this;
        }

        public Builder setToken(String token) {
            this.token = token;
            return this;
        }

        public Builder setApiUrl(String apiUrl) {
            this.apiUrl = apiUrl;
            return this;
        }

        public Builder addSelectedIcon(int menuItemId, int drawableRes) {
            this.selectedIcons.put(menuItemId, drawableRes);
            return this;
        }

        public Builder addUnselectedIcon(int menuItemId, int drawableRes) {
            this.unselectedIcons.put(menuItemId, drawableRes);
            return this;
        }

        public AppConfigNew build() {
            // Optional: validate required fields
            if (token == null || apiUrl == null) {
                throw new IllegalStateException("token and apiUrl must be provided");
            }
            return new AppConfigNew(this);
        }
    }
}