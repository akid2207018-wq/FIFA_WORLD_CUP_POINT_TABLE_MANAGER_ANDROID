package com.fifa.worldcup.service;

import android.content.Context;

import com.fifa.worldcup.database.AppDatabase;
import com.fifa.worldcup.database.dao.KnockoutMatchDao;
import com.fifa.worldcup.database.dao.MatchDao;
import com.fifa.worldcup.database.dao.TeamDao;
import com.fifa.worldcup.model.KnockoutMatch;
import com.fifa.worldcup.model.Match;
import com.fifa.worldcup.model.Team;
import com.fifa.worldcup.util.JsonUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class for Knockout stage operations
 */
public class KnockoutService {
    
    private final KnockoutMatchDao knockoutMatchDao;
    private final MatchDao matchDao;
    private final TeamDao teamDao;
    private final StandingsService standingsService;
    private final Context context;
    
    // Match ID ranges for different rounds
    private static final int ROUND_16_START_ID = 49;
    private static final int QUARTER_START_ID = 57;
    private static final int SEMI_START_ID = 61;
    private static final int THIRD_PLACE_ID = 63;
    private static final int FINAL_ID = 64;
    
    public KnockoutService(Context context) {
        this.context = context;
        AppDatabase db = AppDatabase.getInstance(context);
        this.knockoutMatchDao = db.knockoutMatchDao();
        this.matchDao = db.matchDao();
        this.teamDao = db.teamDao();
        this.standingsService = new StandingsService(context);
    }
    
    /**
     * Generate Round of 16 bracket from group stage results
     * FIFA bracket structure:
     * Match 49: 1A vs 2B
     * Match 50: 1C vs 2D
     * Match 51: 1E vs 2F
     * Match 52: 1G vs 2H
     * Match 53: 1B vs 2A
     * Match 54: 1D vs 2C
     * Match 55: 1F vs 2E
     * Match 56: 1H vs 2G
     */
    public boolean generateRoundOf16Bracket() {
        // Check if all group matches are complete
        if (!standingsService.areAllGroupMatchesComplete()) {
            return false;
        }
        
        // Clear existing knockout matches
        knockoutMatchDao.deleteAll();
        
        // Get group winners and runner-ups
        Team winner1A = standingsService.getGroupWinner("A");
        Team winner1B = standingsService.getGroupWinner("B");
        Team winner1C = standingsService.getGroupWinner("C");
        Team winner1D = standingsService.getGroupWinner("D");
        Team winner1E = standingsService.getGroupWinner("E");
        Team winner1F = standingsService.getGroupWinner("F");
        Team winner1G = standingsService.getGroupWinner("G");
        Team winner1H = standingsService.getGroupWinner("H");
        
        Team runner2A = standingsService.getGroupRunnerUp("A");
        Team runner2B = standingsService.getGroupRunnerUp("B");
        Team runner2C = standingsService.getGroupRunnerUp("C");
        Team runner2D = standingsService.getGroupRunnerUp("D");
        Team runner2E = standingsService.getGroupRunnerUp("E");
        Team runner2F = standingsService.getGroupRunnerUp("F");
        Team runner2G = standingsService.getGroupRunnerUp("G");
        Team runner2H = standingsService.getGroupRunnerUp("H");
        
        // Create Round of 16 matches
        List<KnockoutMatch> r16Matches = new ArrayList<>();
        
        r16Matches.add(createKnockoutMatch(49, 49, "ROUND_16", winner1A, runner2B, QUARTER_START_ID, "R16_1"));
        r16Matches.add(createKnockoutMatch(50, 50, "ROUND_16", winner1C, runner2D, QUARTER_START_ID, "R16_2"));
        r16Matches.add(createKnockoutMatch(51, 51, "ROUND_16", winner1E, runner2F, QUARTER_START_ID + 1, "R16_3"));
        r16Matches.add(createKnockoutMatch(52, 52, "ROUND_16", winner1G, runner2H, QUARTER_START_ID + 1, "R16_4"));
        r16Matches.add(createKnockoutMatch(53, 53, "ROUND_16", winner1B, runner2A, QUARTER_START_ID + 2, "R16_5"));
        r16Matches.add(createKnockoutMatch(54, 54, "ROUND_16", winner1D, runner2C, QUARTER_START_ID + 2, "R16_6"));
        r16Matches.add(createKnockoutMatch(55, 55, "ROUND_16", winner1F, runner2E, QUARTER_START_ID + 3, "R16_7"));
        r16Matches.add(createKnockoutMatch(56, 56, "ROUND_16", winner1H, runner2G, QUARTER_START_ID + 3, "R16_8"));
        
        knockoutMatchDao.insertAll(r16Matches);
        
        // Create Quarter-Final placeholders
        List<KnockoutMatch> quarterMatches = new ArrayList<>();
        quarterMatches.add(createPlaceholderMatch(57, 57, "QUARTER", SEMI_START_ID, "QF_1"));
        quarterMatches.add(createPlaceholderMatch(58, 58, "QUARTER", SEMI_START_ID, "QF_2"));
        quarterMatches.add(createPlaceholderMatch(59, 59, "QUARTER", SEMI_START_ID + 1, "QF_3"));
        quarterMatches.add(createPlaceholderMatch(60, 60, "QUARTER", SEMI_START_ID + 1, "QF_4"));
        knockoutMatchDao.insertAll(quarterMatches);
        
        // Create Semi-Final placeholders
        List<KnockoutMatch> semiMatches = new ArrayList<>();
        semiMatches.add(createPlaceholderMatch(61, 61, "SEMI", FINAL_ID, "SF_1"));
        semiMatches.add(createPlaceholderMatch(62, 62, "SEMI", FINAL_ID, "SF_2"));
        knockoutMatchDao.insertAll(semiMatches);
        
        // Create Third Place match placeholder
        KnockoutMatch thirdPlace = createPlaceholderMatch(63, 63, "THIRD_PLACE", null, "3RD");
        knockoutMatchDao.insert(thirdPlace);
        
        // Create Final placeholder
        KnockoutMatch finalMatch = createPlaceholderMatch(64, 64, "FINAL", null, "FINAL");
        knockoutMatchDao.insert(finalMatch);
        
        return true;
    }
    
