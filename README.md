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

# Wandr Activities Catalog

This document provides a comprehensive list of activities available in the Wandr application. Each activity includes key details such as title, description, location, price, and visual representation.

## Activities List

### 1. Eiffel Tower Climb
- **Activity ID**: 2
- **Description**: Join us for an exciting climb to view Paris's most iconic landmark, the Eiffel Tower.
- **Location**: Av. Gustave Eiffel, 75007 Paris, France
- **Location Link**: [Google Maps](https://goo.gl/maps/1q2w3e4r5t6y7u8i9o)
- **Price**: $25.00
- **Thumbnail**: ![Eiffel Tower](https://firebasestorage.googleapis.com/v0/b/travmith-309c4.firebasestorage.app/o/Eiffel%20Tower%20Thumbnail.jpg?alt=media&token=9bf46408-cfd0-4c8d-afb3-b95654663117)

### 2. Louvre Museum
- **Activity ID**: activity_2
- **Description**: The Louvre, or the Louvre Museum, is the world's largest art museum and a historic monument in Paris, France. A central landmark of the city, it is located on the Right Bank of the Seine in the 1st arrondissement.
- **Location**: Rue de Rivoli, 75001 Paris, France
- **Location Link**: [Google Maps](https://goo.gl/maps/1q2w3e4r5t6y7u8i9o)
- **Price**: $20.00
- **Thumbnail**: ![Louvre Museum](https://www.oxfordshiremind.org.uk/app/uploads/2020/06/WFW-2-1024x682-1.jpg)

### 3. Notre-Dame Cathedral
- **Activity ID**: activity_3
- **Description**: Notre-Dame de Paris, referred to simply as Notre-Dame, is a medieval Catholic cathedral on the Île de la Cité in the 4th arrondissement of Paris.
- **Location**: 6 Parvis Notre-Dame - Pl. Jean-Paul II, 75004 Paris, France
- **Location Link**: [Google Maps](https://goo.gl/maps/1q2w3e4r5t6y7u8i9o)
- **Price**: $15.00
- **Thumbnail**: ![Notre-Dame](https://images.unsplash.com/photo-1549310786-a634d453e653?q=80&w=1000&auto=format&fit=crop)

### 4. Colosseum
- **Activity ID**: activity_4
- **Description**: The Colosseum is an oval amphitheatre in the centre of the city of Rome, Italy. It is the largest ancient amphitheatre ever built, and is still the largest standing amphitheatre in the world today.
- **Location**: Piazza del Colosseo, 1, 00184 Roma RM, Italy
- **Location Link**: [Google Maps](https://goo.gl/maps/hGtb53v9yeCJ9g8V7)
- **Price**: $16.00
- **Thumbnail**: ![Colosseum](https://firebasestorage.googleapis.com/v0/b/travmith-309c4.firebasestorage.app/o/Colosseum%20thumbnail.jpg?alt=media&token=26338fe7-4e0f-4478-9cb7-0fa43cf1f7e4)

### 5. Vatican Museums
- **Activity ID**: activity_5
- **Description**: The Vatican Museums are the public art and sculpture museums in the Vatican City. They display works from the immense collection amassed by the Catholic Church and the papacy throughout the centuries.
- **Location**: 00120 Vatican City
- **Location Link**: [Google Maps](https://goo.gl/maps/VyJvCHBJQFcmrwzq7)
- **Price**: $17.00
- **Thumbnail**: ![Vatican Museums](https://images.unsplash.com/photo-1591792111137-5b8040299424?q=80&w=1000&auto=format&fit=crop)

### 6. Sagrada Familia
- **Activity ID**: activity_6
- **Description**: The Basílica de la Sagrada Família is a large unfinished Roman Catholic minor basilica in Barcelona, designed by Catalan architect Antoni Gaudí.
- **Location**: Carrer de Mallorca, 401, 08013 Barcelona, Spain
- **Location Link**: [Google Maps](https://goo.gl/maps/L5AoFVLkRrCZ6jYo8)
- **Price**: $26.00
- **Thumbnail**: ![Sagrada Familia](https://cdn-imgix.headout.com/mircobrands-content/image/b299bd25f75c1e299c877fed458576fa-Sagrada%20Familia%20-%20Facades.jpg?auto=format&w=1222.3999999999999&h=687.6&q=90&fit=crop&ar=16%3A9&crop=faces?q=80&w=1000&auto=format&fit=crop)

### 7. British Museum
- **Activity ID**: activity_7
- **Description**: The British Museum, in the Bloomsbury area of London, United Kingdom, is a public institution dedicated to human history, art and culture.
- **Location**: Great Russell St, Bloomsbury, London WC1B 3DG, UK
- **Location Link**: [Google Maps](https://goo.gl/maps/NM7JcgCjY5XwuMLJ8)
- **Price**: Free
- **Thumbnail**: ![British Museum](https://firebasestorage.googleapis.com/v0/b/travmith-309c4.firebasestorage.app/o/British%20Museum%20Thumbnail.jpg?alt=media&token=d76b2e99-2f6b-40a3-980d-fd2970e6b00c)

### 8. Tokyo Skytree
- **Activity ID**: activity_8
- **Description**: Tokyo Skytree is a broadcasting and observation tower in Sumida, Tokyo. It became the tallest structure in Japan in 2010 and reached its full height of 634 meters in March 2011.
- **Location**: 1 Chome-1-2 Oshiage, Sumida City, Tokyo 131-0045, Japan
- **Location Link**: [Google Maps](https://goo.gl/maps/Ec7V9aLYmQTygYDa7)
- **Price**: $18.00
- **Thumbnail**: ![Tokyo Skytree](https://firebasestorage.googleapis.com/v0/b/travmith-309c4.firebasestorage.app/o/Tokyo%20Skytree%20Thumbnail.jpg?alt=media&token=46953168-f68e-4279-8c71-f4575cf59289)

### 9. Statue of Liberty
- **Activity ID**: activity_9
- **Description**: The Statue of Liberty is a colossal neoclassical sculpture on Liberty Island in New York Harbor in New York City, in the United States.
- **Location**: New York, NY 10004, USA
- **Location Link**: [Google Maps](https://goo.gl/maps/AfuDzckjWPCPWBSw9)
- **Price**: $23.00
- **Thumbnail**: ![Statue of Liberty](https://images.unsplash.com/photo-1605130284535-11dd9eedc58a?q=80&w=1000&auto=format&fit=crop)

### 10. Sydney Opera House
- **Activity ID**: activity_10
- **Description**: The Sydney Opera House is a multi-venue performing arts centre at Sydney Harbour. It is one of the 20th century's most famous and distinctive buildings.
- **Location**: Bennelong Point, Sydney NSW 2000, Australia
- **Location Link**: [Google Maps](https://goo.gl/maps/2yV3ZvPZ3bJwCQe97)
- **Price**: $40.00
- **Thumbnail**: ![Sydney Opera House](https://cdn-imgix.headout.com/tour/20072/TOUR-IMAGE/d85280d5-3c4f-4f54-bd7a-6fc5cc68597f-10732-sydney-sydney-and-bondi-tour-with-sydney-opera-house-tour-01.jpg?q=80&w=1000&auto=format&fit=crop)

### 11. Great Wall of China
- **Activity ID**: activity_11
- **Description**: The Great Wall of China is a series of fortifications that were built across the historical northern borders of ancient Chinese states and Imperial China as protection against various nomadic groups.
- **Location**: Huairou District, China
- **Location Link**: [Google Maps](https://goo.gl/maps/2BvmKwVX1APZRyhg7)
- **Price**: $30.00
- **Thumbnail**: ![Great Wall](https://images.unsplash.com/photo-1508804185872-d7badad00f7d?q=80&w=1000&auto=format&fit=crop)

### 12. Christ the Redeemer
- **Activity ID**: activity_12
- **Description**: Christ the Redeemer is an Art Deco statue of Jesus Christ in Rio de Janeiro, Brazil, created by French sculptor Paul Landowski and built by Brazilian engineer Heitor da Silva Costa.
- **Location**: Parque Nacional da Tijuca - Alto da Boa Vista, Rio de Janeiro - RJ, Brazil
- **Location Link**: [Google Maps](https://goo.gl/maps/W5hYhK7Lw7JwuQ1N6)
- **Price**: $22.00
- **Thumbnail**: ![Christ the Redeemer](https://images.unsplash.com/photo-1544989164-22f9a9337481?q=80&w=1000&auto=format&fit=crop)

### 13. Acropolis of Athens
- **Activity ID**: activity_13
- **Description**: The Acropolis of Athens is an ancient citadel located on a rocky outcrop above the city of Athens and contains the remains of several ancient buildings of great architectural and historic significance.
- **Location**: Athens 105 58, Greece
- **Location Link**: [Google Maps](https://goo.gl/maps/7nRnxvXWnfLsvYB38)
- **Price**: $20.00
- **Thumbnail**: ![Acropolis](https://images.unsplash.com/photo-1555993539-1732b0258235?q=80&w=1000&auto=format&fit=crop)

### 14. Chichen Itza
- **Activity ID**: activity_14
- **Description**: Chichen Itza was a large pre-Columbian city built by the Maya people of the Terminal Classic period. The archaeological site is located in Tinúm Municipality, Yucatán State, Mexico.
- **Location**: Yucatan, Mexico
- **Location Link**: [Google Maps](https://goo.gl/maps/Nt94jFxc5UDBMWQY6)
- **Price**: $25.00
- **Thumbnail**: ![Chichen Itza](https://images.unsplash.com/photo-1518638150340-f706e86654de?q=80&w=1000&auto=format&fit=crop)

### 15. Taj Mahal
- **Activity ID**: activity_15
- **Description**: The Taj Mahal is an ivory-white marble mausoleum on the south bank of the Yamuna river in the Indian city of Agra. It was commissioned in 1632 by the Mughal emperor Shah Jahan to house the tomb of his favourite wife, Mumtaz Mahal.
- **Location**: Agra, Uttar Pradesh, India
- **Location Link**: [Google Maps](https://goo.gl/maps/jfFQNg7JxTKtdQr77)
- **Price**: $14.00
- **Thumbnail**: ![Taj Mahal](https://images.unsplash.com/photo-1548013146-72479768bada?q=80&w=1000&auto=format&fit=crop)

### 16. Local Food Tour
- **Activity ID**: activity_16
- **Description**: Explore local cuisine and hidden food spots in the city.
- **Location**: Downtown, Cityville
- **Location Link**: [Google Maps](https://goo.gl/maps/example1)
- **Price**: $30.00
- **Thumbnail**: ![Food Tour](https://images.unsplash.com/photo-1551218808-94e220e084d2?q=80&w=1000&auto=format&fit=crop)

### 17. Mountain Hiking Adventure
- **Activity ID**: activity_17
- **Description**: Join us for a thrilling hike through scenic mountain trails.
- **Location**: Rocky Mountains, USA
- **Location Link**: [Google Maps](https://goo.gl/maps/example2)
- **Price**: $50.00
- **Thumbnail**: ![Hiking](https://images.unsplash.com/photo-1516569421603-93c01061c7e8?q=80&w=1000&auto=format&fit=crop)

### 18. Street Art Walk
- **Activity ID**: activity_18
- **Description**: Discover vibrant street art and murals in the urban landscape.
- **Location**: Brooklyn, New York, USA
- **Location Link**: [Google Maps](https://goo.gl/maps/example3)
- **Price**: Free
- **Thumbnail**: ![Street Art](https://images.unsplash.com/photo-1494526585095-c41746248156?q=80&w=1000&auto=format&fit=crop)

### 19. City Nightlife Tour
- **Activity ID**: activity_19
- **Description**: Experience the best bars, clubs, and live music scenes in the city.
- **Location**: Metropolis, USA
- **Location Link**: [Google Maps](https://goo.gl/maps/example4)
- **Price**: $45.00
- **Thumbnail**: ![Nightlife](https://images.unsplash.com/photo-1507919989-345eb2d6d4e2?q=80&w=1000&auto=format&fit=crop)

### 20. Historical Museum Visit
- **Activity ID**: activity_20
- **Description**: Explore ancient artifacts and exhibits in a renowned historical museum.
- **Location**: London, UK
- **Location Link**: [Google Maps](https://goo.gl/maps/example5)
- **Price**: $18.00
- **Thumbnail**: ![Museum](https://images.unsplash.com/photo-1571168546733-cd3d4313f3bb?q=80&w=1000&auto=format&fit=crop)

### 21. Sunset Yoga at Bondi Beach
- **Activity ID**: act17
- **Description**: Experience the magic of sunset while practicing yoga on the iconic Bondi Beach. Perfect for all levels.
- **Location**: Bondi Beach, Sydney
- **Location Link**: [Google Maps](https://goo.gl/maps/example6)
- **Price**: $25.00
- **Thumbnail**: ![Yoga](https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

### 22. Hidden Waterfalls Hike
- **Activity ID**: act18
- **Description**: Discover secret waterfalls in the Blue Mountains. Includes picnic lunch and swimming spots.
- **Location**: Blue Mountains, NSW
- **Location Link**: [Google Maps](https://goo.gl/maps/example7)
- **Price**: $35.00
- **Thumbnail**: ![Waterfalls](https://images.unsplash.com/photo-1511497584788-876760111969?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

### 23. Sydney Harbour Bridge Climb
- **Activity ID**: act19
- **Description**: Climb to the top of the Sydney Harbour Bridge for breathtaking 360-degree views of the city.
- **Location**: Sydney Harbour Bridge
- **Location Link**: [Google Maps](https://goo.gl/maps/example8)
- **Price**: $198.00
- **Thumbnail**: ![Bridge Climb](https://images.unsplash.com/photo-1528072164453-f4e8ef0d475a?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

### 24. Surfing Lesson at Manly Beach
- **Activity ID**: act20
- **Description**: Learn to surf with professional instructors at one of Sydney's most famous beaches.
- **Location**: Manly Beach, Sydney
- **Location Link**: [Google Maps](https://goo.gl/maps/example9)
- **Price**: $75.00
- **Thumbnail**: ![Surfing](https://images.unsplash.com/photo-1502680390469-be75c86b636f?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

### 25. Wine Tasting in Hunter Valley
- **Activity ID**: act21
- **Description**: Tour the famous Hunter Valley wine region with tastings at 4 premium wineries.
- **Location**: Hunter Valley, NSW
- **Location Link**: [Google Maps](https://goo.gl/maps/example10)
- **Price**: $120.00
- **Thumbnail**: ![Wine Tasting](https://images.unsplash.com/photo-1510812431401-41d2bd5fb8ed?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

### 26. Coastal Walk from Bondi to Coogee
- **Activity ID**: act22
- **Description**: Scenic coastal walk with stunning ocean views, passing several beautiful beaches.
- **Location**: Bondi to Coogee, Sydney
- **Location Link**: [Google Maps](https://goo.gl/maps/example11)
- **Price**: Free
- **Thumbnail**: ![Coastal Walk](https://images.unsplash.com/photo-1507525428034-b723cf961d3e?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

### 27. Sydney Opera House Backstage Tour
- **Activity ID**: act23
- **Description**: Exclusive behind-the-scenes tour of the iconic Sydney Opera House.
- **Location**: Sydney Opera House
- **Location Link**: [Google Maps](https://goo.gl/maps/example12)
- **Price**: $175.00
- **Thumbnail**: ![Opera House](https://images.unsplash.com/photo-1528072164453-f4e8ef0d475a?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

### 28. Kayaking in Pittwater
- **Activity ID**: act24
- **Description**: Paddle through the calm waters of Pittwater, exploring hidden beaches and coves.
- **Location**: Pittwater, NSW
- **Location Link**: [Google Maps](https://goo.gl/maps/example13)
- **Price**: $45.00
- **Thumbnail**: ![Kayaking](https://images.unsplash.com/photo-1502680390469-be75c86b636f?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

### 29. Aboriginal Cultural Experience
- **Activity ID**: act25
- **Description**: Learn about Aboriginal culture through traditional dance, art, and storytelling.
- **Location**: Royal Botanic Garden, Sydney
- **Location Link**: [Google Maps](https://goo.gl/maps/example14)
- **Price**: $85.00
- **Thumbnail**: ![Cultural Experience](https://images.unsplash.com/photo-1519817650390-64a93db51149?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

### 30. Whale Watching Cruise
- **Activity ID**: act26
- **Description**: Spot humpback whales on their annual migration along the NSW coast.
- **Location**: Sydney Harbour
- **Location Link**: [Google Maps](https://goo.gl/maps/example15)
- **Price**: $95.00
- **Thumbnail**: ![Whale Watching](https://images.unsplash.com/photo-1516733725897-1aa73b87c8e8?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

### 31. Sydney Tower Skywalk
- **Activity ID**: act27
- **Description**: Walk on the edge of Sydney's tallest building with 360-degree views of the city.
- **Location**: Sydney Tower Eye
- **Location Link**: [Google Maps](https://goo.gl/maps/example16)
- **Price**: $75.00
- **Thumbnail**: ![Skywalk](https://images.unsplash.com/photo-1519817650390-64a93db51149?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

### 32. Bush Tucker Food Tour
- **Activity ID**: act28
- **Description**: Experience traditional Australian bush foods and learn about native ingredients.
- **Location**: Various locations, Sydney
- **Location Link**: [Google Maps](https://goo.gl/maps/example17)
- **Price**: $120.00
- **Thumbnail**: ![Bush Tucker](https://images.unsplash.com/photo-1512621776951-a57141f2eefd?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

### 33. Scuba Diving at Shelly Beach
- **Activity ID**: act29
- **Description**: Discover the underwater world of Shelly Beach Marine Reserve.
- **Location**: Shelly Beach, Manly
- **Location Link**: [Google Maps](https://goo.gl/maps/example18)
- **Price**: $150.00
- **Thumbnail**: ![Scuba Diving](https://images.unsplash.com/photo-1502680390469-be75c86b636f?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

### 34. Sydney Fish Market Tour
- **Activity ID**: act30
- **Description**: Tour Australia's largest working fish market and enjoy a seafood breakfast.
- **Location**: Sydney Fish Market
- **Location Link**: [Google Maps](https://goo.gl/maps/example19)
- **Price**: $65.00
- **Thumbnail**: ![Fish Market](https://images.unsplash.com/photo-1512621776951-a57141f2eefd?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

### 35. Luna Park Night Out
- **Activity ID**: act31
- **Description**: Experience the iconic Luna Park amusement park at night with unlimited rides.
- **Location**: Luna Park, Sydney
- **Location Link**: [Google Maps](https://goo.gl/maps/example20)
- **Price**: $55.00
- **Thumbnail**: ![Luna Park](https://images.unsplash.com/photo-1507525428034-b723cf961d3e?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

### 36. Sydney Harbour Sunset Cruise
- **Activity ID**: act32
- **Description**: Relax on a luxury yacht while watching the sunset over Sydney Harbour.
- **Location**: Sydney Harbour
- **Location Link**: [Google Maps](https://goo.gl/maps/example21)
- **Price**: $95.00
- **Thumbnail**: ![Sunset Cruise](https://images.unsplash.com/photo-1516733725897-1aa73b87c8e8?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60)

## Note
All prices are in USD and are subject to change. Please check the Wandr app for the most up-to-date pricing and availability.
