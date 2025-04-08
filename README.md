# Wandr Android Application

## Overview
Wandr is an Android application that helps users discover and share activities. The app features a modern UI with smooth animations, gesture-based navigation, and social features like sharing and commenting.

## Project Structure

### Activities
- `ActPageActivity`: Displays detailed information about an activity
  - Handles image loading, user interactions, and data display
  - Implements swipe gestures for navigation
  - Supports double-tap to like functionality
  - Manages comments and sharing features

- `MainActivity`: Main container activity
  - Manages navigation between fragments
  - Handles bottom navigation
  - Implements swipe gestures for fragment navigation

- `AuthActivity`: Handles user authentication
  - Login functionality
  - Firebase authentication integration

- `LandingActivity`: Initial activity for non-authenticated users
  - Welcome screen
  - Login/Signup options

- `SignupActivity`: User registration
  - New user account creation
  - Firebase integration

### Fragments
- `HomePageFragment`: Main home screen
  - User profile information
  - Logout functionality
  - Swipe navigation to ActPageActivity

- `ProfilePageFragment`: User profile management
- `ShopPageFragment`: Shopping interface
- `UsersPageFragment`: User discovery
- `ExplorePageFragment`: Activity exploration
- `UploadPageFragment`: Content creation

### Models
- `ActivityModel`: Core activity data structure
- `Comment`: Comment data structure
- `User`: User profile data
- `ActivityItem`: Activity list item data
- `ItineraryModel`: Travel itinerary data
- `BaseItemModel`: Base class for list items

### Utils
- `SwipeGestureListener`: Handles swipe gestures
  - Threshold: 50dp
  - Velocity threshold: 50
  - Supports left/right swipe detection

- `ImageLoader`: Image loading utility

## View IDs

### Activity Act Page (activity_act_page.xml)
- Root: `clMain` (CoordinatorLayout)
- Image: `ivActivity`
- User Avatar: `ivUserAvatar`
- Location: `tvLocation`
- Tags Container: `llTagsContainer`
- Stars: `star_1` through `star_5`
- Price Icons: `price_icon_1` through `price_icon_3`
- Description: `tvDescription`
- Back Button: `btnBack`
- Like Button: `btnLikeBottom`
- Share Button: `btnShareBottom`
- Comments: `rvComments`

### Home Page (fragment_home_page.xml)
- Root: `rootLayout`
- Display Name: `displayName`
- Logout Button: `logoutButton`

## Drawable Resources
- `arrow_back_24px`: Back navigation
- `location_on_24px`: Location indicator
- `tag_24px`: Tag indicator
- `star_empty_24px`: Empty rating
- `star_filled_24px`: Filled rating
- `attach_money_24px`: Price indicator
- `attach_money_outline_24px`: Empty price indicator
- `favorite_filled_24px`: Liked state
- `favoritel_24px`: Unliked state
- `share_24px`: Share action
- `person_48px`: Default avatar

## Animations
- `slide_in_right`: Right-to-left slide in
- `slide_out_left`: Left-to-right slide out
- `slide_in_left`: Left-to-right slide in
- `slide_out_right`: Right-to-left slide out

## Development Guidelines

### Branch Strategy
1. `main`: Production-ready code
2. `develop`: Integration branch for features
3. Feature branches: `feature/feature-name`
4. Bug fixes: `bugfix/bug-name`
5. Releases: `release/version-number`

### Code Style
- Follow Android Studio's default code style
- Use meaningful variable and method names
- Add comments for complex logic
- Keep methods focused and concise
- Use lambda expressions where appropriate

### Git Workflow
1. Create feature branch from `develop`
2. Make changes and commit with descriptive messages
3. Push changes and create pull request
4. Code review and merge to `develop`
5. Regular merges from `develop` to `main` for releases

### Testing
- Unit tests for business logic
- UI tests for critical user flows
- Manual testing for gesture interactions
- Test on multiple Android versions

### Performance Considerations
- Use Glide for image loading
- Implement proper view recycling
- Handle configuration changes
- Manage memory efficiently
- Optimize layout hierarchies

### Security
- Store sensitive data in SharedPreferences
- Use Firebase Authentication
- Implement proper input validation
- Handle permissions appropriately

## Dependencies
- Firebase Authentication
- Glide for image loading
- Material Design components
- AndroidX libraries
- RecyclerView for lists
- CardView for UI elements

## Setup Instructions
1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Add Firebase configuration
5. Build and run

## Contributing
1. Fork the repository
2. Create feature branch
3. Make changes
4. Submit pull request
5. Wait for review

## Contact
For questions or issues, contact the development team.

# Wandr Database Schema

This document outlines the complete database schema for the Wandr travel application, covering activities, user management, account settings, and shop functionality.

