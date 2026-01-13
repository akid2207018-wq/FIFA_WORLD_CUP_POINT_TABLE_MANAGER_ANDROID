package com.fifa.worldcup.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.fifa.worldcup.model.Team;

import java.util.List;

/**
 * Data Access Object for Team entity
 */
@Dao
public interface TeamDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Team team);
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Team> teams);
    
    @Update
    void update(Team team);
    
    @Delete
    void delete(Team team);
    
    @Query("DELETE FROM teams WHERE id = :teamId")
    void deleteById(int teamId);
    
    @Query("DELETE FROM teams")
    void deleteAll();
    
    @Query("SELECT * FROM teams WHERE id = :id")
    Team getById(int id);
    
    @Query("SELECT * FROM teams WHERE name = :name LIMIT 1")
    Team getByName(String name);
    
    @Query("SELECT * FROM teams WHERE code = :code LIMIT 1")
    Team getByCode(String code);
    
    @Query("SELECT * FROM teams ORDER BY name ASC")
    List<Team> getAll();
    
    @Query("SELECT * FROM teams WHERE group_name = :group ORDER BY points DESC, goal_difference DESC, goals_for DESC")
    List<Team> getByGroup(String group);
    
    @Query("SELECT * FROM teams WHERE qualified = 1 ORDER BY group_name ASC, points DESC")
    List<Team> getQualifiedTeams();
    
    @Query("SELECT COUNT(*) FROM teams")
    int getCount();
    
    @Query("SELECT COUNT(*) FROM teams WHERE group_name = :group")
    int getCountByGroup(String group);
    
    @Query("SELECT DISTINCT group_name FROM teams ORDER BY group_name ASC")
    List<String> getAllGroups();
    
    @Query("UPDATE teams SET qualified = :qualified WHERE id = :teamId")
    void updateQualifiedStatus(int teamId, boolean qualified);
    
    @Query("UPDATE teams SET " +
            "played = :played, " +
            "won = :won, " +
            "drawn = :drawn, " +
            "lost = :lost, " +
            "goals_for = :goalsFor, " +
            "goals_against = :goalsAgainst, " +
            "goal_difference = :goalDifference, " +
            "points = :points " +
            "WHERE id = :teamId")
    void updateStatistics(int teamId, int played, int won, int drawn, int lost,
                          int goalsFor, int goalsAgainst, int goalDifference, int points);
    
    @Query("UPDATE teams SET " +
            "played = 0, " +
            "won = 0, " +
            "drawn = 0, " +
            "lost = 0, " +
            "goals_for = 0, " +
            "goals_against = 0, " +
            "goal_difference = 0, " +
            "points = 0, " +
            "qualified = 0")
    void resetAllStatistics();
    
    @Query("UPDATE teams SET " +
            "played = 0, " +
            "won = 0, " +
            "drawn = 0, " +
            "lost = 0, " +
            "goals_for = 0, " +
            "goals_against = 0, " +
            "goal_difference = 0, " +
            "points = 0, " +
            "qualified = 0 " +
            "WHERE id = :teamId")
    void resetStatistics(int teamId);
    
    @Query("SELECT EXISTS(SELECT 1 FROM teams WHERE name = :name)")
    boolean existsByName(String name);
    
    @Query("SELECT EXISTS(SELECT 1 FROM teams WHERE code = :code)")
    boolean existsByCode(String code);
    
    @Query("SELECT MAX(id) FROM teams")
    Integer getMaxId();
}
