package com.example.Wandr.API;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.app.Activity;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.Wandr.Utils.Container;
import com.example.Wandr.config.AppConfig;
import com.google.api.HttpOrBuilder;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.Buffer;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;

public class API {
    private final String baseUrl;

    private final String token;
    private final String TAG = "API";
    public API() {
        baseUrl = AppConfig.getApiUrl();
        token = AppConfig.getToken();
    }

    private HttpURLConnection getConnection(String endpoint, HttpMethod method, boolean isJson) {
        try {
            URL url = new URL(baseUrl + endpoint);
            Log.i("API", "Connecting to: " + url);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod(method.getMethod());
            if (isJson) {
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty("Authorization", "Bearer " + token);
            }
            return connection;
        } catch (Exception e) {
            Log.e("API", "Error creating connection: ", e);
            return null;
        }
    }

    public void getActivities(Container<JSONArray> activities) {
        try {
            HttpURLConnection connection = getConnection("/activities/load/all", HttpMethod.GET, true);
            if (connection != null) {
                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    InputStream in = connection.getInputStream();
                    String res = convertStreamToString(in);
                    in.close();
                    Log.d("API", "Response: " + res);

                    JSONObject jsonObject = new JSONObject(res);
                    JSONArray activities_list = jsonObject.getJSONArray("data");
                    if (activities_list.length() == 0) {
                        Log.d("API", "No activities found");
                    } else {
                        activities.set(activities_list);
                    }
                } else {
                    Log.e("API", "Error: " + responseCode);
                }
            }
        } catch(Exception e) {
            Log.e("API", "Error fetching activities: ", e);
        }
    }

    public boolean createUser(JSONObject jsonObject) {
        try {
            HttpURLConnection connection = getConnection("/users", HttpMethod.POST, true);
            if (connection != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Accept", "application/json");

                // Write the JSON data to the output stream
                OutputStream os = connection.getOutputStream();
                Log.d(TAG, "Creating user: " + jsonObject.toString());
                os.write(jsonObject.toString().getBytes());
                os.flush();
                os.close();

                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_CREATED) {
                    InputStream in = connection.getInputStream();
                    String res = convertStreamToString(in);
                    in.close();
                    Log.d("API", "Response: " + res);
                    return true;
                } else {
                    throw new IOException("HTTP error code: " + responseCode);
                }
            }
        } catch(Exception e) {
            Log.e("API", "Error creating user: ", e);
            return false;
        }
        return false;
    }

    public void getActivityById(Container<JSONObject> activity, String id) {
        try {
            HttpURLConnection connection = getConnection("/activities/" + id, HttpMethod.GET, true);
            if (connection != null) {
                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    InputStream in = connection.getInputStream();
                    String res = convertStreamToString(in);
                    in.close();
                    Log.d("API", "Response: " + res);

                    JSONObject jsonObject = new JSONObject(res);
                    JSONObject activityObject = jsonObject.getJSONObject("data");
                    if (activityObject.length() == 0) {
                        Log.d("API", "No activity found");
                    } else {
                        activity.set(activityObject);
                    }
                } else {
                    Log.e("API", "Error: " + responseCode);
                }
            }
        } catch(Exception e) {
            Log.e("API", "Error fetching activity by ID: ", e);
        }
    }

    public boolean uploadActivity(JSONObject jsonObject) throws Exception {
        try {
            HttpURLConnection connection = getConnection("/activities", HttpMethod.POST, true);
            if (connection != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Accept", "application/json");

                // Write the JSON data to the output stream
                OutputStream os = connection.getOutputStream();
                Log.d(TAG, "Uploading activity: " + jsonObject.toString());
                os.write(jsonObject.toString().getBytes());
                os.flush();
                os.close();

                int responseCode = connection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_CREATED) {
                    InputStream in = connection.getInputStream();
                    String res = convertStreamToString(in);
                    in.close();
                    Log.d("API", "Response: " + res);
                    return true;
                } else {
                    throw new IOException("HTTP error code: " + responseCode);
                }
            }
        } catch(Exception e) {
            Log.e("API", "Error uploading activity: ", e);
            throw new Exception("Error uploading activity", e);
        }
        return false;
    }

    public ArrayList<String> getTags(SharedPreferences prefs) {
        String tagJson = prefs.getString("tags", "");
        ArrayList<String> predefinedTags = new ArrayList<>();
        Type type = null;
        Gson gson = new Gson();
        if (tagJson != null) {
            type = new TypeToken<ArrayList<String>>() {
            }.getType();
            predefinedTags = gson.fromJson(tagJson, type);
        }
        return predefinedTags;
    }

    public enum HttpMethod {
        GET("GET"),
        POST("POST"),
        PUT("PUT"),
        DELETE("DELETE"),
        PATCH("PATCH"),
        OPTIONS("OPTIONS"),
        HEAD("HEAD");

        private final String method;

        // Private constructor to initialize the enum constant with its method string.
        private HttpMethod(String method) {
            this.method = method;
        }

        // Getter method to retrieve the string value of the HTTP method.
        public String getMethod() {
            return method;
        }
    }

    public static String convertStreamToString(InputStream inputStream){

        BufferedReader reader = null;
        String outString;

        StringBuffer buffer = new StringBuffer();
        if (inputStream == null) {
            // Nothing to do.
            return null;
        }
        reader = new BufferedReader(new InputStreamReader(inputStream));
        String line;

        try{
            while ((line = reader.readLine()) != null) {
                buffer.append(line + "\n");
            }

        } catch( IOException e){
            e.printStackTrace();

        }
        if (buffer.length() == 0) {
            // Stream was empty.  No point in parsing.
            return null;
        }
        outString = buffer.toString();
        Log.i("API",outString);
        return outString;

    }
}
