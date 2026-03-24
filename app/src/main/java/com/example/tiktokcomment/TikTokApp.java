package com.example.tiktokcomment;

import android.app.Application;

public class TikTokApp extends Application {
    private NetworkMonitor networkMonitor;

    @Override
    public void onCreate() {
        super.onCreate();
        
        // Start global network monitoring for notifications
        networkMonitor = new NetworkMonitor(this, null);
        networkMonitor.startMonitoring();
    }
}
