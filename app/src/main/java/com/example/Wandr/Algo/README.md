# Social Media Point System

A comprehensive engagement-driven point system implementation with membership tiers, achievements, and collaborative challenges.

## Overview

This system implements a social media point system with four membership tiers, each offering different perks and benefits. The system tracks user activities, awards points, and manages various engagement features.

### Membership Tiers

1. **Bronze** (0-999 points)
   - Basic badges
   - 1 free story highlight/month
   - 5% weekly points decay

2. **Silver** (1000-4999 points)
   - Exclusive filters
   - 2x points on weekends
   - 5% weekly points decay

3. **Gold** (5000-19999 points)
   - Analytics dashboard
   - Priority customer support
   - 5% weekly points decay

4. **Platinum** (20000+ points)
   - Monetization (ads revenue share)
   - Custom emojis
   - Verified checkmark
   - 2% weekly points decay

## Core Components

### 1. User Management

#### User Class Functions
- `addPoints(int points)`: Adds points to user's total and updates tier
- `updateTier()`: Updates user's membership tier based on total points
- `login()`: Handles daily login and streak tracking
- `applyPointsDecay()`: Applies weekly points decay based on tier
- `getProgressToNextTier()`: Calculates progress percentage to next tier
- `getProgressBarDisplay()`: Generates visual progress bar for UI
- `getNextTier()`: Returns the next available tier
- `getPointsNeededForNextTier()`: Calculates points needed for next tier

### 2. Activity System

#### Activity Types
- POST (50 points)
- VIDEO_POST (100 points)
- STORY (30 points)
- LIKE (5 points)
- COMMENT (10 points)
- COMMENT_REPLY (15 points)
- SHARE (20 points)
- FOLLOW (25 points)
- DAILY_LOGIN (50 points)
- SURPRISE_DROP (500 points)
- POINTS_DECAY (0 points)

#### Activity Functions
- `recordActivity(ActivityType type, String details)`: Records user activity and awards points
- `calculatePoints(ActivityType type)`: Calculates points based on activity type and multipliers
- `checkForSurpriseDrop()`: Checks for surprise point drops during off-peak hours

### 3. Achievement System

#### Achievement Badges
- FIRST_POST: First post creation
- CONTENT_CREATOR: 50 posts created
- VIDEO_STAR: 20 video posts created
- SOCIAL_BUTTERFLY: 100 followers reached
- ENGAGEMENT_KING: 500 likes received
- LOYAL_USER: 30 consecutive days login
- TRENDING_MAKER: 5 trending posts
- SUPER_COMMENTER: 200 comments made

#### Achievement Functions
- `checkAchievements()`: Checks and awards achievements based on user activity
- `awardBadge(AchievementBadge badge)`: Awards a badge and bonus points
- `loadEarnedBadges()`: Loads user's earned badges from database

### 4. Trending Posts System

#### Trending Functions
- `markPostAsTrending(String postId)`: Marks a post as trending
- `isPostTrending(String postId)`: Checks if a post is currently trending
- `calculatePostInteractionPoints()`: Calculates points for interactions with trending posts

### 5. Collaborative Challenges

#### Challenge Functions
- `createCollaborativeChallenge()`: Creates a new collaborative challenge
- `joinCollaborativeChallenge()`: Allows users to join challenges
- `contributeToChallenge()`: Records user contributions to challenges
- `completeChallenge()`: Handles challenge completion and rewards

### 6. Point System Manager

#### PointSystem Class Functions
- `registerUser()`: Registers new users
- `getUser()`: Retrieves user by ID
- `updateLeaderboard()`: Updates the user leaderboard
- `applyWeeklyPointsDecay()`: Applies points decay to all users
- `getTopUsers()`: Retrieves top N users by points
- `getUsersByTier()`: Gets all users in a specific tier

## Database Structure

The system uses JSON files to store data:

1. `users.json`: User profiles and statistics
2. `activities.json`: User activity records
3. `user_badges.json`: Earned achievement badges
4. `trending_posts.json`: Trending post information
5. `challenge_participants.json`: Challenge participation records

## Special Features

### Power User Hours
- Double points during peak hours (6-9 PM)
- Encourages consistent engagement

### Points Decay
- Weekly decay to encourage active participation
- Different decay rates per tier
- Platinum tier has reduced decay rate

### Surprise Drops
- Random point rewards during off-peak hours
- 10% chance of receiving 500 points
- Encourages engagement during low-traffic periods

### Trending Posts
- 200% bonus points for interactions with trending posts
- 24-hour trending window
- Based on engagement metrics

## Usage Example

```java
// Initialize the point system
PointSystem system = new PointSystem();

// Register users
User user1 = system.registerUser("user1", "John Doe");
User user2 = system.registerUser("user2", "Jane Smith");

// Record activities
user1.login();  // Daily login
user1.createPost(false);  // Regular post
user1.createPost(true);   // Video post
user1.followUser(user2);  // Follow another user

// Mark a post as trending
String trendingPostId = "post1";
system.markPostAsTrending(trendingPostId);

// Get user information
System.out.println("User: " + user1.getUsername());
System.out.println("Points: " + user1.getTotalPoints());
System.out.println("Tier: " + user1.getTier());
System.out.println("Perks: " + user1.getTier().getPerks());
```

## Dependencies

- Java 8 or higher
- SQL database (for production use)
- JSON handling libraries

## Notes

- The system is designed to be scalable and maintainable
- All point calculations consider user tier multipliers
- Activity tracking includes timestamps for accurate record-keeping
- The system supports both synchronous and asynchronous operations 