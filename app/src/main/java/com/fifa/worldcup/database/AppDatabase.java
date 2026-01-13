package com.fifa.worldcup.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.fifa.worldcup.database.dao.KnockoutMatchDao;
import com.fifa.worldcup.database.dao.MatchDao;
import com.fifa.worldcup.database.dao.TeamDao;
import com.fifa.worldcup.model.KnockoutMatch;
import com.fifa.worldcup.model.Match;
import com.fifa.worldcup.model.Team;

/**
 * Room Database for FIFA World Cup Management System
 */
@Database(entities = {Team.class, Match.class, KnockoutMatch.class}, version = 1, exportSchema = true)
public abstract class AppDatabase extends RoomDatabase {
    
    private static final String DATABASE_NAME = "fifa_worldcup.db";
    private static volatile AppDatabase INSTANCE;
    
    public abstract TeamDao teamDao();
    public abstract MatchDao matchDao();
    public abstract KnockoutMatchDao knockoutMatchDao();
    
    /**
     * Get singleton instance of the database
     */
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            DATABASE_NAME
                    )
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()  // For simplicity; use async in production
                    .build();
                }
            }
        }
        return INSTANCE;
    }
    
    /**
     * Close the database instance
     */
    public static void closeDatabase() {
        if (INSTANCE != null) {
            if (INSTANCE.isOpen()) {
                INSTANCE.close();
            }
            INSTANCE = null;
        }
    }
}
