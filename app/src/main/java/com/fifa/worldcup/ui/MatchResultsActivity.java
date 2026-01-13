package com.fifa.worldcup.ui;

import android.os.Bundle;
import android.text.InputFilter;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.fifa.worldcup.R;
import com.fifa.worldcup.adapter.MatchAdapter;
import com.fifa.worldcup.databinding.ActivityMatchResultsBinding;
import com.fifa.worldcup.model.Match;
import com.fifa.worldcup.service.MatchService;
import com.fifa.worldcup.service.StandingsService;
import com.fifa.worldcup.util.Constants;

import java.util.List;

/**
 * Match Results Activity - Enter and edit match scores
 */
public class MatchResultsActivity extends AppCompatActivity implements MatchAdapter.OnMatchClickListener {
    
    private ActivityMatchResultsBinding binding;
    private MatchService matchService;
    private StandingsService standingsService;
    private MatchAdapter matchAdapter;
    private Match selectedMatch = null;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMatchResultsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        matchService = new MatchService(this);
        standingsService = new StandingsService(this);
        
        setupToolbar();
        setupRecyclerView();
        setupClickListeners();
        setupScoreInputs();
        
        loadMatches();
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Match Results");
        }
    }
    
    private void setupRecyclerView() {
        matchAdapter = new MatchAdapter(this);
        binding.recyclerViewMatches.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewMatches.setAdapter(matchAdapter);
    }
    
    private void setupClickListeners() {
        binding.btnUpdateScore.setOnClickListener(v -> updateScore());
        binding.btnClearResult.setOnClickListener(v -> clearResult());
        binding.btnRefresh.setOnClickListener(v -> {
            clearSelection();
            loadMatches();
        });
    }
    
    private void setupScoreInputs() {
        // Limit score to 2 digits (0-99)
        InputFilter[] filters = new InputFilter[] {
                new InputFilter.LengthFilter(2)
        };
        binding.editTeam1Score.setFilters(filters);
        binding.editTeam2Score.setFilters(filters);
    }
    
    private void loadMatches() {
        List<Match> matches = matchService.getAllGroupMatches();
        matchAdapter.setMatches(matches);
        
        // Update counts
        int total = matchService.getGroupMatchCount();
        int completed = matchService.getCompletedGroupMatchCount();
        binding.tvMatchCount.setText("Group Matches: " + completed + "/" + total + " completed");
        
        if (matches.isEmpty()) {
            binding.tvEmptyMessage.setVisibility(View.VISIBLE);
            binding.cardScoreEntry.setVisibility(View.GONE);
        } else {
            binding.tvEmptyMessage.setVisibility(View.GONE);
        }
    }
    
    @Override
    public void onMatchClick(Match match) {
        selectedMatch = match;
        matchAdapter.setSelectedMatch(match);
        
        // Show score entry card
        binding.cardScoreEntry.setVisibility(View.VISIBLE);
        
        // Populate match details
        binding.tvTeam1Name.setText(match.getTeam1Name());
        binding.tvTeam2Name.setText(match.getTeam2Name());
        String matchInfo = "Match #" + match.getMatchNumber() + " • Group " + match.getGroup();
        binding.tvSelectedMatch.setText(matchInfo);
        
        // Set current scores
        binding.editTeam1Score.setText(String.valueOf(match.getTeam1Score()));
        binding.editTeam2Score.setText(String.valueOf(match.getTeam2Score()));
        
        // Update button states
        binding.btnClearResult.setEnabled(match.isCompleted());
    }
    
    private void updateScore() {
        if (selectedMatch == null) {
            showStatus("Please select a match first");
            return;
        }
        
        String score1Str = binding.editTeam1Score.getText().toString().trim();
        String score2Str = binding.editTeam2Score.getText().toString().trim();
        
        if (score1Str.isEmpty() || score2Str.isEmpty()) {
            showStatus("Please enter scores for both teams");
            return;
        }
        
        int score1, score2;
        try {
            score1 = Integer.parseInt(score1Str);
            score2 = Integer.parseInt(score2Str);
        } catch (NumberFormatException e) {
            showStatus("Invalid score format");
            return;
        }
        
        // Validate scores
        if (score1 < 0 || score2 < 0) {
            showStatus("Scores cannot be negative");
            return;
        }
        
        if (score1 > Constants.MAX_SCORE || score2 > Constants.MAX_SCORE) {
            showStatus("Score cannot exceed " + Constants.MAX_SCORE);
            return;
        }
        
        // Update match result
        matchService.updateMatchResult(selectedMatch.getId(), score1, score2);
        
        // Recalculate standings for both teams
        standingsService.updateStandings(selectedMatch.getId());
        
        showStatus("Result updated: " + selectedMatch.getTeam1Name() + " " + score1 + 
                " - " + score2 + " " + selectedMatch.getTeam2Name());
        
        loadMatches();
        
        // Refresh selected match
        selectedMatch = matchService.getMatchById(selectedMatch.getId());
        if (selectedMatch != null) {
            onMatchClick(selectedMatch);
        }
    }
    
    private void clearResult() {
        if (selectedMatch == null) {
            showStatus("Please select a match first");
            return;
        }
        
        new AlertDialog.Builder(this)
                .setTitle("Clear Result")
                .setMessage("Clear result for " + selectedMatch.getTeam1Name() + 
                        " vs " + selectedMatch.getTeam2Name() + "?\n\n" +
                        "This will reset the score to 0-0 and recalculate standings.")
                .setPositiveButton("Clear", (dialog, which) -> {
                    // Get team IDs before clearing
                    int team1Id = selectedMatch.getTeam1Id();
                    int team2Id = selectedMatch.getTeam2Id();
                    
                    // Clear match result
                    matchService.clearMatchResult(selectedMatch.getId());
                    
                    // Recalculate standings for both teams
                    standingsService.recalculateTeamStats(team1Id);
                    standingsService.recalculateTeamStats(team2Id);
                    
                    showStatus("Result cleared");
                    loadMatches();
                    
                    // Clear selection
                    clearSelection();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    private void clearSelection() {
        selectedMatch = null;
        matchAdapter.setSelectedMatch(null);
        binding.cardScoreEntry.setVisibility(View.GONE);
    }
    
    private void showStatus(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
