package com.fifa.worldcup;

import android.app.Application;

import com.fifa.worldcup.database.AppDatabase;

/**
 * Application class for FIFA World Cup Manager
 */
public class FifaWorldCupApp extends Application {
    
    private static FifaWorldCupApp instance;
    private AppDatabase database;
    
    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        
        // Initialize database
        database = AppDatabase.getInstance(this);
    }
    
    public static FifaWorldCupApp getInstance() {
        return instance;
    }
    
    public AppDatabase getDatabase() {
        return database;
    }
    
    @Override
    public void onTerminate() {
        super.onTerminate();
        AppDatabase.closeDatabase();
    }
}
