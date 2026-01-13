package com.fifa.worldcup.ui;

import android.os.Bundle;
import android.text.InputFilter;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.fifa.worldcup.R;
import com.fifa.worldcup.adapter.KnockoutBracketAdapter;
import com.fifa.worldcup.databinding.ActivityKnockoutBracketBinding;
import com.fifa.worldcup.model.KnockoutMatch;
import com.fifa.worldcup.service.KnockoutService;
import com.fifa.worldcup.service.MatchService;
import com.fifa.worldcup.service.StandingsService;
import com.fifa.worldcup.util.Constants;

import java.util.List;

/**
 * Knockout Bracket Activity - Manage knockout stage matches
 */
public class KnockoutBracketActivity extends AppCompatActivity 
        implements KnockoutBracketAdapter.OnKnockoutMatchClickListener {
    
    private ActivityKnockoutBracketBinding binding;
    private KnockoutService knockoutService;
    private MatchService matchService;
    private StandingsService standingsService;
    private KnockoutBracketAdapter bracketAdapter;
    private KnockoutMatch selectedMatch = null;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityKnockoutBracketBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        knockoutService = new KnockoutService(this);
        matchService = new MatchService(this);
        standingsService = new StandingsService(this);
        
        setupToolbar();
        setupRecyclerView();
        setupClickListeners();
        setupScoreInputs();
        
        loadBracket();
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Knockout Bracket");
        }
    }
    
    private void setupRecyclerView() {
        bracketAdapter = new KnockoutBracketAdapter(this);
        binding.recyclerViewBracket.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewBracket.setAdapter(bracketAdapter);
    }
    
    private void setupClickListeners() {
        binding.btnGenerateBracket.setOnClickListener(v -> generateBracket());
        
        binding.btnImportKnockout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Import Knockout Matches")
                    .setMessage("Import FIFA 2022 knockout stage results?\n\n" +
                            "This will clear existing knockout data and import actual results.")
                    .setPositiveButton("Import", (dialog, which) -> {
                        importKnockoutMatches();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        
        binding.btnRefresh.setOnClickListener(v -> {
            clearSelection();
            loadBracket();
        });
        
        binding.btnUpdateScore.setOnClickListener(v -> updateKnockoutScore());
    }
    
    private void setupScoreInputs() {
        InputFilter[] filters = new InputFilter[] {
                new InputFilter.LengthFilter(2)
        };
        binding.editTeam1Score.setFilters(filters);
        binding.editTeam2Score.setFilters(filters);
        binding.editTeam1Penalty.setFilters(filters);
        binding.editTeam2Penalty.setFilters(filters);
    }
    
    private void loadBracket() {
        List<KnockoutMatch> matches = knockoutService.getAllKnockoutMatches();
        bracketAdapter.setMatches(matches);
        
        // Check for champion
        String champion = knockoutService.getChampion();
        if (champion != null) {
            binding.cardChampion.setVisibility(View.VISIBLE);
            binding.tvChampion.setText("🏆 " + champion);
        } else {
            binding.cardChampion.setVisibility(View.GONE);
        }
        
        if (matches.isEmpty()) {
            binding.tvEmptyMessage.setVisibility(View.VISIBLE);
            binding.btnGenerateBracket.setVisibility(View.VISIBLE);
        } else {
            binding.tvEmptyMessage.setVisibility(View.GONE);
            binding.btnGenerateBracket.setVisibility(View.GONE);
        }
    }
    
    private void generateBracket() {
        // Check if all group matches are complete
        if (!standingsService.areAllGroupMatchesComplete()) {
            new AlertDialog.Builder(this)
                    .setTitle("Incomplete Group Stage")
                    .setMessage("Not all group matches are completed.\n\n" +
                            "Complete all group stage matches before generating the knockout bracket, " +
                            "or import match data first.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }
        
        boolean success = knockoutService.generateRoundOf16Bracket();
        if (success) {
            showToast("Knockout bracket generated");
            loadBracket();
        } else {
            showToast("Failed to generate bracket");
        }
    }
    
    private void importKnockoutMatches() {
        int count = knockoutService.importKnockoutFromAssets(Constants.JSON_KNOCKOUT_FILE);
        if (count > 0) {
            showToast("Imported " + count + " knockout matches");
            loadBracket();
        } else {
            showToast("Failed to import knockout matches");
        }
    }
    
    @Override
    public void onKnockoutMatchClick(KnockoutMatch match) {
        if (!match.hasTeams()) {
            showToast("Teams not yet determined for this match");
            return;
        }
        
        selectedMatch = match;
        bracketAdapter.setSelectedMatch(match);
        
        // Show score entry card
        binding.cardScoreEntry.setVisibility(View.VISIBLE);
        
        // Populate match details
        String matchInfo = match.getTeam1Name() + " vs " + match.getTeam2Name() + 
                " (" + match.getRoundDisplayName() + ")";
        binding.tvSelectedMatch.setText(matchInfo);
        
        // Set current scores
        binding.editTeam1Score.setText(String.valueOf(match.getTeam1Score()));
        binding.editTeam2Score.setText(String.valueOf(match.getTeam2Score()));
        
        // Handle penalty scores
        if (match.getTeam1PenaltyScore() != null) {
            binding.editTeam1Penalty.setText(String.valueOf(match.getTeam1PenaltyScore()));
        } else {
            binding.editTeam1Penalty.setText("");
        }
        
        if (match.getTeam2PenaltyScore() != null) {
            binding.editTeam2Penalty.setText(String.valueOf(match.getTeam2PenaltyScore()));
        } else {
            binding.editTeam2Penalty.setText("");
        }
    }
    
    private void updateKnockoutScore() {
        if (selectedMatch == null) {
            showToast("Please select a match first");
            return;
        }
        
        String score1Str = binding.editTeam1Score.getText().toString().trim();
        String score2Str = binding.editTeam2Score.getText().toString().trim();
        String penalty1Str = binding.editTeam1Penalty.getText().toString().trim();
        String penalty2Str = binding.editTeam2Penalty.getText().toString().trim();
        
        if (score1Str.isEmpty() || score2Str.isEmpty()) {
            showToast("Please enter scores for both teams");
            return;
        }
        
        int score1, score2;
        Integer penalty1 = null, penalty2 = null;
        
        try {
            score1 = Integer.parseInt(score1Str);
            score2 = Integer.parseInt(score2Str);
            
            // Parse penalty scores if provided
            if (!penalty1Str.isEmpty()) {
                penalty1 = Integer.parseInt(penalty1Str);
            }
            if (!penalty2Str.isEmpty()) {
                penalty2 = Integer.parseInt(penalty2Str);
            }
        } catch (NumberFormatException e) {
            showToast("Invalid score format");
            return;
        }
        
        // Validate scores
        if (score1 < 0 || score2 < 0) {
            showToast("Scores cannot be negative");
            return;
        }
        
        // For knockout matches, there must be a winner
        if (score1 == score2) {
            // Need penalties for a draw
            if (penalty1 == null || penalty2 == null) {
                showToast("Draw in knockout - enter penalty scores");
                return;
            }
            if (penalty1.equals(penalty2)) {
                showToast("Penalty scores must determine a winner");
                return;
            }
        }
        
        // Update knockout match result
        knockoutService.updateKnockoutMatchResult(selectedMatch.getId(), score1, score2, penalty1, penalty2);
        
        showToast("Result updated: " + selectedMatch.getTeam1Name() + " " + score1 + 
                " - " + score2 + " " + selectedMatch.getTeam2Name());
        
        loadBracket();
        clearSelection();
    }
    
    private void clearSelection() {
        selectedMatch = null;
        bracketAdapter.setSelectedMatch(null);
        binding.cardScoreEntry.setVisibility(View.GONE);
    }
    
    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
