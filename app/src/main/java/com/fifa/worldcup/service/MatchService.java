package com.fifa.worldcup.service;

import android.content.Context;

import com.fifa.worldcup.database.AppDatabase;
import com.fifa.worldcup.database.dao.MatchDao;
import com.fifa.worldcup.database.dao.TeamDao;
import com.fifa.worldcup.model.Match;
import com.fifa.worldcup.model.Team;
import com.fifa.worldcup.util.JsonUtil;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Service class for Match-related operations
 */
public class MatchService {
    
    private final MatchDao matchDao;
    private final TeamDao teamDao;
    private final Context context;
    
    public MatchService(Context context) {
        this.context = context;
        AppDatabase db = AppDatabase.getInstance(context);
        this.matchDao = db.matchDao();
        this.teamDao = db.teamDao();
    }
    
    /**
     * Add a new match
     */
    public long addMatch(Match match) {
        // Auto-generate ID if not set
        if (match.getId() == 0) {
            Integer maxId = matchDao.getMaxId();
            match.setId(maxId != null ? maxId + 1 : 1);
        }
        
        // Auto-generate match number if not set
        if (match.getMatchNumber() == 0) {
            Integer maxMatchNumber = matchDao.getMaxMatchNumber();
            match.setMatchNumber(maxMatchNumber != null ? maxMatchNumber + 1 : 1);
        }
        
        return matchDao.insert(match);
    }
    
    /**
     * Add match with specific ID (for import)
     */
    public long addMatchWithId(Match match) {
        return matchDao.insert(match);
    }
    
    /**
     * Update match
     */
    public void updateMatch(Match match) {
        matchDao.update(match);
    }
    
    /**
     * Update match result (scores only)
     */
    public void updateMatchResult(int matchId, int team1Score, int team2Score) {
        matchDao.updateScore(matchId, team1Score, team2Score, true);
    }
    
    /**
     * Update match result with penalties
     */
    public void updateMatchResultWithPenalties(int matchId, int team1Score, int team2Score,
                                               Integer team1PenaltyScore, Integer team2PenaltyScore) {
        matchDao.updateScoreWithPenalties(matchId, team1Score, team2Score,
                team1PenaltyScore, team2PenaltyScore, true);
    }
    
    /**
     * Clear match result (reset to 0-0)
     */
    public void clearMatchResult(int matchId) {
        matchDao.clearResult(matchId);
    }
    
    /**
     * Delete match by ID
     */
    public void deleteMatch(int matchId) {
        matchDao.deleteById(matchId);
    }
    
    /**
     * Get match by ID
     */
    public Match getMatchById(int id) {
        return matchDao.getById(id);
    }
    
    /**
     * Get all matches
     */
    public List<Match> getAllMatches() {
        return matchDao.getAll();
    }
    
    /**
     * Get all group matches
     */
    public List<Match> getAllGroupMatches() {
        return matchDao.getAllGroupMatches();
    }
    
    /**
     * Get all knockout matches
     */
    public List<Match> getAllKnockoutMatches() {
        return matchDao.getAllKnockoutMatches();
    }
    
    /**
     * Get matches by group
     */
    public List<Match> getMatchesByGroup(String group) {
        return matchDao.getByGroup(group);
    }
    
    /**
     * Get matches by stage
     */
    public List<Match> getMatchesByStage(String stage) {
        return matchDao.getByStage(stage);
    }
    
    /**
     * Get matches by team
     */
    public List<Match> getMatchesByTeam(int teamId) {
        return matchDao.getByTeam(teamId);
    }
    
    /**
     * Get completed matches
     */
    public List<Match> getCompletedMatches() {
        return matchDao.getCompletedMatches();
    }
    
    /**
     * Get pending matches
     */
    public List<Match> getPendingMatches() {
        return matchDao.getPendingMatches();
    }
    
    /**
     * Get completed group matches
     */
    public List<Match> getCompletedGroupMatches() {
        return matchDao.getCompletedGroupMatches();
    }
    
    /**
     * Get completed matches by team
     */
    public List<Match> getCompletedMatchesByTeam(int teamId) {
        return matchDao.getCompletedMatchesByTeam(teamId);
    }
    
    /**
     * Get completed matches by group
     */
    public List<Match> getCompletedMatchesByGroup(String group) {
        return matchDao.getCompletedMatchesByGroup(group);
    }
    
    /**
     * Get head-to-head match between two teams
     */
    public Match getHeadToHeadMatch(int team1Id, int team2Id) {
        return matchDao.getHeadToHeadMatch(team1Id, team2Id);
    }
    
    /**
     * Get match count
     */
    public int getMatchCount() {
        return matchDao.getCount();
    }
    
