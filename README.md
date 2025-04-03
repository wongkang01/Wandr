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
