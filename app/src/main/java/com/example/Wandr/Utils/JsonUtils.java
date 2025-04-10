package com.example.Wandr.Utils;

import android.content.Context;
import android.util.Log;

import com.example.Wandr.Models.Comment;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class JsonUtils {
    private static final String TAG = "JsonUtils";
    private static final String JSON_FILE_PATH = "sample_responses/activities.json";
    private static final String INTERNAL_FILE_NAME = "activities.json";

    private static void copyAssetToInternal(Context context) {
        try {
            InputStream is = context.getAssets().open(JSON_FILE_PATH);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            StringBuilder stringBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line);
            }
            reader.close();

            File internalFile = new File(context.getFilesDir(), INTERNAL_FILE_NAME);
            FileWriter writer = new FileWriter(internalFile);
            writer.write(stringBuilder.toString());
            writer.close();
        } catch (IOException e) {
            Log.e(TAG, "Error copying asset to internal storage: " + e.getMessage());
        }
    }

    public static JsonObject readJsonFile(Context context) {
        // First try to read from internal storage
        File internalFile = new File(context.getFilesDir(), INTERNAL_FILE_NAME);
        if (!internalFile.exists()) {
            // If internal file doesn't exist, copy from assets first
            copyAssetToInternal(context);
        }

        try {
            BufferedReader reader = new BufferedReader(new FileReader(internalFile));
            StringBuilder stringBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line);
            }
            reader.close();
            return JsonParser.parseString(stringBuilder.toString()).getAsJsonObject();
        } catch (IOException e) {
            Log.e(TAG, "Error reading from internal storage: " + e.getMessage());
            return null;
        }
    }

    public static List<Comment> getCommentsForActivity(Context context, String activityId) {
        List<Comment> comments = new ArrayList<>();
        JsonObject jsonObject = readJsonFile(context);
        
        if (jsonObject != null && jsonObject.has("data")) {
            JsonArray activities = jsonObject.getAsJsonArray("data");
            for (JsonElement element : activities) {
                JsonObject activity = element.getAsJsonObject();
                if (activity.get("activity_id").getAsString().equals(activityId)) {
                    JsonArray commentsArray = activity.getAsJsonArray("comments");
                    for (JsonElement commentElement : commentsArray) {
                        JsonObject commentObj = commentElement.getAsJsonObject();
                        JsonObject userObj = commentObj.getAsJsonObject("user");
                        
                        String commentId = commentObj.has("id") ? 
                            commentObj.get("id").getAsString() : 
                            java.util.UUID.randomUUID().toString();
                            
                        String timestamp = commentObj.has("timestamp") ? 
                            commentObj.get("timestamp").getAsString() : 
                            java.text.SimpleDateFormat.getDateTimeInstance().format(new java.util.Date());
                        
                        Comment comment = new Comment(
                            commentId,
                            userObj.get("uuid").getAsString(),
                            userObj.get("username").getAsString(),
                            commentObj.get("text").getAsString(),
                            timestamp,
                            null
                        );
                        comments.add(comment);
                    }
                    break;
                }
            }
        }
        return comments;
    }

    public static boolean addCommentToActivity(Context context, String activityId, Comment newComment) {
        JsonObject jsonObject = readJsonFile(context);
        if (jsonObject == null) return false;

        JsonArray activities = jsonObject.getAsJsonArray("data");
        boolean found = false;

        for (JsonElement element : activities) {
            JsonObject activity = element.getAsJsonObject();
            if (activity.get("activity_id").getAsString().equals(activityId)) {
                JsonArray commentsArray = activity.getAsJsonArray("comments");
                
                JsonObject commentObj = new JsonObject();
                JsonObject userObj = new JsonObject();
                
                userObj.addProperty("username", newComment.getUsername());
                userObj.addProperty("uuid", newComment.getUserId());
                
                commentObj.add("user", userObj);
                commentObj.addProperty("text", newComment.getText());
                
                commentsArray.add(commentObj);
                found = true;
                break;
            }
        }

        if (found) {
            try {
                File internalFile = new File(context.getFilesDir(), INTERNAL_FILE_NAME);
                FileWriter writer = new FileWriter(internalFile);
                writer.write(jsonObject.toString());
                writer.close();
                return true;
            } catch (IOException e) {
                Log.e(TAG, "Error writing to JSON file: " + e.getMessage());
                return false;
            }
        }
        return false;
    }
} 