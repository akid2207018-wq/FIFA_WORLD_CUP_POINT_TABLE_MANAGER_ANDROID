package com.fifa.worldcup.service;

import android.content.Context;

import com.fifa.worldcup.database.AppDatabase;
import com.fifa.worldcup.database.dao.MatchDao;
import com.fifa.worldcup.database.dao.TeamDao;
import com.fifa.worldcup.model.Match;
import com.fifa.worldcup.model.Team;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Service class for Standings calculations and FIFA sorting
 */
public class StandingsService {
    
    private final TeamDao teamDao;
    private final MatchDao matchDao;
    private final Context context;
    
    public StandingsService(Context context) {
        this.context = context;
        AppDatabase db = AppDatabase.getInstance(context);
        this.teamDao = db.teamDao();
        this.matchDao = db.matchDao();
    }
    
    /**
     * Get group standings sorted by FIFA rules
     */
    public List<Team> getGroupStandings(String group) {
        List<Team> teams = teamDao.getByGroup(group);
        return sortTeamsByFIFARules(teams, group);
    }
    
    /**
     * Update standings after a match result
     */
    public void updateStandings(int matchId) {
        Match match = matchDao.getById(matchId);
        if (match == null || !match.isCompleted() || !match.isGroupMatch()) {
            return;
        }
        
        // Recalculate stats for both teams
        recalculateTeamStats(match.getTeam1Id());
        recalculateTeamStats(match.getTeam2Id());
        
        // Update qualified status for the group
        if (match.getGroup() != null) {
            markQualifiedTeamsForGroup(match.getGroup());
        }
    }
    
    /**
     * Recalculate statistics for a single team
     */
    public void recalculateTeamStats(int teamId) {
        Team team = teamDao.getById(teamId);
        if (team == null) {
            return;
        }
        
        // Reset statistics
        team.resetStatistics();
        
        // Get all completed group matches for this team
        List<Match> matches = matchDao.getCompletedMatchesByTeam(teamId);
        
        for (Match match : matches) {
            // Only process group stage matches
            if (!match.isGroupMatch()) {
                continue;
            }
            
            int teamScore, opponentScore;
            
            if (match.getTeam1Id() == teamId) {
                teamScore = match.getTeam1Score();
                opponentScore = match.getTeam2Score();
            } else {
                teamScore = match.getTeam2Score();
                opponentScore = match.getTeam1Score();
            }
            
            // Update stats
            team.setPlayed(team.getPlayed() + 1);
            team.setGoalsFor(team.getGoalsFor() + teamScore);
            team.setGoalsAgainst(team.getGoalsAgainst() + opponentScore);
            
            if (teamScore > opponentScore) {
                // Win
                team.setWon(team.getWon() + 1);
                team.setPoints(team.getPoints() + 3);
            } else if (teamScore == opponentScore) {
                // Draw
                team.setDrawn(team.getDrawn() + 1);
                team.setPoints(team.getPoints() + 1);
            } else {
                // Loss
                team.setLost(team.getLost() + 1);
            }
        }
        
        // Calculate goal difference
        team.calculateGoalDifference();
        
        // Update in database
        teamDao.updateStatistics(
                team.getId(),
                team.getPlayed(),
                team.getWon(),
                team.getDrawn(),
                team.getLost(),
                team.getGoalsFor(),
                team.getGoalsAgainst(),
                team.getGoalDifference(),
                team.getPoints()
        );
    }
    
    /**
     * Recalculate standings for an entire group
     */
    public void recalculateGroupStandings(String group) {
        List<Team> teams = teamDao.getByGroup(group);
        for (Team team : teams) {
            recalculateTeamStats(team.getId());
        }
        markQualifiedTeamsForGroup(group);
    }
    
    /**
     * Recalculate all standings for all groups
     */
    public void recalculateAllStandings() {
        // Reset all team statistics first
        teamDao.resetAllStatistics();
        
        // Get all completed group matches
        List<Match> completedMatches = matchDao.getCompletedGroupMatches();
        
        // Process each match
        for (Match match : completedMatches) {
            processMatchForStandings(match);
        }
        
        // Mark qualified teams for all groups
        markQualifiedTeams();
    }
    
    /**
     * Process a single match and update team statistics
     */
    private void processMatchForStandings(Match match) {
        Team team1 = teamDao.getById(match.getTeam1Id());
        Team team2 = teamDao.getById(match.getTeam2Id());
        
        if (team1 == null || team2 == null) {
            return;
        }
        
        // Update Team 1 stats
        team1.setPlayed(team1.getPlayed() + 1);
        team1.setGoalsFor(team1.getGoalsFor() + match.getTeam1Score());
        team1.setGoalsAgainst(team1.getGoalsAgainst() + match.getTeam2Score());
        
        // Update Team 2 stats
        team2.setPlayed(team2.getPlayed() + 1);
        team2.setGoalsFor(team2.getGoalsFor() + match.getTeam2Score());
        team2.setGoalsAgainst(team2.getGoalsAgainst() + match.getTeam1Score());
        
        if (match.getTeam1Score() > match.getTeam2Score()) {
            // Team 1 wins
            team1.setWon(team1.getWon() + 1);
            team1.setPoints(team1.getPoints() + 3);
            team2.setLost(team2.getLost() + 1);
        } else if (match.getTeam1Score() < match.getTeam2Score()) {
            // Team 2 wins
            team2.setWon(team2.getWon() + 1);
            team2.setPoints(team2.getPoints() + 3);
            team1.setLost(team1.getLost() + 1);
        } else {
            // Draw
            team1.setDrawn(team1.getDrawn() + 1);
            team1.setPoints(team1.getPoints() + 1);
            team2.setDrawn(team2.getDrawn() + 1);
            team2.setPoints(team2.getPoints() + 1);
        }
        
        // Calculate goal differences
        team1.calculateGoalDifference();
        team2.calculateGoalDifference();
        
        // Update in database
        teamDao.updateStatistics(team1.getId(), team1.getPlayed(), team1.getWon(),
                team1.getDrawn(), team1.getLost(), team1.getGoalsFor(),
                team1.getGoalsAgainst(), team1.getGoalDifference(), team1.getPoints());
        
        teamDao.updateStatistics(team2.getId(), team2.getPlayed(), team2.getWon(),
                team2.getDrawn(), team2.getLost(), team2.getGoalsFor(),
                team2.getGoalsAgainst(), team2.getGoalDifference(), team2.getPoints());
    }
    