    /**
     * Create a knockout match with teams
     */
    private KnockoutMatch createKnockoutMatch(int id, int matchNumber, String round, 
                                               Team team1, Team team2, Integer nextMatchId, String bracketPosition) {
        KnockoutMatch match = new KnockoutMatch();
        match.setId(id);
        match.setMatchNumber(matchNumber);
        match.setRound(round);
        match.setBracketPosition(bracketPosition);
        match.setNextMatchId(nextMatchId);
        
        if (team1 != null) {
            match.setTeam1Id(team1.getId());
            match.setTeam1Name(team1.getName());
        } else {
            match.setTeam1Name("TBD");
        }
        
        if (team2 != null) {
            match.setTeam2Id(team2.getId());
            match.setTeam2Name(team2.getName());
        } else {
            match.setTeam2Name("TBD");
        }
        
        return match;
    }
    
    /**
     * Create a placeholder knockout match
     */
    private KnockoutMatch createPlaceholderMatch(int id, int matchNumber, String round, 
                                                  Integer nextMatchId, String bracketPosition) {
        KnockoutMatch match = new KnockoutMatch();
        match.setId(id);
        match.setMatchNumber(matchNumber);
        match.setRound(round);
        match.setBracketPosition(bracketPosition);
        match.setNextMatchId(nextMatchId);
        match.setTeam1Name("TBD");
        match.setTeam2Name("TBD");
        return match;
    }
    
    /**
     * Add a knockout match
     */
    public long addKnockoutMatch(KnockoutMatch match) {
        return knockoutMatchDao.insert(match);
    }
    
    /**
     * Update knockout match result
     */
    public void updateKnockoutMatchResult(int matchId, int team1Score, int team2Score,
                                          Integer team1PenaltyScore, Integer team2PenaltyScore) {
        KnockoutMatch match = knockoutMatchDao.getById(matchId);
        if (match == null) {
            return;
        }
        
        match.setTeam1Score(team1Score);
        match.setTeam2Score(team2Score);
        match.setTeam1PenaltyScore(team1PenaltyScore);
        match.setTeam2PenaltyScore(team2PenaltyScore);
        match.setCompleted(true);
        match.determineWinner();
        
        knockoutMatchDao.updateResult(matchId, team1Score, team2Score,
                team1PenaltyScore, team2PenaltyScore,
                match.getWinnerId(), match.getWinnerName(), true);
        
        // Advance winner to next round
        advanceWinner(matchId);
    }
    
