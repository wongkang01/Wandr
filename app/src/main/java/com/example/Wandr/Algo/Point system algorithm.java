package com.example.Wandr.Algo; /**
 * Social Media Point System
 * 
 * This system implements a comprehensive engagement-driven point system with four membership tiers:
 * - Bronze (0-999 points): Basic badges, 1 free story highlight/month
 * - Silver (1000-4999 points): Exclusive filters, 2x points on weekends
 * - Gold (5000-19999 points): Analytics dashboard, priority customer support
 * - Platinum (20000+ points): Monetization (ads revenue share), custom emojis, verified checkmark
 * 
 * The system uses a combination of data structures:
 * 1. User class - Stores user information and points
 * 2. HashMap - For efficient user lookup by ID
 * 3. PriorityQueue - For tracking top users (leaderboard functionality)
 * 4. ArrayList - For storing user activity history
 * 
 * Algorithmic Boosts:
 * - Trending posts earn +200% bonus points for 24h (encourages chasing virality)
 * - "Power User Hours": Double points during peak times (6-9 PM) to drive engagement
 * 
 * Point Decay:
 * - Points decay 5% per week for Bronze, Silver, and Gold tiers
 * - Points decay 2% per week for Platinum tier (loyalty reward)
 * 
 * Addictive Features:
 * - Progress Bars: Visual tier progression tracking
 * - Achievement Badges: Reward specific milestones with bonus points
 * - Collaborative Challenges: Group goals with exclusive rewards
 * - Surprise Drops: Random rewards during off-peak hours
 */

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

// Enum for membership tiers
enum MembershipTier {
    BRONZE(1, 0, 999, 1.0, 0.05, "Basic badges, 1 free story highlight/month"),
    SILVER(2, 1000, 4999, 1.2, 0.05, "Exclusive filters, 2x points on weekends"),
    GOLD(3, 5000, 19999, 1.5, 0.05, "Analytics dashboard, priority customer support"),
    PLATINUM(4, 20000, Integer.MAX_VALUE, 2.0, 0.02, "Monetization (ads revenue share), custom emojis, verified checkmark");

    private final int tierId;
    private final int minPoints;
    private final int maxPoints;
    private final double pointMultiplier;
    private final double weeklyDecayRate;
    private final String perks;

    MembershipTier(int tierId, int minPoints, int maxPoints, double pointMultiplier, double weeklyDecayRate, String perks) {
        this.tierId = tierId;
        this.minPoints = minPoints;
        this.maxPoints = maxPoints;
        this.pointMultiplier = pointMultiplier;
        this.weeklyDecayRate = weeklyDecayRate;
        this.perks = perks;
    }

    public int getTierId() {
        return tierId;
    }

    public int getMinPoints() {
        return minPoints;
    }

    public int getMaxPoints() {
        return maxPoints;
    }

    public double getPointMultiplier() {
        return pointMultiplier;
    }
    
    public double getWeeklyDecayRate() {
        return weeklyDecayRate;
    }
    
    public String getPerks() {
        return perks;
    }

    public static MembershipTier getTierByPoints(int points) {
        for (MembershipTier tier : MembershipTier.values()) {
            if (points >= tier.getMinPoints() && points <= tier.getMaxPoints()) {
                return tier;
            }
        }
        return BRONZE; // Default tier
    }
    
    public static MembershipTier getTierById(int tierId) {
        for (MembershipTier tier : MembershipTier.values()) {
            if (tier.getTierId() == tierId) {
                return tier;
            }
        }
        return BRONZE; // Default tier
    }
}

// Activity types for tracking user engagement
enum ActivityType {
    POST(1, 50),
    VIDEO_POST(2, 100),
    STORY(3, 30),
    LIKE(4, 5),
    COMMENT(5, 10),
    COMMENT_REPLY(6, 15), // Comment with reply bonus
    SHARE(7, 20),
    FOLLOW(8, 25),
    DAILY_LOGIN(9, 50),
    SURPRISE_DROP(10, 500), // Added for surprise drops
    POINTS_DECAY(11, 0); // Added for points decay

    private final int typeId;
    private final int basePoints;

    ActivityType(int typeId, int basePoints) {
        this.typeId = typeId;
        this.basePoints = basePoints;
    }

    public int getTypeId() {
        return typeId;
    }

    public int getBasePoints() {
        return basePoints;
    }
    
    public static ActivityType getTypeById(int typeId) {
        for (ActivityType type : ActivityType.values()) {
            if (type.getTypeId() == typeId) {
                return type;
            }
        }
        return DAILY_LOGIN; // Default type
    }
}

// Achievement badges for users
enum AchievementBadge {
    FIRST_POST(1, "First Post", "Created your first post", 50),
    CONTENT_CREATOR(2, "Content Creator", "Created 50 posts", 100),
    VIDEO_STAR(3, "Video Star", "Created 20 video posts", 150),
    SOCIAL_BUTTERFLY(4, "Social Butterfly", "Reached 100 followers", 200),
    ENGAGEMENT_KING(5, "Engagement King", "Received 500 likes", 250),
    LOYAL_USER(6, "Loyal User", "Logged in for 30 consecutive days", 300),
    TRENDING_MAKER(7, "Trending Maker", "Had 5 posts trending", 400),
    SUPER_COMMENTER(8, "Super Commenter", "Left 200 comments", 150);

