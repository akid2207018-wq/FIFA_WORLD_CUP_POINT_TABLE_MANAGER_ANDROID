package com.fifa.worldcup.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Match entity representing a FIFA World Cup match (Group or Knockout stage)
 */
@Entity(tableName = "matches",
        foreignKeys = {
            @ForeignKey(entity = Team.class, parentColumns = "id", childColumns = "team1_id", onDelete = ForeignKey.CASCADE),
            @ForeignKey(entity = Team.class, parentColumns = "id", childColumns = "team2_id", onDelete = ForeignKey.CASCADE)
        },
        indices = {
            @Index(value = "group_name"),
            @Index(value = "stage"),
            @Index(value = "team1_id"),
            @Index(value = "team2_id")
        })
public class Match {
    
    @PrimaryKey
    private int id;
    
    @ColumnInfo(name = "team1_id")
    private int team1Id;
    
    @ColumnInfo(name = "team2_id")
    private int team2Id;
    
    @ColumnInfo(name = "team1_name")
    private String team1Name;
    
    @ColumnInfo(name = "team2_name")
    private String team2Name;
    
    @ColumnInfo(name = "team1_score", defaultValue = "0")
    private int team1Score;
    
    @ColumnInfo(name = "team2_score", defaultValue = "0")
    private int team2Score;
    
    @ColumnInfo(name = "stage")
    private String stage;  // GROUP, ROUND_OF_16, QUARTER_FINAL, SEMI_FINAL, THIRD_PLACE, FINAL
    
    @ColumnInfo(name = "group_name")
    private String group;  // A-H for group stage, null for knockout
    
    @ColumnInfo(name = "match_date")
    private Long matchDate;  // Unix timestamp
    
    @ColumnInfo(name = "match_number")
    private int matchNumber;
    
    @ColumnInfo(name = "completed", defaultValue = "0")
    private boolean completed;
    
    @ColumnInfo(name = "team1_penalty_score")
    private Integer team1PenaltyScore;
    
    @ColumnInfo(name = "team2_penalty_score")
    private Integer team2PenaltyScore;

    // Constructors
    public Match() {
    }

    public Match(int id, int team1Id, int team2Id, String team1Name, String team2Name, 
                 String stage, String group, int matchNumber) {
        this.id = id;
        this.team1Id = team1Id;
        this.team2Id = team2Id;
        this.team1Name = team1Name;
        this.team2Name = team2Name;
        this.team1Score = 0;
        this.team2Score = 0;
        this.stage = stage;
        this.group = group;
        this.matchNumber = matchNumber;
        this.completed = false;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTeam1Id() {
        return team1Id;
    }

    public void setTeam1Id(int team1Id) {
        this.team1Id = team1Id;
    }

    public int getTeam2Id() {
        return team2Id;
    }

    public void setTeam2Id(int team2Id) {
        this.team2Id = team2Id;
    }

    public String getTeam1Name() {
        return team1Name;
    }

    public void setTeam1Name(String team1Name) {
        this.team1Name = team1Name;
    }

    public String getTeam2Name() {
        return team2Name;
    }

    public void setTeam2Name(String team2Name) {
        this.team2Name = team2Name;
    }

    public int getTeam1Score() {
        return team1Score;
    }

    public void setTeam1Score(int team1Score) {
        this.team1Score = team1Score;
    }

    public int getTeam2Score() {
        return team2Score;
    }

    public void setTeam2Score(int team2Score) {
        this.team2Score = team2Score;
    }

    public String getStage() {
        return stage;
    }

    public void setStage(String stage) {
        this.stage = stage;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public Long getMatchDate() {
        return matchDate;
    }

    public void setMatchDate(Long matchDate) {
        this.matchDate = matchDate;
    }

    public int getMatchNumber() {
        return matchNumber;
    }

    public void setMatchNumber(int matchNumber) {
        this.matchNumber = matchNumber;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public Integer getTeam1PenaltyScore() {
        return team1PenaltyScore;
    }

    public void setTeam1PenaltyScore(Integer team1PenaltyScore) {
        this.team1PenaltyScore = team1PenaltyScore;
    }

    public Integer getTeam2PenaltyScore() {
        return team2PenaltyScore;
    }

    public void setTeam2PenaltyScore(Integer team2PenaltyScore) {
        this.team2PenaltyScore = team2PenaltyScore;
    }

    /**
     * Check if this is a group stage match
     */
    public boolean isGroupMatch() {
        return "GROUP".equals(stage);
    }

    /**
     * Check if this is a knockout stage match
     */
    public boolean isKnockoutMatch() {
        return !isGroupMatch();
    }

    /**
     * Get the winner of this match (for knockout stage)
     * Returns 0 if no winner (draw in group stage or match not completed)
     */
    public int getWinnerId() {
        if (!completed) return 0;
        
        // Check penalty scores for knockout matches
        if (team1Score == team2Score && team1PenaltyScore != null && team2PenaltyScore != null) {
            return team1PenaltyScore > team2PenaltyScore ? team1Id : team2Id;
        }
        
        if (team1Score > team2Score) return team1Id;
        if (team2Score > team1Score) return team2Id;
        
        return 0;  // Draw
    }

    /**
     * Get the winner name of this match
     */
    public String getWinnerName() {
        int winnerId = getWinnerId();
        if (winnerId == team1Id) return team1Name;
        if (winnerId == team2Id) return team2Name;
        return null;
    }

    /**
     * Get display string for the score
     */
    public String getScoreDisplay() {
        if (!completed) return "- : -";
        
        String baseScore = team1Score + " : " + team2Score;
        if (team1PenaltyScore != null && team2PenaltyScore != null) {
            baseScore += " (" + team1PenaltyScore + "-" + team2PenaltyScore + " pen)";
        }
        return baseScore;
    }

    /**
     * Get display string for the match
     */
    public String getMatchDisplay() {
        return team1Name + " vs " + team2Name;
    }

    @Override
    public String toString() {
        return "Match #" + matchNumber + ": " + team1Name + " vs " + team2Name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Match match = (Match) o;
        return id == match.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