    /**
     * Sort teams by FIFA World Cup tiebreaker rules
     * 1. Points
     * 2. Goal Difference
     * 3. Goals For
     * 4. Head-to-head points
     * 5. Head-to-head goal difference
     * 6. Head-to-head goals scored
     */
    public List<Team> sortTeamsByFIFARules(List<Team> teams, String group) {
        if (teams == null || teams.isEmpty()) {
            return teams;
        }
        
        List<Team> sortedTeams = new ArrayList<>(teams);
        
        Collections.sort(sortedTeams, new Comparator<Team>() {
            @Override
            public int compare(Team t1, Team t2) {
                // 1. Points (descending)
                int pointsCompare = Integer.compare(t2.getPoints(), t1.getPoints());
                if (pointsCompare != 0) return pointsCompare;
                
                // 2. Goal Difference (descending)
                int gdCompare = Integer.compare(t2.getGoalDifference(), t1.getGoalDifference());
                if (gdCompare != 0) return gdCompare;
                
                // 3. Goals For (descending)
                int gfCompare = Integer.compare(t2.getGoalsFor(), t1.getGoalsFor());
                if (gfCompare != 0) return gfCompare;
                
                // 4. Head-to-head
                int h2hResult = getHeadToHeadResult(t1, t2);
                if (h2hResult != 0) return h2hResult;
                
                // 5. Alphabetical (as final tiebreaker)
                return t1.getName().compareTo(t2.getName());
            }
        });
        
        return sortedTeams;
    }
    
    /**
     * Get head-to-head result between two teams
     * @return negative if t1 won, positive if t2 won, 0 if draw or no match
     */
    private int getHeadToHeadResult(Team t1, Team t2) {
        Match h2hMatch = matchDao.getHeadToHeadMatch(t1.getId(), t2.getId());
        if (h2hMatch == null || !h2hMatch.isCompleted()) {
            return 0;
        }
        
        int t1Score, t2Score;
        if (h2hMatch.getTeam1Id() == t1.getId()) {
            t1Score = h2hMatch.getTeam1Score();
            t2Score = h2hMatch.getTeam2Score();
        } else {
            t1Score = h2hMatch.getTeam2Score();
            t2Score = h2hMatch.getTeam1Score();
        }
        
        // Return comparison (descending order for t1 winning)
        return Integer.compare(t2Score, t1Score);
    }
    
    /**
     * Mark top 2 teams in each group as qualified
     */
    public void markQualifiedTeams() {
        // Reset all qualified status
        List<Team> allTeams = teamDao.getAll();
        for (Team team : allTeams) {
            teamDao.updateQualifiedStatus(team.getId(), false);
        }
        
        // Get all groups
        List<String> groups = teamDao.getAllGroups();
        
        // Mark top 2 in each group
        for (String group : groups) {
            markQualifiedTeamsForGroup(group);
        }
    }
    
    /**
     * Mark top 2 teams in a specific group as qualified
     */
    public void markQualifiedTeamsForGroup(String group) {
        List<Team> standings = getGroupStandings(group);
        
        // Reset qualified status for all teams in group
        for (Team team : standings) {
            teamDao.updateQualifiedStatus(team.getId(), false);
        }
        
        // Mark top 2 as qualified
        for (int i = 0; i < Math.min(2, standings.size()); i++) {
            Team team = standings.get(i);
            // Only mark as qualified if they've played all matches
            if (team.getPlayed() >= 3) {
                teamDao.updateQualifiedStatus(team.getId(), true);
            }
        }
    }
    
    /**
     * Get all qualified teams
     */
    public List<Team> getQualifiedTeams() {
        return teamDao.getQualifiedTeams();
    }
    
    /**
     * Get group winner
     */
    public Team getGroupWinner(String group) {
        List<Team> standings = getGroupStandings(group);
        return standings.isEmpty() ? null : standings.get(0);
    }
    
    /**
     * Get group runner-up
     */
    public Team getGroupRunnerUp(String group) {
        List<Team> standings = getGroupStandings(group);
        return standings.size() < 2 ? null : standings.get(1);
    }
    
    /**
     * Check if all group stage matches are complete
     */
    public boolean areAllGroupMatchesComplete() {
        int totalGroupMatches = matchDao.getGroupMatchCount();
        int completedGroupMatches = matchDao.getCompletedGroupMatchCount();
        return totalGroupMatches > 0 && totalGroupMatches == completedGroupMatches;
    }
}