    private final int badgeId;
    private final String name;
    private final String description;
    private final int bonusPoints;

    AchievementBadge(int badgeId, String name, String description, int bonusPoints) {
        this.badgeId = badgeId;
        this.name = name;
        this.description = description;
        this.bonusPoints = bonusPoints;
    }

    public int getBadgeId() {
        return badgeId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getBonusPoints() {
        return bonusPoints;
    }
    
    public static AchievementBadge getBadgeById(int badgeId) {
        for (AchievementBadge badge : AchievementBadge.values()) {
            if (badge.getBadgeId() == badgeId) {
                return badge;
            }
        }
        return null;
    }
}

// Class to represent a collaborative challenge
class CollaborativeChallenge {
    private String challengeId;
    private String name;
    private String description;
    private int targetPoints;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String reward;
    private int currentPoints;
    private Set<String> participants;

    public CollaborativeChallenge(String challengeId, String name, String description, 
                                 int targetPoints, LocalDateTime startTime, 
                                 LocalDateTime endTime, String reward) {
        this.challengeId = challengeId;
        this.name = name;
        this.description = description;
        this.targetPoints = targetPoints;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reward = reward;
        this.currentPoints = 0;
        this.participants = new HashSet<>();
    }

    public String getChallengeId() {
        return challengeId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getTargetPoints() {
        return targetPoints;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public String getReward() {
        return reward;
    }

    public int getCurrentPoints() {
        return currentPoints;
    }

    public void addPoints(int points) {
        this.currentPoints += points;
    }

    public boolean isCompleted() {
        return currentPoints >= targetPoints;
    }

    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(startTime) && now.isBefore(endTime);
    }

    public void addParticipant(String userId) {
        participants.add(userId);
    }

    public Set<String> getParticipants() {
        return participants;
    }

    public double getProgressPercentage() {
        return Math.min(100.0, (currentPoints * 100.0) / targetPoints);
    }
}

// Class to represent a user activity
class Activity {
    private ActivityType type;
    private LocalDateTime timestamp;
    private int pointsEarned;
    private String details;

    public Activity(ActivityType type, LocalDateTime timestamp, int pointsEarned, String details) {
        this.type = type;
        this.timestamp = timestamp;
        this.pointsEarned = pointsEarned;
        this.details = details;
    }

    public Activity(ActivityType type, int pointsEarned, String details) {
        this.type = type;
        this.timestamp = LocalDateTime.now();
        this.pointsEarned = pointsEarned;
        this.details = details;
    }

    public ActivityType getType() {
        return type;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public int getPointsEarned() {
        return pointsEarned;
    }

    public String getDetails() {
        return details;
    }
}

// Class to represent a user in the system
class User implements Comparable<User> {
    private String userId;
    private String username;
    private int totalPoints;
    private MembershipTier tier;
    private LocalDateTime lastLoginDate;
    private LocalDateTime lastPointsDecayDate;
    private int currentLoginStreak;
    private List<Activity> activityHistory;
    private int followersCount;
    private int followingCount;
    private Map<AchievementBadge, Boolean> earnedBadges;
    private Map<String, Integer> activityCounts;
    private Set<String> participatingChallenges;
    private LocalDateTime lastSurpriseDropCheck;
    private Connection dbConnection;
    private List<String> following;
    private List<String> followers;

    public User(String userId, String username, int totalPoints, MembershipTier tier, 
                LocalDateTime lastLoginDate, LocalDateTime lastPointsDecayDate, 
                int currentLoginStreak, int followersCount, int followingCount, Connection dbConnection) {
        this.userId = userId;
        this.username = username;
        this.totalPoints = totalPoints;
        this.tier = tier;
        this.lastLoginDate = lastLoginDate;
        this.lastPointsDecayDate = lastPointsDecayDate;
        this.currentLoginStreak = currentLoginStreak;
        this.followersCount = followersCount;
        this.followingCount = followingCount;
        this.activityHistory = new ArrayList<>();
        this.earnedBadges = new HashMap<>();
        this.activityCounts = new HashMap<>();
        this.participatingChallenges = new HashSet<>();
        this.lastSurpriseDropCheck = LocalDateTime.now();
        this.dbConnection = dbConnection;
        this.following = new ArrayList<>();
        this.followers = new ArrayList<>();
        
        // Initialize activity counts
        activityCounts.put("posts", 0);
        activityCounts.put("videoPosts", 0);
        activityCounts.put("comments", 0);
        activityCounts.put("likes", 0);
        activityCounts.put("trendingPosts", 0);
        
        // Load earned badges from database
        loadEarnedBadges();
        
        // Load participating challenges
        loadParticipatingChallenges();
    }