## Table of Contents
1. [Users Table](#users-table)
2. [User Settings Table](#user-settings-table)
3. [Activities Table](#activities-table)
4. [Activity Tags Table](#activity-tags-table)
5. [Activity Media Table](#activity-media-table)
6. [Comments Table](#comments-table)
7. [Likes Table](#likes-table)
8. [Products Table](#products-table)
9. [Cart Table](#cart-table)
10. [Cart Items Table](#cart-items-table)
11. [User Stats Table](#user-stats-table)
12. [User Follows Table](#user-follows-table)

## Users Table
```sql
CREATE TABLE users (
    uuid VARCHAR(36) PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    name VARCHAR(100),
    profile_picture_url TEXT,
    bio TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## User Settings Table
```sql
CREATE TABLE user_settings (
    user_uuid VARCHAR(36) PRIMARY KEY REFERENCES users(uuid),
    push_notifications_enabled BOOLEAN DEFAULT true,
    email_notifications_enabled BOOLEAN DEFAULT true,
    trip_updates_enabled BOOLEAN DEFAULT true,
    social_updates_enabled BOOLEAN DEFAULT true,
    marketing_notifications_enabled BOOLEAN DEFAULT false,
    biometric_auth_enabled BOOLEAN DEFAULT false,
    language VARCHAR(10) DEFAULT 'en',
    theme VARCHAR(20) DEFAULT 'light',
    currency VARCHAR(3) DEFAULT 'USD',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Activities Table
```sql
CREATE TABLE activities (
    activity_id VARCHAR(36) PRIMARY KEY,
    user_uuid VARCHAR(36) REFERENCES users(uuid),
    title VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    location VARCHAR(200) NOT NULL,
    location_link TEXT,
    rating DECIMAL(2,1) CHECK (rating >= 0 AND rating <= 5),
    price DECIMAL(10,2) NOT NULL,
    thumbnail_url TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Activity Tags Table
```sql
CREATE TABLE activity_tags (
    activity_id VARCHAR(36) REFERENCES activities(activity_id),
    tag VARCHAR(50) NOT NULL,
    PRIMARY KEY (activity_id, tag)
);
```

## Activity Media Table
```sql
CREATE TABLE activity_media (
    media_id VARCHAR(36) PRIMARY KEY,
    activity_id VARCHAR(36) REFERENCES activities(activity_id),
    media_type VARCHAR(10) NOT NULL CHECK (media_type IN ('image', 'video')),
    media_url TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Comments Table
```sql
CREATE TABLE comments (
    comment_id VARCHAR(36) PRIMARY KEY,
    activity_id VARCHAR(36) REFERENCES activities(activity_id),
    user_uuid VARCHAR(36) REFERENCES users(uuid),
    text TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Likes Table
```sql
CREATE TABLE likes (
    activity_id VARCHAR(36) REFERENCES activities(activity_id),
    user_uuid VARCHAR(36) REFERENCES users(uuid),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (activity_id, user_uuid)
);
```

## Products Table
```sql
CREATE TABLE products (
    product_id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    image_url TEXT,
    stock_quantity INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Cart Table
```sql
CREATE TABLE cart (
    cart_id VARCHAR(36) PRIMARY KEY,
    user_uuid VARCHAR(36) REFERENCES users(uuid),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Cart Items Table
```sql
CREATE TABLE cart_items (
    cart_id VARCHAR(36) REFERENCES cart(cart_id),
    product_id VARCHAR(36) REFERENCES products(product_id),
    quantity INTEGER NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (cart_id, product_id)
);
```

## User Stats Table
```sql
CREATE TABLE user_stats (
    user_uuid VARCHAR(36) PRIMARY KEY REFERENCES users(uuid),
    followers_count INTEGER DEFAULT 0,
    following_count INTEGER DEFAULT 0,
    activities_count INTEGER DEFAULT 0,
    likes_count INTEGER DEFAULT 0,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## User Follows Table
```sql
CREATE TABLE user_follows (
    follower_uuid VARCHAR(36) REFERENCES users(uuid),
    following_uuid VARCHAR(36) REFERENCES users(uuid),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (follower_uuid, following_uuid)
);
```

## Schema Overview

This schema design supports the following features:

1. **User Management**
   - User profiles and authentication
   - User settings and preferences
   - User statistics and social connections

2. **Activities**
   - Activity creation and management
   - Media attachments (images and videos)
   - Tags and categorization
   - Comments and likes
   - Location information

3. **Shop Functionality**
   - Product management
   - Shopping cart
   - Cart items and quantities

4. **Social Features**
   - Following/followers system
   - Activity interactions
   - User statistics tracking

All tables include appropriate timestamps for tracking creation and updates, and proper foreign key relationships to maintain data integrity.