    /**
     * Advance winner to next match
     */
    public void advanceWinner(int matchId) {
        KnockoutMatch match = knockoutMatchDao.getById(matchId);
        if (match == null || !match.isCompleted() || match.getWinnerId() == null) {
            return;
        }
        
        Integer nextMatchId = match.getNextMatchId();
        if (nextMatchId == null) {
            return;
        }
        
        KnockoutMatch nextMatch = knockoutMatchDao.getById(nextMatchId);
        if (nextMatch == null) {
            return;
        }
        
        // Determine which slot (team1 or team2) to fill
        List<KnockoutMatch> feedingMatches = knockoutMatchDao.getMatchesFeedingInto(nextMatchId);
        int position = 0;
        for (int i = 0; i < feedingMatches.size(); i++) {
            if (feedingMatches.get(i).getId() == matchId) {
                position = i;
                break;
            }
        }
        
        if (position == 0 || nextMatch.getTeam1Id() == null) {
            knockoutMatchDao.updateTeam1(nextMatchId, match.getWinnerId(), match.getWinnerName());
        } else {
            knockoutMatchDao.updateTeam2(nextMatchId, match.getWinnerId(), match.getWinnerName());
        }
        
        // Handle semi-final losers going to third place match
        if ("SEMI".equals(match.getRound())) {
            KnockoutMatch thirdPlace = knockoutMatchDao.getThirdPlaceMatch();
            if (thirdPlace != null) {
                Integer loserId = match.getLoserId();
                String loserName = match.getLoserName();
                
                if (thirdPlace.getTeam1Id() == null) {
                    knockoutMatchDao.updateTeam1(thirdPlace.getId(), loserId, loserName);
                } else {
                    knockoutMatchDao.updateTeam2(thirdPlace.getId(), loserId, loserName);
                }
            }
        }
    }
    
    /**
     * Clear knockout match result
     */
    public void clearKnockoutMatchResult(int matchId) {
        knockoutMatchDao.clearResult(matchId);
    }
    
    /**
     * Get knockout match by ID
     */
    public KnockoutMatch getKnockoutMatchById(int id) {
        return knockoutMatchDao.getById(id);
    }
    
    /**
     * Get all knockout matches
     */
    public List<KnockoutMatch> getAllKnockoutMatches() {
        return knockoutMatchDao.getAll();
    }
    
    /**
     * Get knockout matches by round
     */
    public List<KnockoutMatch> getKnockoutMatchesByRound(String round) {
        return knockoutMatchDao.getByRound(round);
    }
    
    /**
     * Get Round of 16 matches
     */
    public List<KnockoutMatch> getRoundOf16Matches() {
        return knockoutMatchDao.getRoundOf16Matches();
    }
    
    /**
     * Get Quarter-Final matches
     */
    public List<KnockoutMatch> getQuarterFinalMatches() {
        return knockoutMatchDao.getQuarterFinalMatches();
    }
    
    /**
     * Get Semi-Final matches
     */
    public List<KnockoutMatch> getSemiFinalMatches() {
        return knockoutMatchDao.getSemiFinalMatches();
    }
    
    /**
     * Get Third Place match
     */
    public KnockoutMatch getThirdPlaceMatch() {
        return knockoutMatchDao.getThirdPlaceMatch();
    }
    
    /**
     * Get Final match
     */
    public KnockoutMatch getFinalMatch() {
        return knockoutMatchDao.getFinalMatch();
    }
    
    /**
     * Get champion (winner of final)
     */
    public String getChampion() {
        return knockoutMatchDao.getChampion();
    }
    
    /**
     * Get third place winner
     */
    public String getThirdPlace() {
        return knockoutMatchDao.getThirdPlace();
    }
    
    /**
     * Clear all knockout matches
     */
    public void clearKnockoutBracket() {
        knockoutMatchDao.deleteAll();
    }
    
    /**
     * Get knockout match count
     */
    public int getKnockoutMatchCount() {
        return knockoutMatchDao.getCount();
    }
    
    /**
     * Get completed knockout match count
     */
    public int getCompletedKnockoutMatchCount() {
        return knockoutMatchDao.getCompletedCount();
    }
    
    /**
     * Import knockout matches from JSON in assets
     */
    public int importKnockoutFromAssets(String filename) {
        List<Match> allMatches = JsonUtil.loadMatchesFromAssets(context, filename);
        return importKnockoutMatches(allMatches);
    }
    
    /**
     * Import knockout matches from JSON string
     */
    public int importKnockoutFromJson(String jsonString) {
        List<Match> allMatches = JsonUtil.parseMatchesJson(jsonString);
        return importKnockoutMatches(allMatches);
    }
    