    public User(String userId, String username) {
        this.userId = userId;
        this.username = username;
        this.totalPoints = 0;
        this.tier = MembershipTier.BRONZE;
        this.lastLoginDate = null;
        this.lastPointsDecayDate = LocalDateTime.now();
        this.currentLoginStreak = 0;
        this.followersCount = 0;
        this.followingCount = 0;
        this.activityHistory = new ArrayList<>();
        this.earnedBadges = new HashMap<>();
        this.activityCounts = new HashMap<>();
        this.participatingChallenges = new HashSet<>();
        this.lastSurpriseDropCheck = LocalDateTime.now();
        this.following = new ArrayList<>();
        this.followers = new ArrayList<>();
        
        // Initialize activity counts
        activityCounts.put("posts", 0);
        activityCounts.put("videoPosts", 0);
        activityCounts.put("comments", 0);
        activityCounts.put("likes", 0);
        activityCounts.put("trendingPosts", 0);
        
        // Initialize all badges as not earned
        for (AchievementBadge badge : AchievementBadge.values()) {
            earnedBadges.put(badge, false);
        }
    }

    private void loadEarnedBadges() {
        try {
            String sql = "SELECT badge_id FROM user_badges WHERE user_id = ?";
            PreparedStatement stmt = dbConnection.prepareStatement(sql);
            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            // Initialize all badges as not earned
            for (AchievementBadge badge : AchievementBadge.values()) {
                earnedBadges.put(badge, false);
            }
            
            // Mark earned badges
            while (rs.next()) {
                int badgeId = rs.getInt("badge_id");
                AchievementBadge badge = AchievementBadge.getBadgeById(badgeId);
                if (badge != null) {
                    earnedBadges.put(badge, true);
                }
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error loading earned badges: " + e.getMessage());
        }
    }
    
    private void loadParticipatingChallenges() {
        try {
            String sql = "SELECT challenge_id FROM challenge_participants WHERE user_id = ?";
            PreparedStatement stmt = dbConnection.prepareStatement(sql);
            stmt.setString(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                participatingChallenges.add(rs.getString("challenge_id"));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error loading participating challenges: " + e.getMessage());
        }
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public int getTotalPoints() {
        return totalPoints;
    }

    public MembershipTier getTier() {
        return tier;
    }

    public List<Activity> getActivityHistory() {
        return activityHistory;
    }
    
    public LocalDateTime getLastPointsDecayDate() {
        return lastPointsDecayDate;
    }
    
    public int getFollowerCount() {
        return followersCount;
    }
    
    public Map<AchievementBadge, Boolean> getEarnedBadges() {
        return earnedBadges;
    }
    
    public Set<String> getParticipatingChallenges() {
        return participatingChallenges;
    }
    
    public void joinChallenge(String challengeId) {
        try {
            // Add to database
            String sql = "INSERT INTO challenge_participants (challenge_id, user_id) VALUES (?, ?)";
            PreparedStatement stmt = dbConnection.prepareStatement(sql);
            stmt.setString(1, challengeId);
            stmt.setString(2, userId);
            stmt.executeUpdate();
            stmt.close();
            
            // Update local cache
            participatingChallenges.add(challengeId);
        } catch (SQLException e) {
            System.err.println("Error joining challenge: " + e.getMessage());
        }
    }

    // Add points and update tier
    public void addPoints(int points) {
        try {
            // Update points in database
            String sql = "UPDATE users SET total_points = total_points + ? WHERE user_id = ?";
            PreparedStatement stmt = dbConnection.prepareStatement(sql);
            stmt.setInt(1, points);
            stmt.setString(2, userId);
            stmt.executeUpdate();
            stmt.close();
            
            // Update local cache
            this.totalPoints += points;
            updateTier();
        } catch (SQLException e) {
            System.err.println("Error adding points: " + e.getMessage());
        }
    }

    // Update user's membership tier based on total points
    private void updateTier() {
        MembershipTier newTier = MembershipTier.getTierByPoints(this.totalPoints);
        
        if (newTier != this.tier) {
            try {
                // Update tier in database
                String sql = "UPDATE users SET tier_id = ? WHERE user_id = ?";
                PreparedStatement stmt = dbConnection.prepareStatement(sql);
                stmt.setInt(1, newTier.getTierId());
                stmt.setString(2, userId);
                stmt.executeUpdate();
                stmt.close();
                
                // Update local cache
                this.tier = newTier;
            } catch (SQLException e) {
                System.err.println("Error updating tier: " + e.getMessage());
            }
        }
    }

    // Record an activity and add points
    public void recordActivity(ActivityType type, String details) {
        int pointsEarned = calculatePoints(type);
        LocalDateTime now = LocalDateTime.now();
        
        try {
            // Insert activity into database
            String sql = "INSERT INTO activities (user_id, type_id, timestamp, points_earned, details) " +
                         "VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = dbConnection.prepareStatement(sql);
            stmt.setString(1, userId);
            stmt.setInt(2, type.getTypeId());
            stmt.setTimestamp(3, Timestamp.valueOf(now));
            stmt.setInt(4, pointsEarned);
            stmt.setString(5, details);
            stmt.executeUpdate();
            stmt.close();
            
            // Update local cache
            Activity activity = new Activity(type, now, pointsEarned, details);
            activityHistory.add(activity);
            addPoints(pointsEarned);
            
            // Update activity counts
            updateActivityCounts(type);
            
            // Check for achievements
            checkAchievements();
            
            // Check for surprise drops
            checkForSurpriseDrop();
        } catch (SQLException e) {
            System.err.println("Error recording activity: " + e.getMessage());
        }
    }
    
    // Check for surprise drops during off-peak hours
    private void checkForSurpriseDrop() {
        LocalDateTime now = LocalDateTime.now();
        LocalTime currentTime = now.toLocalTime();
        
        // Only check once per hour
        if (ChronoUnit.HOURS.between(lastSurpriseDropCheck, now) < 1) {
            return;
        }
        
        lastSurpriseDropCheck = now;
        
        // Define off-peak hours (e.g., 11 PM - 6 AM)
        LocalTime offPeakStart = LocalTime.of(23, 0); // 11 PM
        LocalTime offPeakEnd = LocalTime.of(6, 0);    // 6 AM
        
        boolean isOffPeak = (currentTime.isAfter(offPeakStart) || currentTime.isBefore(offPeakEnd));
        
        if (isOffPeak) {
            // 10% chance of getting a surprise drop during off-peak hours
            Random random = new Random();
            if (random.nextInt(100) < 10) {
                int surprisePoints = ActivityType.SURPRISE_DROP.getBasePoints();
                
                try {
                    // Insert surprise drop activity
                    String sql = "INSERT INTO activities (user_id, type_id, timestamp, points_earned, details) " +
                                 "VALUES (?, ?, ?, ?, ?)";
                    PreparedStatement stmt = dbConnection.prepareStatement(sql);
                    stmt.setString(1, userId);
                    stmt.setInt(2, ActivityType.SURPRISE_DROP.getTypeId());
                    stmt.setTimestamp(3, Timestamp.valueOf(now));
                    stmt.setInt(4, surprisePoints);
                    stmt.setString(5, "Surprise Drop! You earned " + surprisePoints + 
                                      " points for using the app during off-peak hours!");
                    stmt.executeUpdate();
                    stmt.close();
                    
                    // Update local cache
                    Activity surpriseActivity = new Activity(
                        ActivityType.SURPRISE_DROP,
                        now,
                        surprisePoints,
                        "Surprise Drop! You earned " + surprisePoints + " points for using the app during off-peak hours!"
                    );
                    activityHistory.add(surpriseActivity);
                    addPoints(surprisePoints);
                } catch (SQLException e) {
                    System.err.println("Error recording surprise drop: " + e.getMessage());
                }
            }
        }
    }
    
    // Update activity counts based on activity type
    private void updateActivityCounts(ActivityType type) {
        switch (type) {
            case POST:
                activityCounts.put("posts", activityCounts.get("posts") + 1);
                break;
            case VIDEO_POST:
                activityCounts.put("posts", activityCounts.get("posts") + 1);
                activityCounts.put("videoPosts", activityCounts.get("videoPosts") + 1);
                break;
            case COMMENT:
            case COMMENT_REPLY:
                activityCounts.put("comments", activityCounts.get("comments") + 1);
                break;
            case LIKE:
                activityCounts.put("likes", activityCounts.get("likes") + 1);
                break;
            default:
                break;
        }
    }
    
    // Check for achievements based on user activity
    private void checkAchievements() {
        try {
            // Get post count
            String postCountSql = "SELECT COUNT(*) FROM activities WHERE user_id = ? AND type_id IN (?, ?)";
            PreparedStatement postStmt = dbConnection.prepareStatement(postCountSql);
            postStmt.setString(1, userId);
            postStmt.setInt(2, ActivityType.POST.getTypeId());
            postStmt.setInt(3, ActivityType.VIDEO_POST.getTypeId());
            ResultSet postRs = postStmt.executeQuery();
            int postCount = postRs.next() ? postRs.getInt(1) : 0;
            postRs.close();
            postStmt.close();
            
            // Get video post count
            String videoCountSql = "SELECT COUNT(*) FROM activities WHERE user_id = ? AND type_id = ?";
            PreparedStatement videoStmt = dbConnection.prepareStatement(videoCountSql);
            videoStmt.setString(1, userId);
            videoStmt.setInt(2, ActivityType.VIDEO_POST.getTypeId());
            ResultSet videoRs = videoStmt.executeQuery();
            int videoCount = videoRs.next() ? videoRs.getInt(1) : 0;
            videoRs.close();
            videoStmt.close();
            
            // Get comment count
            String commentCountSql = "SELECT COUNT(*) FROM activities WHERE user_id = ? AND type_id IN (?, ?)";
            PreparedStatement commentStmt = dbConnection.prepareStatement(commentCountSql);
            commentStmt.setString(1, userId);
            commentStmt.setInt(2, ActivityType.COMMENT.getTypeId());
            commentStmt.setInt(3, ActivityType.COMMENT_REPLY.getTypeId());
            ResultSet commentRs = commentStmt.executeQuery();
            int commentCount = commentRs.next() ? commentRs.getInt(1) : 0;
            commentRs.close();
            commentStmt.close();
            
            // Get trending post count (from a hypothetical table)
            String trendingCountSql = "SELECT COUNT(*) FROM trending_posts WHERE post_id IN " +
                                     "(SELECT details FROM activities WHERE user_id = ? AND type_id = ?)";
            PreparedStatement trendingStmt = dbConnection.prepareStatement(trendingCountSql);
            trendingStmt.setString(1, userId);
            trendingStmt.setInt(2, ActivityType.POST.getTypeId());
            ResultSet trendingRs = trendingStmt.executeQuery();
            int trendingCount = trendingRs.next() ? trendingRs.getInt(1) : 0;
            trendingRs.close();
            trendingStmt.close();
            
            // First Post achievement
            if (postCount == 1 && !earnedBadges.get(AchievementBadge.FIRST_POST)) {
                awardBadge(AchievementBadge.FIRST_POST);
            }
            
            // Content Creator achievement (50 posts)
            if (postCount >= 50 && !earnedBadges.get(AchievementBadge.CONTENT_CREATOR)) {
                awardBadge(AchievementBadge.CONTENT_CREATOR);
            }
            
            // Video Star achievement (20 video posts)
            if (videoCount >= 20 && !earnedBadges.get(AchievementBadge.VIDEO_STAR)) {
                awardBadge(AchievementBadge.VIDEO_STAR);
            }
            
            // Social Butterfly achievement (100 followers)
            if (followersCount >= 100 && !earnedBadges.get(AchievementBadge.SOCIAL_BUTTERFLY)) {
                awardBadge(AchievementBadge.SOCIAL_BUTTERFLY);
            }
            
            // Super Commenter achievement (200 comments)
            if (commentCount >= 200 && !earnedBadges.get(AchievementBadge.SUPER_COMMENTER)) {
                awardBadge(AchievementBadge.SUPER_COMMENTER);
            }
            
            // Loyal User achievement (30-day login streak)
            if (currentLoginStreak >= 30 && !earnedBadges.get(AchievementBadge.LOYAL_USER)) {
                awardBadge(AchievementBadge.LOYAL_USER);
            }
            
            // Trending Maker achievement (5 trending posts)
            if (trendingCount >= 5 && !earnedBadges.get(AchievementBadge.TRENDING_MAKER)) {
                awardBadge(AchievementBadge.TRENDING_MAKER);
            }
            
            // Engagement King achievement (500 likes received)
            String likesReceivedSql = "SELECT COUNT(*) FROM activities WHERE type_id = ? AND " +
                                     "details LIKE '%post_id:%' AND details LIKE '%user:" + userId + "%'";
            PreparedStatement likesStmt = dbConnection.prepareStatement(likesReceivedSql);
            likesStmt.setInt(1, ActivityType.LIKE.getTypeId());
            ResultSet likesRs = likesStmt.executeQuery();
            int likesReceived = likesRs.next() ? likesRs.getInt(1) : 0;
            likesRs.close();
            likesStmt.close();
            
            if (likesReceived >= 500 && !earnedBadges.get(AchievementBadge.ENGAGEMENT_KING)) {
                awardBadge(AchievementBadge.ENGAGEMENT_KING);
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking achievements: " + e.getMessage());
        }
    }
    
    // Award a badge to the user
    private void awardBadge(AchievementBadge badge) {
        try {
            // Insert into user_badges table
            String sql = "INSERT INTO user_badges (user_id, badge_id, earned_at) VALUES (?, ?, ?)";
            PreparedStatement stmt = dbConnection.prepareStatement(sql);
            stmt.setString(1, userId);
            stmt.setInt(2, badge.getBadgeId());
            stmt.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            stmt.executeUpdate();
            stmt.close();
            
            // Update local cache
            earnedBadges.put(badge, true);
            int bonusPoints = badge.getBonusPoints();
            
            // Record badge achievement as an activity
            String activitySql = "INSERT INTO activities (user_id, type_id, timestamp, points_earned, details) " +
                               "VALUES (?, ?, ?, ?, ?)";
            PreparedStatement activityStmt = dbConnection.prepareStatement(activitySql);
            activityStmt.setString(1, userId);
            activityStmt.setInt(2, ActivityType.DAILY_LOGIN.getTypeId()); // Using DAILY_LOGIN as a generic type
            activityStmt.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            activityStmt.setInt(4, bonusPoints);
            activityStmt.setString(5, "Earned " + badge.getName() + " badge: " + 
                                    badge.getDescription() + " (+" + bonusPoints + " points)");
            activityStmt.executeUpdate();
            activityStmt.close();
            
            // Add badge bonus points
            addPoints(bonusPoints);
            
            // Update local activity history
            Activity badgeActivity = new Activity(
                ActivityType.DAILY_LOGIN, // Using DAILY_LOGIN as a generic type
                LocalDateTime.now(),
                bonusPoints,
                "Earned " + badge.getName() + " badge: " + badge.getDescription() + " (+" + bonusPoints + " points)"
            );
            activityHistory.add(badgeActivity);
            
        } catch (SQLException e) {
            System.err.println("Error awarding badge: " + e.getMessage());
        }
    }
    
    // Get progress to next tier as percentage
    public double getProgressToNextTier() {
        MembershipTier currentTier = getTier();
        
        // If already at highest tier, return 100%
        if (currentTier == MembershipTier.PLATINUM) {
            return 100.0;
        }
        
        // Calculate progress percentage
        int tierMin = currentTier.getMinPoints();
        int tierMax = currentTier.getMaxPoints();
        int pointsInTier = totalPoints - tierMin;
        int tierRange = tierMax - tierMin + 1;
        
        return (pointsInTier * 100.0) / tierRange;
    }
    
    // Get formatted progress bar for UI display
    public String getProgressBarDisplay() {
        double progress = getProgressToNextTier();
        MembershipTier nextTier = getNextTier();
        
        // Create a visual progress bar (20 characters wide)
        int filledBars = (int)(progress / 5); // 100% / 5 = 20 bars
        StringBuilder progressBar = new StringBuilder("[");
        
        for (int i = 0; i < 20; i++) {
            if (i < filledBars) {
                progressBar.append("■");
            } else {
                progressBar.append("□");
            }
        }
        
        progressBar.append("]");
        
        // Format the display string
        return String.format("%s %d%% to %s! %d points needed", 
                            progressBar.toString(),
                            (int)progress,
                            nextTier.name(),
                            getPointsNeededForNextTier());
    }
    
    // Get next tier
    public MembershipTier getNextTier() {
        MembershipTier currentTier = getTier();
        
        switch (currentTier) {
            case BRONZE:
                return MembershipTier.SILVER;
            case SILVER:
                return MembershipTier.GOLD;
            case GOLD:
                return MembershipTier.PLATINUM;
            default:
                return MembershipTier.PLATINUM;
        }
    }
    
    // Get points needed for next tier
    public int getPointsNeededForNextTier() {
        MembershipTier currentTier = getTier();
        
        // If already at highest tier, return 0
        if (currentTier == MembershipTier.PLATINUM) {
            return 0;
        }
        
        return currentTier.getMaxPoints() + 1 - totalPoints;
    }

    // Calculate points based on activity type and user's tier multiplier
    private int calculatePoints(ActivityType type) {
        double points = type.getBasePoints() * tier.getPointMultiplier();
        
        // Apply Power User Hours bonus (6-9 PM)
        LocalTime currentTime = LocalTime.now();
        LocalTime startPowerHour = LocalTime.of(18, 0); // 6 PM
        LocalTime endPowerHour = LocalTime.of(21, 0);   // 9 PM
        
        if (currentTime.isAfter(startPowerHour) && currentTime.isBefore(endPowerHour)) {
            points *= 2.0; // Double points during power hours
        }
        
        return (int) points;
    }
    
    // Apply points decay based on user's tier
    public void applyPointsDecay() {
        LocalDateTime now = LocalDateTime.now();
        long daysSinceLastDecay = ChronoUnit.DAYS.between(lastPointsDecayDate, now);
        
        // Apply decay if at least 7 days have passed
        if (daysSinceLastDecay >= 7) {
            int weeksElapsed = (int) (daysSinceLastDecay / 7);
            double decayRate = tier.getWeeklyDecayRate();
            
            for (int i = 0; i < weeksElapsed; i++) {
                int pointsToDecay = (int) (totalPoints * decayRate);
                totalPoints = Math.max(0, totalPoints - pointsToDecay);
                
                // Record decay as an activity
                Activity decayActivity = new Activity(
                    ActivityType.POINTS_DECAY, 
                    -pointsToDecay, 
                    "Weekly points decay: -" + pointsToDecay + " points"
                );
                activityHistory.add(decayActivity);
            }
            
            // Update tier after decay
            updateTier();
            lastPointsDecayDate = now.minusDays(daysSinceLastDecay % 7);
        }
    }

    // Handle daily login and streaks
    public void login() {
        LocalDateTime now = LocalDateTime.now();
        
        // Apply points decay before processing login
        applyPointsDecay();
        
        if (lastLoginDate == null) {
            // First login
            currentLoginStreak = 1;
        } else {
            // Check if the last login was yesterday
            LocalDateTime yesterday = now.minusDays(1);
            if (lastLoginDate.toLocalDate().equals(yesterday.toLocalDate())) {
                currentLoginStreak++;
            } else if (now.minusDays(3).isAfter(lastLoginDate)) {
                // Reset streak if inactive for 3+ days
                currentLoginStreak = 1;
            }
            // If login is on the same day, don't change streak or award points
            else if (!lastLoginDate.toLocalDate().equals(now.toLocalDate())) {
                currentLoginStreak = 1;
            } else {
                // Same day login, no points
                lastLoginDate = now;
                return;
            }
        }
        
        lastLoginDate = now;
        recordActivity(ActivityType.DAILY_LOGIN, "Daily login streak: " + currentLoginStreak);
    }

    // Follow another user
    public void followUser(User userToFollow) {
        // Initialize following list if it doesn't exist
        if (following == null) {
            following = new ArrayList<>();
        }
        
        if (!following.contains(userToFollow.getUserId())) {
            following.add(userToFollow.getUserId());
            userToFollow.addFollower(this.userId);
            
            recordActivity(ActivityType.FOLLOW, "Followed user: " + userToFollow.getUsername());
        }
    }

    // Add a follower
    public void addFollower(String followerId) {
        if (!followers.contains(followerId)) {
            followers.add(followerId);
        }
    }

    // Create a post
    public void createPost(boolean isVideo) {
        if (isVideo) {
            recordActivity(ActivityType.VIDEO_POST, "Created a video post");
        } else {
            recordActivity(ActivityType.POST, "Created a post");
        }
    }

    // Create a story
    public void createStory() {
        recordActivity(ActivityType.STORY, "Created a story");
    }

    // Like content
    public void likeContent(String contentId) {
        recordActivity(ActivityType.LIKE, "Liked content: " + contentId);
    }

    // Comment on content
    public void commentOnContent(String contentId, boolean isReply) {
        if (isReply) {
            recordActivity(ActivityType.COMMENT_REPLY, "Replied to comment on: " + contentId);
        } else {
            recordActivity(ActivityType.COMMENT, "Commented on: " + contentId);
        }
    }

    // Share content
    public void shareContent(String contentId) {
        recordActivity(ActivityType.SHARE, "Shared content: " + contentId);
    }

    @Override
    public int compareTo(User other) {
        // For PriorityQueue to sort users by points (descending)
        return Integer.compare(other.totalPoints, this.totalPoints);
    }
}

// Main point system manager class
class PointSystem {
    private Map<String, User> users;
    private PriorityQueue<User> leaderboard;
    private Map<String, LocalDateTime> trendingPosts; // Track trending posts and when they started trending
    private List<CollaborativeChallenge> activeCollaborativeChallenges;
    private Random random;

    public PointSystem() {
        this.users = new HashMap<>();
        this.leaderboard = new PriorityQueue<>();
        this.trendingPosts = new HashMap<>();
        this.activeCollaborativeChallenges = new ArrayList<>();
        this.random = new Random();
    }

    // Register a new user
    public User registerUser(String userId, String username) {
        User newUser = new User(userId, username);
        users.put(userId, newUser);
        leaderboard.add(newUser);
        return newUser;
    }

    // Get user by ID
    public User getUser(String userId) {
        return users.get(userId);
    }

    // Update leaderboard (call after significant point changes)
    public void updateLeaderboard() {
        leaderboard.clear();
        leaderboard.addAll(users.values());
    }
    
    // Apply weekly points decay to all users
    public void applyWeeklyPointsDecay() {
        for (User user : users.values()) {
            user.applyPointsDecay();
        }
        // Update leaderboard after decay
        updateLeaderboard();
    }

    // Get top N users
    public List<User> getTopUsers(int n) {
        List<User> topUsers = new ArrayList<>();
        PriorityQueue<User> tempQueue = new PriorityQueue<>(leaderboard);
        
        for (int i = 0; i < n && !tempQueue.isEmpty(); i++) {
            topUsers.add(tempQueue.poll());
        }
        
        return topUsers;
    }

    // Get users by tier
    public List<User> getUsersByTier(MembershipTier tier) {
        List<User> tierUsers = new ArrayList<>();
        
        for (User user : users.values()) {
            if (user.getTier() == tier) {
                tierUsers.add(user);
            }
        }
        
        return tierUsers;
    }
    
    // Mark a post as trending (will earn 3x points for 24 hours)
    public void markPostAsTrending(String postId) {
        trendingPosts.put(postId, LocalDateTime.now());
    }
    
    // Check if a post is trending and within the 24-hour window
    public boolean isPostTrending(String postId) {
        if (trendingPosts.containsKey(postId)) {
            LocalDateTime trendingStartTime = trendingPosts.get(postId);
            LocalDateTime now = LocalDateTime.now();
            
            // Check if post has been trending for less than 24 hours
            if (now.isBefore(trendingStartTime.plusHours(24))) {
                return true;
            } else {
                // Remove from trending if 24 hours have passed
                trendingPosts.remove(postId);
            }
        }
        return false;
    }
    
    // Calculate points for interaction with a post, considering trending status
    public int calculatePostInteractionPoints(String postId, ActivityType activityType, MembershipTier userTier) {
        double basePoints = activityType.getBasePoints() * userTier.getPointMultiplier();
        
        // Apply trending bonus if applicable
        if (isPostTrending(postId)) {
            basePoints *= 3.0; // 200% bonus (3x total) for trending posts
        }
        
        // Apply Power User Hours bonus (6-9 PM)
        LocalTime currentTime = LocalTime.now();
        LocalTime startPowerHour = LocalTime.of(18, 0); // 6 PM
        LocalTime endPowerHour = LocalTime.of(21, 0);   // 9 PM
        
        if (currentTime.isAfter(startPowerHour) && currentTime.isBefore(endPowerHour)) {
            basePoints *= 2.0; // Double points during power hours
        }
        
        return (int) basePoints;
    }
    
    // Create a new collaborative challenge
    public CollaborativeChallenge createCollaborativeChallenge(String name, String description, 
                                                              int targetPoints, int durationHours, 
                                                              String reward) {
        String challengeId = "challenge-" + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = startTime.plusHours(durationHours);
        
        CollaborativeChallenge challenge = new CollaborativeChallenge(
            challengeId, name, description, targetPoints, startTime, endTime, reward
        );
        
        activeCollaborativeChallenges.add(challenge);
        return challenge;
    }
    
    // Join a collaborative challenge
    public boolean joinCollaborativeChallenge(String userId, String challengeId) {
        User user = users.get(userId);
        if (user == null) {
            return false;
        }
        
        for (CollaborativeChallenge challenge : activeCollaborativeChallenges) {
            if (challenge.getChallengeId().equals(challengeId) && challenge.isActive()) {
                challenge.addParticipant(userId);
                user.joinChallenge(challengeId);
                return true;
            }
        }
        
        return false;
    }
    
    // Contribute points to a collaborative challenge
    public boolean contributeToChallenge(String userId, String challengeId, int points) {
        User user = users.get(userId);
        if (user == null || !user.getParticipatingChallenges().contains(challengeId)) {
            return false;
        }
        
        for (CollaborativeChallenge challenge : activeCollaborativeChallenges) {
            if (challenge.getChallengeId().equals(challengeId) && challenge.isActive()) {
                challenge.addPoints(points);
                
                // Check if challenge is completed
                if (challenge.isCompleted()) {
                    completeChallenge(challenge);
                }
                
                return true;
            }
        }
}

// Example usage
class PointSystemDemo {
    public static void main(String[] args) {
        PointSystem system = new PointSystem();
        
        // Register users
        User user1 = system.registerUser("user1", "John Doe");
        User user2 = system.registerUser("user2", "Jane Smith");
        
        // Simulate activities
        user1.login();  // Daily login
        user1.createPost(false);  // Regular post
        user1.createPost(true);   // Video post
        user1.followUser(user2);  // Follow another user
        
        // Mark a post as trending
        String trendingPostId = "post1";
        system.markPostAsTrending(trendingPostId);
        
        user2.login();  // Daily login
        user2.createStory();  // Create story
        
        // Interactions with trending post will earn 3x points
        int likePoints = system.calculatePostInteractionPoints(trendingPostId, ActivityType.LIKE, user2.getTier());
        user2.addPoints(likePoints);
        System.out.println("User earned " + likePoints + " points for liking a trending post");
        
        user2.commentOnContent("post1", false);  // Comment
        user2.shareContent("post1");  // Share content
        
        // Print user information
        System.out.println("User: " + user1.getUsername());
        System.out.println("Points: " + user1.getTotalPoints());
        System.out.println("Tier: " + user1.getTier());
        System.out.println("Perks: " + user1.getTier().getPerks());
        
        System.out.println("\nUser: " + user2.getUsername());
        System.out.println("Points: " + user2.getTotalPoints());
        System.out.println("Tier: " + user2.getTier());
        System.out.println("Perks: " + user2.getTier().getPerks());
        
        // Simulate weekly decay
        System.out.println("\nSimulating weekly points decay...");
        system.applyWeeklyPointsDecay();
        
        // Print updated user information after decay
        System.out.println("\nAfter decay:");
        System.out.println("User: " + user1.getUsername());
        System.out.println("Points: " + user1.getTotalPoints());
        System.out.println("Tier: " + user1.getTier());
        System.out.println("Perks: " + user1.getTier().getPerks());
        
        System.out.println("\nUser: " + user2.getUsername());
        System.out.println("Points: " + user2.getTotalPoints());
        System.out.println("Tier: " + user2.getTier());
        System.out.println("Perks: " + user2.getTier().getPerks());
        
        // Get top users
        System.out.println("\nTop Users:");
        List<User> topUsers = system.getTopUsers(5);
        for (User user : topUsers) {
            System.out.println(user.getUsername() + ": " + user.getTotalPoints() + " points");
            System.out.println("Tier: " + user.getTier() + " - " + user.getTier().getPerks());
        }
    }
}
