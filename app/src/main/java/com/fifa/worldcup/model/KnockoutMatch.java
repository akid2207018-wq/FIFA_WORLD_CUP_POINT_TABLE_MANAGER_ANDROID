package com.fifa.worldcup.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * KnockoutMatch entity representing a knockout stage match in the bracket
 */
@Entity(tableName = "knockout_matches",
        indices = {
            @Index(value = "round"),
            @Index(value = "bracket_position")
        })
public class KnockoutMatch {
    
    @PrimaryKey
    private int id;
    
    @ColumnInfo(name = "match_number")
    private int matchNumber;
    
    @ColumnInfo(name = "round")
    private String round;  // ROUND_16, QUARTER, SEMI, THIRD_PLACE, FINAL
    
    @ColumnInfo(name = "team1_id")
    private Integer team1Id;  // Nullable for TBD teams
    
    @ColumnInfo(name = "team2_id")
    private Integer team2Id;  // Nullable for TBD teams
    
    @ColumnInfo(name = "team1_name")
    private String team1Name;
    
    @ColumnInfo(name = "team2_name")
    private String team2Name;
    
    @ColumnInfo(name = "team1_score", defaultValue = "0")
    private int team1Score;
    
    @ColumnInfo(name = "team2_score", defaultValue = "0")
    private int team2Score;
    
    @ColumnInfo(name = "team1_penalty_score")
    private Integer team1PenaltyScore;
    
    @ColumnInfo(name = "team2_penalty_score")
    private Integer team2PenaltyScore;
    
    @ColumnInfo(name = "winner_id")
    private Integer winnerId;
    
    @ColumnInfo(name = "winner_name")
    private String winnerName;
    
    @ColumnInfo(name = "bracket_position")
    private String bracketPosition;  // For UI layout positioning
    
    @ColumnInfo(name = "completed", defaultValue = "0")
    private boolean completed;
    
    @ColumnInfo(name = "next_match_id")
    private Integer nextMatchId;  // ID of the match winner advances to

    // Constructors
    public KnockoutMatch() {
    }

    public KnockoutMatch(int id, int matchNumber, String round, String bracketPosition) {
        this.id = id;
        this.matchNumber = matchNumber;
        this.round = round;
        this.bracketPosition = bracketPosition;
        this.team1Name = "TBD";
        this.team2Name = "TBD";
        this.team1Score = 0;
        this.team2Score = 0;
        this.completed = false;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMatchNumber() {
        return matchNumber;
    }

    public void setMatchNumber(int matchNumber) {
        this.matchNumber = matchNumber;
    }

    public String getRound() {
        return round;
    }

    public void setRound(String round) {
        this.round = round;
    }

    public Integer getTeam1Id() {
        return team1Id;
    }

    public void setTeam1Id(Integer team1Id) {
        this.team1Id = team1Id;
    }

    public Integer getTeam2Id() {
        return team2Id;
    }

    public void setTeam2Id(Integer team2Id) {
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

    public Integer getWinnerId() {
        return winnerId;
    }

    public void setWinnerId(Integer winnerId) {
        this.winnerId = winnerId;
    }

    public String getWinnerName() {
        return winnerName;
    }

    public void setWinnerName(String winnerName) {
        this.winnerName = winnerName;
    }

    public String getBracketPosition() {
        return bracketPosition;
    }

    public void setBracketPosition(String bracketPosition) {
        this.bracketPosition = bracketPosition;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public Integer getNextMatchId() {
        return nextMatchId;
    }

    public void setNextMatchId(Integer nextMatchId) {
        this.nextMatchId = nextMatchId;
    }

    /**
     * Determine winner based on scores
     */
    public void determineWinner() {
        if (!completed) {
            winnerId = null;
            winnerName = null;
            return;
        }

        // Check penalty shootout
        if (team1Score == team2Score && team1PenaltyScore != null && team2PenaltyScore != null) {
            if (team1PenaltyScore > team2PenaltyScore) {
                winnerId = team1Id;
                winnerName = team1Name;
            } else {
                winnerId = team2Id;
                winnerName = team2Name;
            }
            return;
        }

        // Regular time result
        if (team1Score > team2Score) {
            winnerId = team1Id;
            winnerName = team1Name;
        } else if (team2Score > team1Score) {
            winnerId = team2Id;
            winnerName = team2Name;
        }
    }

    /**
     * Get loser ID (for third place match)
     */
    public Integer getLoserId() {
        if (!completed || winnerId == null) return null;
        return winnerId.equals(team1Id) ? team2Id : team1Id;
    }

    /**
     * Get loser name
     */
    public String getLoserName() {
        if (!completed || winnerId == null) return null;
        return winnerId.equals(team1Id) ? team2Name : team1Name;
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
     * Check if both teams are assigned
     */
    public boolean hasTeams() {
        return team1Id != null && team2Id != null;
    }

    /**
     * Check if this match is ready to play
     */
    public boolean isReady() {
        return hasTeams() && !completed;
    }

    /**
     * Get round display name
     */
    public String getRoundDisplayName() {
        switch (round) {
            case "ROUND_16": return "Round of 16";
            case "QUARTER": return "Quarter-Final";
            case "SEMI": return "Semi-Final";
            case "THIRD_PLACE": return "Third Place";
            case "FINAL": return "Final";
            default: return round;
        }
    }

    @Override
    public String toString() {
        return getRoundDisplayName() + ": " + team1Name + " vs " + team2Name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        KnockoutMatch that = (KnockoutMatch) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