    /**
     * Import knockout matches from match list
     * Filters out GROUP stage matches and imports only knockout matches
     */
    private int importKnockoutMatches(List<Match> allMatches) {
        if (allMatches == null || allMatches.isEmpty()) {
            return 0;
        }
        
        // Clear existing knockout bracket
        knockoutMatchDao.deleteAll();
        
        int importedCount = 0;
        
        for (Match match : allMatches) {
            // Skip group stage matches
            if ("GROUP".equals(match.getStage())) {
                continue;
            }
            
            KnockoutMatch knockoutMatch = convertMatchToKnockout(match);
            if (knockoutMatch != null) {
                knockoutMatchDao.insert(knockoutMatch);
                importedCount++;
            }
        }
        
        return importedCount;
    }
    
    /**
     * Convert a Match to KnockoutMatch
     */
    private KnockoutMatch convertMatchToKnockout(Match match) {
        KnockoutMatch knockout = new KnockoutMatch();
        knockout.setId(match.getId());
        knockout.setMatchNumber(match.getMatchNumber());
        knockout.setTeam1Id(match.getTeam1Id());
        knockout.setTeam2Id(match.getTeam2Id());
        knockout.setTeam1Name(match.getTeam1Name());
        knockout.setTeam2Name(match.getTeam2Name());
        knockout.setTeam1Score(match.getTeam1Score());
        knockout.setTeam2Score(match.getTeam2Score());
        knockout.setTeam1PenaltyScore(match.getTeam1PenaltyScore());
        knockout.setTeam2PenaltyScore(match.getTeam2PenaltyScore());
        knockout.setCompleted(match.isCompleted());
        
        // Map stage to round
        String round = mapStageToRound(match.getStage());
        knockout.setRound(round);
        
        // Set bracket position based on match ID
        knockout.setBracketPosition(getBracketPosition(match.getId(), round));
        
        // Set next match ID based on bracket structure
        knockout.setNextMatchId(getNextMatchId(match.getId(), round));
        
        // Determine winner if match is completed
        if (match.isCompleted()) {
            knockout.determineWinner();
        }
        
        return knockout;
    }
    
    /**
     * Map match stage to knockout round
     */
    private String mapStageToRound(String stage) {
        if (stage == null) return "ROUND_16";
        
        switch (stage) {
            case "ROUND_OF_16":
                return "ROUND_16";
            case "QUARTER_FINAL":
                return "QUARTER";
            case "SEMI_FINAL":
                return "SEMI";
            case "THIRD_PLACE":
                return "THIRD_PLACE";
            case "FINAL":
                return "FINAL";
            default:
                return stage;
        }
    }
    
    /**
     * Get bracket position based on match ID
     */
    private String getBracketPosition(int matchId, String round) {
        if ("ROUND_16".equals(round)) {
            return "R16_" + (matchId - 48);
        } else if ("QUARTER".equals(round)) {
            return "QF_" + (matchId - 56);
        } else if ("SEMI".equals(round)) {
            return "SF_" + (matchId - 60);
        } else if ("THIRD_PLACE".equals(round)) {
            return "3RD";
        } else if ("FINAL".equals(round)) {
            return "FINAL";
        }
        return String.valueOf(matchId);
    }
    
    /**
     * Get next match ID based on current match ID and round
     */
    private Integer getNextMatchId(int matchId, String round) {
        if ("ROUND_16".equals(round)) {
            // R16 matches feed into QF
            if (matchId == 49 || matchId == 50) return 57;
            if (matchId == 51 || matchId == 52) return 58;
            if (matchId == 53 || matchId == 54) return 59;
            if (matchId == 55 || matchId == 56) return 60;
        } else if ("QUARTER".equals(round)) {
            // QF matches feed into SF
            if (matchId == 57 || matchId == 58) return 61;
            if (matchId == 59 || matchId == 60) return 62;
        } else if ("SEMI".equals(round)) {
            // SF winners go to Final
            return 64;
        }
        return null;
    }
    
    /**
     * Check if knockout bracket exists
     */
    public boolean hasKnockoutBracket() {
        return knockoutMatchDao.getCount() > 0;
    }
    
    /**
     * Check if tournament is complete
     */
    public boolean isTournamentComplete() {
        KnockoutMatch finalMatch = knockoutMatchDao.getFinalMatch();
        return finalMatch != null && finalMatch.isCompleted();
    }
}