    /**
     * Get group match count
     */
    public int getGroupMatchCount() {
        return matchDao.getGroupMatchCount();
    }
    
    /**
     * Get completed match count
     */
    public int getCompletedMatchCount() {
        return matchDao.getCompletedCount();
    }
    
    /**
     * Get completed group match count
     */
    public int getCompletedGroupMatchCount() {
        return matchDao.getCompletedGroupMatchCount();
    }
    
    /**
     * Delete all matches
     */
    public void clearAllMatches() {
        matchDao.deleteAll();
    }
    
    /**
     * Delete all group matches
     */
    public void clearAllGroupMatches() {
        matchDao.deleteAllGroupMatches();
    }
    
    /**
     * Delete all knockout matches from matches table
     */
    public void clearAllKnockoutMatches() {
        matchDao.deleteAllKnockoutMatches();
    }
    
    /**
     * Import matches from JSON file in assets
     * This also extracts and imports teams from the match data
     * @return number of matches imported
     */
    public int importMatchesFromAssets(String filename) {
        List<Match> matches = JsonUtil.loadMatchesFromAssets(context, filename);
        return importMatchesWithTeamExtraction(matches);
    }
    
    /**
     * Import matches from JSON string
     * This also extracts and imports teams from the match data
     * @return number of matches imported
     */
    public int importMatchesFromJson(String jsonString) {
        List<Match> matches = JsonUtil.parseMatchesJson(jsonString);
        return importMatchesWithTeamExtraction(matches);
    }
    
    /**
     * Import matches and extract teams from match data
     */
    private int importMatchesWithTeamExtraction(List<Match> matches) {
        if (matches == null || matches.isEmpty()) {
            return 0;
        }
        
        // Extract unique teams from matches
        Set<Integer> teamIds = new HashSet<>();
        for (Match match : matches) {
            if (!teamIds.contains(match.getTeam1Id())) {
                teamIds.add(match.getTeam1Id());
                // Check if team exists, if not create it
                Team team = teamDao.getById(match.getTeam1Id());
                if (team == null) {
                    team = new Team();
                    team.setId(match.getTeam1Id());
                    team.setName(match.getTeam1Name());
                    team.setCode(generateTeamCode(match.getTeam1Name()));
                    team.setGroup(match.getGroup());
                    teamDao.insert(team);
                }
            }
            
            if (!teamIds.contains(match.getTeam2Id())) {
                teamIds.add(match.getTeam2Id());
                // Check if team exists, if not create it
                Team team = teamDao.getById(match.getTeam2Id());
                if (team == null) {
                    team = new Team();
                    team.setId(match.getTeam2Id());
                    team.setName(match.getTeam2Name());
                    team.setCode(generateTeamCode(match.getTeam2Name()));
                    team.setGroup(match.getGroup());
                    teamDao.insert(team);
                }
            }
        }
        
        // Import matches
        matchDao.insertAll(matches);
        return matches.size();
    }
    
    /**
     * Generate a 3-letter team code from team name
     */
    private String generateTeamCode(String teamName) {
        if (teamName == null || teamName.length() < 3) {
            return "XXX";
        }
        return teamName.substring(0, 3).toUpperCase();
    }
    
    /**
     * Export matches to JSON string
     */
    public String exportMatchesToJson() {
        List<Match> matches = matchDao.getAll();
        return JsonUtil.matchesToJson(matches);
    }
    
    /**
     * Generate group stage matches for all teams
     * Each team plays against every other team in their group once
     */
    public int generateGroupStageMatches() {
        int matchNumber = 1;
        int matchId = 1;
        
        // Clear existing group matches
        matchDao.deleteAllGroupMatches();
        
        // Get all groups
        List<String> groups = teamDao.getAllGroups();
        
        for (String group : groups) {
            List<Team> teams = teamDao.getByGroup(group);
            
            // Generate round-robin matches for this group
            for (int i = 0; i < teams.size(); i++) {
                for (int j = i + 1; j < teams.size(); j++) {
                    Team team1 = teams.get(i);
                    Team team2 = teams.get(j);
                    
                    Match match = new Match(
                            matchId++,
                            team1.getId(),
                            team2.getId(),
                            team1.getName(),
                            team2.getName(),
                            "GROUP",
                            group,
                            matchNumber++
                    );
                    
                    matchDao.insert(match);
                }
            }
        }
        
        return matchNumber - 1;
    }
    
    /**
     * Get next available match ID
     */
    public int getNextMatchId() {
        Integer maxId = matchDao.getMaxId();
        return maxId != null ? maxId + 1 : 1;
    }
    
    /**
     * Get next available match number
     */
    public int getNextMatchNumber() {
        Integer maxNumber = matchDao.getMaxMatchNumber();
        return maxNumber != null ? maxNumber + 1 : 1;
    }
}
