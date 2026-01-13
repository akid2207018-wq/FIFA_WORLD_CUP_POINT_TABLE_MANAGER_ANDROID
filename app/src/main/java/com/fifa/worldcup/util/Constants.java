package com.fifa.worldcup.util;

/**
 * Constants used throughout the application
 */
public class Constants {
    
    // Groups
    public static final String[] GROUPS = {"A", "B", "C", "D", "E", "F", "G", "H"};
    
    // Match stages
    public static final String STAGE_GROUP = "GROUP";
    public static final String STAGE_ROUND_OF_16 = "ROUND_OF_16";
    public static final String STAGE_QUARTER_FINAL = "QUARTER_FINAL";
    public static final String STAGE_SEMI_FINAL = "SEMI_FINAL";
    public static final String STAGE_THIRD_PLACE = "THIRD_PLACE";
    public static final String STAGE_FINAL = "FINAL";
    
    // Knockout rounds (internal)
    public static final String ROUND_16 = "ROUND_16";
    public static final String ROUND_QUARTER = "QUARTER";
    public static final String ROUND_SEMI = "SEMI";
    public static final String ROUND_THIRD = "THIRD_PLACE";
    public static final String ROUND_FINAL = "FINAL";
    
    // Points
    public static final int POINTS_WIN = 3;
    public static final int POINTS_DRAW = 1;
    public static final int POINTS_LOSS = 0;
    
    // Validation
    public static final int TEAM_CODE_LENGTH = 3;
    public static final int MAX_SCORE = 20;
    public static final int TEAMS_PER_GROUP = 4;
    public static final int TOTAL_TEAMS = 32;
    public static final int TOTAL_GROUPS = 8;
    
    // JSON filenames
    public static final String JSON_TEAMS_FILE = "fifa2022_teams.json";
    public static final String JSON_MATCHES_FILE = "fifa2022_matches.json";
    public static final String JSON_KNOCKOUT_FILE = "fifa2022_knockout.json";
    
    // Intent extras
    public static final String EXTRA_TEAM_ID = "team_id";
    public static final String EXTRA_MATCH_ID = "match_id";
    public static final String EXTRA_GROUP = "group";
    public static final String EXTRA_STAGE = "stage";
    
    // Request codes
    public static final int REQUEST_CODE_IMPORT_TEAMS = 1001;
    public static final int REQUEST_CODE_IMPORT_MATCHES = 1002;
    public static final int REQUEST_CODE_EXPORT = 1003;
    
    // Private constructor to prevent instantiation
    private Constants() {
    }
}
