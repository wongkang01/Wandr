package com.example.Wandr;

import android.app.Application;
import com.google.firebase.FirebaseApp;

public class WandrApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseApp.initializeApp(this);
    }
} 