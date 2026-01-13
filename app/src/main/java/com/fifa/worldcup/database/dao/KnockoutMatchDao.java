package com.fifa.worldcup.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.fifa.worldcup.model.KnockoutMatch;

import java.util.List;

/**
 * Data Access Object for KnockoutMatch entity
 */
@Dao
public interface KnockoutMatchDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(KnockoutMatch match);
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<KnockoutMatch> matches);
    
    @Update
    void update(KnockoutMatch match);
    
    @Delete
    void delete(KnockoutMatch match);
    
    @Query("DELETE FROM knockout_matches WHERE id = :matchId")
    void deleteById(int matchId);
    
    @Query("DELETE FROM knockout_matches")
    void deleteAll();
    
    @Query("SELECT * FROM knockout_matches WHERE id = :id")
    KnockoutMatch getById(int id);
    
    @Query("SELECT * FROM knockout_matches ORDER BY match_number ASC")
    List<KnockoutMatch> getAll();
    
    @Query("SELECT * FROM knockout_matches WHERE round = :round ORDER BY match_number ASC")
    List<KnockoutMatch> getByRound(String round);
    
    @Query("SELECT * FROM knockout_matches WHERE round = 'ROUND_16' ORDER BY match_number ASC")
    List<KnockoutMatch> getRoundOf16Matches();
    
    @Query("SELECT * FROM knockout_matches WHERE round = 'QUARTER' ORDER BY match_number ASC")
    List<KnockoutMatch> getQuarterFinalMatches();
    
    @Query("SELECT * FROM knockout_matches WHERE round = 'SEMI' ORDER BY match_number ASC")
    List<KnockoutMatch> getSemiFinalMatches();
    
    @Query("SELECT * FROM knockout_matches WHERE round = 'THIRD_PLACE' LIMIT 1")
    KnockoutMatch getThirdPlaceMatch();
    
    @Query("SELECT * FROM knockout_matches WHERE round = 'FINAL' LIMIT 1")
    KnockoutMatch getFinalMatch();
    
    @Query("SELECT * FROM knockout_matches WHERE completed = 1 ORDER BY match_number ASC")
    List<KnockoutMatch> getCompletedMatches();
    
    @Query("SELECT * FROM knockout_matches WHERE completed = 0 ORDER BY match_number ASC")
    List<KnockoutMatch> getPendingMatches();
    
    @Query("SELECT COUNT(*) FROM knockout_matches")
    int getCount();
    
    @Query("SELECT COUNT(*) FROM knockout_matches WHERE completed = 1")
    int getCompletedCount();
    
    @Query("SELECT MAX(id) FROM knockout_matches")
    Integer getMaxId();
    
    @Query("SELECT * FROM knockout_matches WHERE next_match_id = :nextMatchId ORDER BY match_number ASC")
    List<KnockoutMatch> getMatchesFeedingInto(int nextMatchId);
    
    @Query("UPDATE knockout_matches SET " +
            "team1_id = :team1Id, " +
            "team1_name = :team1Name " +
            "WHERE id = :matchId")
    void updateTeam1(int matchId, Integer team1Id, String team1Name);
    
    @Query("UPDATE knockout_matches SET " +
            "team2_id = :team2Id, " +
            "team2_name = :team2Name " +
            "WHERE id = :matchId")
    void updateTeam2(int matchId, Integer team2Id, String team2Name);
    
    @Query("UPDATE knockout_matches SET " +
            "team1_score = :team1Score, " +
            "team2_score = :team2Score, " +
            "team1_penalty_score = :team1PenaltyScore, " +
            "team2_penalty_score = :team2PenaltyScore, " +
            "winner_id = :winnerId, " +
            "winner_name = :winnerName, " +
            "completed = :completed " +
            "WHERE id = :matchId")
    void updateResult(int matchId, int team1Score, int team2Score,
                      Integer team1PenaltyScore, Integer team2PenaltyScore,
                      Integer winnerId, String winnerName, boolean completed);
    
    @Query("UPDATE knockout_matches SET " +
            "team1_score = 0, " +
            "team2_score = 0, " +
            "team1_penalty_score = NULL, " +
            "team2_penalty_score = NULL, " +
            "winner_id = NULL, " +
            "winner_name = NULL, " +
            "completed = 0 " +
            "WHERE id = :matchId")
    void clearResult(int matchId);
    
    @Query("SELECT winner_name FROM knockout_matches WHERE round = 'FINAL' AND completed = 1 LIMIT 1")
    String getChampion();
    
    @Query("SELECT winner_name FROM knockout_matches WHERE round = 'THIRD_PLACE' AND completed = 1 LIMIT 1")
    String getThirdPlace();
}
