package com.fifa.worldcup.service;

import android.content.Context;

import com.fifa.worldcup.database.AppDatabase;
import com.fifa.worldcup.database.dao.TeamDao;
import com.fifa.worldcup.model.Team;
import com.fifa.worldcup.util.JsonUtil;

import java.util.List;

/**
 * Service class for Team-related operations
 */
public class TeamService {
    
    private final TeamDao teamDao;
    private final Context context;
    
    public TeamService(Context context) {
        this.context = context;
        this.teamDao = AppDatabase.getInstance(context).teamDao();
    }
    
    /**
     * Add a new team
     * @return team ID if successful, -1 if failed
     */
    public long addTeam(Team team) {
        // Validate team
        if (team.getName() == null || team.getName().trim().isEmpty()) {
            return -1;
        }
        if (team.getCode() == null || team.getCode().length() != 3) {
            return -1;
        }
        
        // Check for duplicates
        if (teamDao.existsByName(team.getName())) {
            return -1;
        }
        if (teamDao.existsByCode(team.getCode().toUpperCase())) {
            return -1;
        }
        
        // Auto-generate ID if not set
        if (team.getId() == 0) {
            Integer maxId = teamDao.getMaxId();
            team.setId(maxId != null ? maxId + 1 : 1);
        }
        
        // Normalize code to uppercase
        team.setCode(team.getCode().toUpperCase());
        
        return teamDao.insert(team);
    }
    
    /**
     * Add team with specific ID (for import)
     */
    public long addTeamWithId(Team team) {
        return teamDao.insert(team);
    }
    
    /**
     * Update existing team
     */
    public void updateTeam(Team team) {
        if (team.getCode() != null) {
            team.setCode(team.getCode().toUpperCase());
        }
        teamDao.update(team);
    }
    
    /**
     * Delete team by ID
     */
    public void deleteTeam(int teamId) {
        teamDao.deleteById(teamId);
    }
    
    /**
     * Delete team
     */
    public void deleteTeam(Team team) {
        teamDao.delete(team);
    }
    
    /**
     * Get team by ID
     */
    public Team getTeamById(int id) {
        return teamDao.getById(id);
    }
    
    /**
     * Get team by name
     */
    public Team getTeamByName(String name) {
        return teamDao.getByName(name);
    }
    
    /**
     * Get team by code
     */
    public Team getTeamByCode(String code) {
        return teamDao.getByCode(code.toUpperCase());
    }
    
    /**
     * Get all teams
     */
    public List<Team> getAllTeams() {
        return teamDao.getAll();
    }
    
    /**
     * Get teams by group
     */
    public List<Team> getTeamsByGroup(String group) {
        return teamDao.getByGroup(group);
    }
    
    /**
     * Get qualified teams
     */
    public List<Team> getQualifiedTeams() {
        return teamDao.getQualifiedTeams();
    }
    
    /**
     * Get team count
     */
    public int getTeamCount() {
        return teamDao.getCount();
    }
    
    /**
     * Get team count by group
     */
    public int getTeamCountByGroup(String group) {
        return teamDao.getCountByGroup(group);
    }
    
    /**
     * Get all groups
     */
    public List<String> getAllGroups() {
        return teamDao.getAllGroups();
    }
    
    /**
     * Update team statistics
     */
    public void updateTeamStatistics(Team team) {
        team.calculateGoalDifference();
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
     * Update qualified status
     */
    public void updateQualifiedStatus(int teamId, boolean qualified) {
        teamDao.updateQualifiedStatus(teamId, qualified);
    }
    
    /**
     * Reset all team statistics
     */
    public void resetAllStatistics() {
        teamDao.resetAllStatistics();
    }
    
    /**
     * Reset team statistics
     */
    public void resetTeamStatistics(int teamId) {
        teamDao.resetStatistics(teamId);
    }
    
    /**
     * Delete all teams
     */
    public void clearAllTeams() {
        teamDao.deleteAll();
    }
    
    /**
     * Import teams from JSON file in assets
     */
    public int importTeamsFromAssets(String filename) {
        List<Team> teams = JsonUtil.loadTeamsFromAssets(context, filename);
        if (teams != null && !teams.isEmpty()) {
            teamDao.insertAll(teams);
            return teams.size();
        }
        return 0;
    }
    
    /**
     * Import teams from JSON string
     */
    public int importTeamsFromJson(String jsonString) {
        List<Team> teams = JsonUtil.parseTeamsJson(jsonString);
        if (teams != null && !teams.isEmpty()) {
            teamDao.insertAll(teams);
            return teams.size();
        }
        return 0;
    }
    
    /**
     * Export teams to JSON string
     */
    public String exportTeamsToJson() {
        List<Team> teams = teamDao.getAll();
        return JsonUtil.teamsToJson(teams);
    }
    
    /**
     * Check if team name exists
     */
    public boolean teamNameExists(String name) {
        return teamDao.existsByName(name);
    }
    
    /**
     * Check if team code exists
     */
    public boolean teamCodeExists(String code) {
        return teamDao.existsByCode(code.toUpperCase());
    }
    
    /**
     * Get next available ID
     */
    public int getNextId() {
        Integer maxId = teamDao.getMaxId();
        return maxId != null ? maxId + 1 : 1;
    }
}
