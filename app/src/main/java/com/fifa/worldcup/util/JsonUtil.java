package com.fifa.worldcup.util;

import android.content.Context;

import com.fifa.worldcup.model.Match;
import com.fifa.worldcup.model.Team;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for JSON parsing and serialization
 */
public class JsonUtil {
    
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();
    
    /**
     * Load teams from JSON file in assets folder
     */
    public static List<Team> loadTeamsFromAssets(Context context, String filename) {
        try {
            String jsonString = loadJsonFromAssets(context, filename);
            return parseTeamsJson(jsonString);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    /**
     * Parse teams from JSON string
     * Supports both direct array and object with "data" field
     */
    public static List<Team> parseTeamsJson(String jsonString) {
        if (jsonString == null || jsonString.isEmpty()) {
            return new ArrayList<>();
        }
        
        try {
            List<Team> teams = new ArrayList<>();
            JsonElement element = JsonParser.parseString(jsonString);
            
            JsonArray teamsArray;
            if (element.isJsonObject()) {
                JsonObject obj = element.getAsJsonObject();
                if (obj.has("data")) {
                    teamsArray = obj.getAsJsonArray("data");
                } else if (obj.has("teams")) {
                    teamsArray = obj.getAsJsonArray("teams");
                } else {
                    return teams;
                }
            } else if (element.isJsonArray()) {
                teamsArray = element.getAsJsonArray();
            } else {
                return teams;
            }
            
            for (JsonElement teamElement : teamsArray) {
                JsonObject teamObj = teamElement.getAsJsonObject();
                Team team = new Team();
                
                team.setId(getInt(teamObj, "id", 0));
                team.setName(getString(teamObj, "name", ""));
                team.setCode(getString(teamObj, "code", "XXX").toUpperCase());
                team.setGroup(getString(teamObj, "group", "A"));
                team.setFlag(getString(teamObj, "flag", ""));
                
                // Parse statistics if present
                team.setPlayed(getInt(teamObj, "played", 0));
                team.setWon(getInt(teamObj, "won", 0));
                team.setDrawn(getInt(teamObj, "drawn", 0));
                team.setLost(getInt(teamObj, "lost", 0));
                team.setGoalsFor(getInt(teamObj, "goalsFor", 0));
                team.setGoalsAgainst(getInt(teamObj, "goalsAgainst", 0));
                team.setGoalDifference(getInt(teamObj, "goalDifference", 0));
                team.setPoints(getInt(teamObj, "points", 0));
                team.setQualified(getBoolean(teamObj, "qualified", false));
                
                teams.add(team);
            }
            
            return teams;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    /**
     * Load matches from JSON file in assets folder
     */
    public static List<Match> loadMatchesFromAssets(Context context, String filename) {
        try {
            String jsonString = loadJsonFromAssets(context, filename);
            return parseMatchesJson(jsonString);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    /**
     * Parse matches from JSON string
     */
    public static List<Match> parseMatchesJson(String jsonString) {
        if (jsonString == null || jsonString.isEmpty()) {
            return new ArrayList<>();
        }
        
        try {
            List<Match> matches = new ArrayList<>();
            JsonElement element = JsonParser.parseString(jsonString);
            
            JsonArray matchesArray;
            if (element.isJsonObject()) {
                JsonObject obj = element.getAsJsonObject();
                if (obj.has("data")) {
                    matchesArray = obj.getAsJsonArray("data");
                } else if (obj.has("matches")) {
                    matchesArray = obj.getAsJsonArray("matches");
                } else {
                    return matches;
                }
            } else if (element.isJsonArray()) {
                matchesArray = element.getAsJsonArray();
            } else {
                return matches;
            }
            
            for (JsonElement matchElement : matchesArray) {
                JsonObject matchObj = matchElement.getAsJsonObject();
                Match match = new Match();
                
                match.setId(getInt(matchObj, "id", 0));
                match.setTeam1Id(getInt(matchObj, "team1Id", 0));
                match.setTeam2Id(getInt(matchObj, "team2Id", 0));
                match.setTeam1Name(getString(matchObj, "team1Name", "TBD"));
                match.setTeam2Name(getString(matchObj, "team2Name", "TBD"));
                match.setTeam1Score(getInt(matchObj, "team1Score", 0));
                match.setTeam2Score(getInt(matchObj, "team2Score", 0));
                match.setStage(getString(matchObj, "stage", "GROUP"));
                match.setGroup(getString(matchObj, "group", null));
                match.setMatchNumber(getInt(matchObj, "matchNumber", 0));
                match.setCompleted(getBoolean(matchObj, "completed", false));
                
                // Parse penalty scores if present
                if (matchObj.has("team1PenaltyScore") && !matchObj.get("team1PenaltyScore").isJsonNull()) {
                    match.setTeam1PenaltyScore(matchObj.get("team1PenaltyScore").getAsInt());
                }
                if (matchObj.has("team2PenaltyScore") && !matchObj.get("team2PenaltyScore").isJsonNull()) {
                    match.setTeam2PenaltyScore(matchObj.get("team2PenaltyScore").getAsInt());
                }
                
                // Parse match date if present
                if (matchObj.has("matchDate") && !matchObj.get("matchDate").isJsonNull()) {
                    match.setMatchDate(matchObj.get("matchDate").getAsLong());
                }
                
                matches.add(match);
            }
            
            return matches;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    /**
     * Convert teams list to JSON string
     */
    public static String teamsToJson(List<Team> teams) {
        try {
            JsonArray array = new JsonArray();
            for (Team team : teams) {
                JsonObject obj = new JsonObject();
                obj.addProperty("id", team.getId());
                obj.addProperty("name", team.getName());
                obj.addProperty("code", team.getCode());
                obj.addProperty("group", team.getGroup());
                obj.addProperty("flag", team.getFlag());
                obj.addProperty("played", team.getPlayed());
                obj.addProperty("won", team.getWon());
                obj.addProperty("drawn", team.getDrawn());
                obj.addProperty("lost", team.getLost());
                obj.addProperty("goalsFor", team.getGoalsFor());
                obj.addProperty("goalsAgainst", team.getGoalsAgainst());
                obj.addProperty("goalDifference", team.getGoalDifference());
                obj.addProperty("points", team.getPoints());
                obj.addProperty("qualified", team.isQualified());
                array.add(obj);
            }
            return gson.toJson(array);
        } catch (Exception e) {
            e.printStackTrace();
            return "[]";
        }
    }
    
    /**
     * Convert matches list to JSON string
     */
    public static String matchesToJson(List<Match> matches) {
        try {
            JsonArray array = new JsonArray();
            for (Match match : matches) {
                JsonObject obj = new JsonObject();
                obj.addProperty("id", match.getId());
                obj.addProperty("team1Id", match.getTeam1Id());
                obj.addProperty("team2Id", match.getTeam2Id());
                obj.addProperty("team1Name", match.getTeam1Name());
                obj.addProperty("team2Name", match.getTeam2Name());
                obj.addProperty("team1Score", match.getTeam1Score());
                obj.addProperty("team2Score", match.getTeam2Score());
                obj.addProperty("stage", match.getStage());
                obj.addProperty("group", match.getGroup());
                obj.addProperty("matchNumber", match.getMatchNumber());
                obj.addProperty("completed", match.isCompleted());
                
                if (match.getTeam1PenaltyScore() != null) {
                    obj.addProperty("team1PenaltyScore", match.getTeam1PenaltyScore());
                }
                if (match.getTeam2PenaltyScore() != null) {
                    obj.addProperty("team2PenaltyScore", match.getTeam2PenaltyScore());
                }
                if (match.getMatchDate() != null) {
                    obj.addProperty("matchDate", match.getMatchDate());
                }
                
                array.add(obj);
            }
            return gson.toJson(array);
        } catch (Exception e) {
            e.printStackTrace();
            return "[]";
        }
    }
    
    /**
     * Load JSON string from assets folder
     */
    public static String loadJsonFromAssets(Context context, String filename) {
        StringBuilder stringBuilder = new StringBuilder();
        try {
            InputStream inputStream = context.getAssets().open(filename);
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            String line;
            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line);
            }
            reader.close();
            inputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return stringBuilder.toString();
    }
    
    /**
     * Helper method to get string from JSON object
     */
    private static String getString(JsonObject obj, String key, String defaultValue) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsString();
        }
        return defaultValue;
    }
    
    /**
     * Helper method to get int from JSON object
     */
    private static int getInt(JsonObject obj, String key, int defaultValue) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsInt();
        }
        return defaultValue;
    }
    
    /**
     * Helper method to get boolean from JSON object
     */
    private static boolean getBoolean(JsonObject obj, String key, boolean defaultValue) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsBoolean();
        }
        return defaultValue;
    }
}
