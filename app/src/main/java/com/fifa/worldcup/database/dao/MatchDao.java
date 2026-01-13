package com.fifa.worldcup.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.fifa.worldcup.model.Match;

import java.util.List;

/**
 * Data Access Object for Match entity
 */
@Dao
public interface MatchDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Match match);
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Match> matches);
    
    @Update
    void update(Match match);
    
    @Delete
    void delete(Match match);
    
    @Query("DELETE FROM matches WHERE id = :matchId")
    void deleteById(int matchId);
    
    @Query("DELETE FROM matches")
    void deleteAll();
    
    @Query("DELETE FROM matches WHERE stage = 'GROUP'")
    void deleteAllGroupMatches();
    
    @Query("DELETE FROM matches WHERE stage != 'GROUP'")
    void deleteAllKnockoutMatches();
    
    @Query("SELECT * FROM matches WHERE id = :id")
    Match getById(int id);
    
    @Query("SELECT * FROM matches ORDER BY match_number ASC")
    List<Match> getAll();
    
    @Query("SELECT * FROM matches WHERE stage = 'GROUP' ORDER BY match_number ASC")
    List<Match> getAllGroupMatches();
    
    @Query("SELECT * FROM matches WHERE stage != 'GROUP' ORDER BY match_number ASC")
    List<Match> getAllKnockoutMatches();
    
    @Query("SELECT * FROM matches WHERE group_name = :group ORDER BY match_number ASC")
    List<Match> getByGroup(String group);
    
    @Query("SELECT * FROM matches WHERE stage = :stage ORDER BY match_number ASC")
    List<Match> getByStage(String stage);
    
    @Query("SELECT * FROM matches WHERE team1_id = :teamId OR team2_id = :teamId ORDER BY match_number ASC")
    List<Match> getByTeam(int teamId);
    
    @Query("SELECT * FROM matches WHERE completed = 1 ORDER BY match_number ASC")
    List<Match> getCompletedMatches();
    
    @Query("SELECT * FROM matches WHERE completed = 0 ORDER BY match_number ASC")
    List<Match> getPendingMatches();
    
    @Query("SELECT * FROM matches WHERE completed = 1 AND stage = 'GROUP' ORDER BY match_number ASC")
    List<Match> getCompletedGroupMatches();
    
    @Query("SELECT * FROM matches WHERE completed = 1 AND (team1_id = :teamId OR team2_id = :teamId) ORDER BY match_number ASC")
    List<Match> getCompletedMatchesByTeam(int teamId);
    
    @Query("SELECT * FROM matches WHERE completed = 1 AND group_name = :group ORDER BY match_number ASC")
    List<Match> getCompletedMatchesByGroup(String group);
    
    @Query("SELECT COUNT(*) FROM matches")
    int getCount();
    
    @Query("SELECT COUNT(*) FROM matches WHERE stage = 'GROUP'")
    int getGroupMatchCount();
    
    @Query("SELECT COUNT(*) FROM matches WHERE completed = 1")
    int getCompletedCount();
    
    @Query("SELECT COUNT(*) FROM matches WHERE completed = 1 AND stage = 'GROUP'")
    int getCompletedGroupMatchCount();
    
    @Query("SELECT MAX(id) FROM matches")
    Integer getMaxId();
    
    @Query("SELECT MAX(match_number) FROM matches")
    Integer getMaxMatchNumber();
    
    @Query("UPDATE matches SET " +
            "team1_score = :team1Score, " +
            "team2_score = :team2Score, " +
            "completed = :completed " +
            "WHERE id = :matchId")
    void updateScore(int matchId, int team1Score, int team2Score, boolean completed);
    
    @Query("UPDATE matches SET " +
            "team1_score = :team1Score, " +
            "team2_score = :team2Score, " +
            "team1_penalty_score = :team1PenaltyScore, " +
            "team2_penalty_score = :team2PenaltyScore, " +
            "completed = :completed " +
            "WHERE id = :matchId")
    void updateScoreWithPenalties(int matchId, int team1Score, int team2Score,
                                  Integer team1PenaltyScore, Integer team2PenaltyScore, boolean completed);
    
    @Query("UPDATE matches SET " +
            "team1_score = 0, " +
            "team2_score = 0, " +
            "team1_penalty_score = NULL, " +
            "team2_penalty_score = NULL, " +
            "completed = 0 " +
            "WHERE id = :matchId")
    void clearResult(int matchId);
    
    @Query("SELECT * FROM matches WHERE " +
            "((team1_id = :team1Id AND team2_id = :team2Id) OR " +
            "(team1_id = :team2Id AND team2_id = :team1Id)) AND " +
            "stage = 'GROUP' AND completed = 1 " +
            "LIMIT 1")
    Match getHeadToHeadMatch(int team1Id, int team2Id);
}
