package com.fifa.worldcup.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.fifa.worldcup.R;
import com.fifa.worldcup.adapter.MatchAdapter;
import com.fifa.worldcup.databinding.ActivityMatchSchedulingBinding;
import com.fifa.worldcup.model.Match;
import com.fifa.worldcup.service.MatchService;
import com.fifa.worldcup.service.StandingsService;
import com.fifa.worldcup.service.TeamService;
import com.fifa.worldcup.util.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Match Scheduling Activity - View and manage match schedule
 */
public class MatchSchedulingActivity extends AppCompatActivity {
    
    private ActivityMatchSchedulingBinding binding;
    private MatchService matchService;
    private TeamService teamService;
    private StandingsService standingsService;
    private MatchAdapter matchAdapter;
    private String currentFilter = "ALL";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMatchSchedulingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        matchService = new MatchService(this);
        teamService = new TeamService(this);
        standingsService = new StandingsService(this);
        
        setupToolbar();
        setupFilterSpinner();
        setupRecyclerView();
        setupClickListeners();
        
        loadMatches();
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Match Scheduling");
        }
    }
    
    private void setupFilterSpinner() {
        List<String> filters = new ArrayList<>();
        filters.add("All Groups");
        for (String group : Constants.GROUPS) {
            filters.add("Group " + group);
        }
        filters.add("Knockout Stage");
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                filters
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerFilter.setAdapter(adapter);
        
        binding.spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == 0) {
                    currentFilter = "ALL";
                } else if (position <= 8) {
                    currentFilter = Constants.GROUPS[position - 1];
                } else {
                    currentFilter = "KNOCKOUT";
                }
                loadMatches();
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
    
    private void setupRecyclerView() {
        matchAdapter = new MatchAdapter(null);
        binding.recyclerViewMatches.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewMatches.setAdapter(matchAdapter);
    }
    
    private void setupClickListeners() {
        binding.btnImportSchedule.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Import Match Schedule")
                    .setMessage("This will import all FIFA 2022 match results.\n\n" +
                            "Warning: This will clear existing matches and recalculate all standings.")
                    .setPositiveButton("Import", (dialog, which) -> {
                        importSchedule();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        
        binding.btnGenerateMatches.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Generate Group Matches")
                    .setMessage("Generate round-robin matches for all groups based on registered teams?\n\n" +
                            "This will create matches where each team plays every other team in their group once.")
                    .setPositiveButton("Generate", (dialog, which) -> {
                        generateGroupMatches();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        
        binding.btnClearMatches.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Clear All Matches")
                    .setMessage("Are you sure you want to delete all matches?\n\n" +
                            "This will also reset all team statistics.")
                    .setPositiveButton("Clear", (dialog, which) -> {
                        matchService.clearAllMatches();
                        teamService.resetAllStatistics();
                        showStatus("All matches cleared");
                        loadMatches();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
        
        binding.btnRefresh.setOnClickListener(v -> loadMatches());
    }
    
    private void loadMatches() {
        List<Match> matches;
        
        switch (currentFilter) {
            case "ALL":
                matches = matchService.getAllMatches();
                break;
            case "KNOCKOUT":
                matches = matchService.getAllKnockoutMatches();
                break;
            default:
                matches = matchService.getMatchesByGroup(currentFilter);
                break;
        }
        
        matchAdapter.setMatches(matches);
        
        // Update counts
        int total = matchService.getMatchCount();
        int completed = matchService.getCompletedMatchCount();
        binding.tvMatchCount.setText("Matches: " + completed + "/" + total + " completed");
        
        if (matches.isEmpty()) {
            binding.tvEmptyMessage.setVisibility(View.VISIBLE);
            binding.tvEmptyMessage.setText("No matches found.\nImport or generate matches.");
        } else {
            binding.tvEmptyMessage.setVisibility(View.GONE);
        }
    }
    
    private void importSchedule() {
        // Clear existing data
        matchService.clearAllMatches();
        teamService.clearAllTeams();
        
        // Import teams first
        int teamCount = teamService.importTeamsFromAssets(Constants.JSON_TEAMS_FILE);
        
        // Import matches
        int matchCount = matchService.importMatchesFromAssets(Constants.JSON_MATCHES_FILE);
        
        if (matchCount > 0) {
            // Recalculate all standings
            standingsService.recalculateAllStandings();
            
            showStatus("Imported " + teamCount + " teams and " + matchCount + " matches");
            loadMatches();
        } else {
            showStatus("Failed to import matches. Check JSON file.");
        }
    }
    
    private void generateGroupMatches() {
        int teamCount = teamService.getTeamCount();
        if (teamCount < 8) {
            showStatus("Need at least 8 teams to generate matches");
            return;
        }
        
        int matchCount = matchService.generateGroupStageMatches();
        if (matchCount > 0) {
            showStatus("Generated " + matchCount + " group stage matches");
            loadMatches();
        } else {
            showStatus("Failed to generate matches");
        }
    }
    
    private void showStatus(String message) {
        binding.tvStatus.setText(message);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
