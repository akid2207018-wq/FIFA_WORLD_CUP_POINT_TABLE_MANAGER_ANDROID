package com.fifa.worldcup.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.fifa.worldcup.R;
import com.fifa.worldcup.adapter.GroupAdapter;
import com.fifa.worldcup.databinding.ActivityGroupFormationBinding;
import com.fifa.worldcup.model.Team;
import com.fifa.worldcup.service.TeamService;
import com.fifa.worldcup.util.Constants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Group Formation Activity - View teams organized by groups A-H
 */
public class GroupFormationActivity extends AppCompatActivity {
    
    private ActivityGroupFormationBinding binding;
    private TeamService teamService;
    private GroupAdapter groupAdapter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGroupFormationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        teamService = new TeamService(this);
        
        setupToolbar();
        setupRecyclerView();
        setupClickListeners();
        
        loadGroups();
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Group Formation");
        }
    }
    
    private void setupRecyclerView() {
        groupAdapter = new GroupAdapter();
        binding.recyclerViewGroups.setLayoutManager(new GridLayoutManager(this, 2));
        binding.recyclerViewGroups.setAdapter(groupAdapter);
    }
    
    private void setupClickListeners() {
        binding.btnRefresh.setOnClickListener(v -> loadGroups());
        
        binding.btnImportTeams.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Import FIFA 2022 Teams")
                    .setMessage("This will import all 32 teams from FIFA World Cup 2022.\n\n" +
                            "Do you want to clear existing teams first?")
                    .setPositiveButton("Clear & Import", (dialog, which) -> {
                        teamService.clearAllTeams();
                        importTeams();
                    })
                    .setNeutralButton("Add to Existing", (dialog, which) -> {
                        importTeams();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }
    
    private void loadGroups() {
        Map<String, List<Team>> groupMap = new HashMap<>();
        
        // Initialize all groups
        for (String group : Constants.GROUPS) {
            groupMap.put(group, new ArrayList<>());
        }
        
        // Populate groups with teams
        List<Team> allTeams = teamService.getAllTeams();
        for (Team team : allTeams) {
            String group = team.getGroup();
            if (group != null && groupMap.containsKey(group)) {
                groupMap.get(group).add(team);
            }
        }
        
        groupAdapter.setGroups(groupMap);
        
        // Update status
        int totalTeams = allTeams.size();
        binding.tvGroupStatus.setText("8 Groups • " + totalTeams + "/32 Teams");
        
        if (totalTeams == Constants.TOTAL_TEAMS) {
            showStatus("All 32 teams loaded");
        } else {
            showStatus(totalTeams + " teams loaded");
        }
    }
    
    private void importTeams() {
        int count = teamService.importTeamsFromAssets(Constants.JSON_TEAMS_FILE);
        if (count > 0) {
            showStatus("Imported " + count + " teams");
            loadGroups();
        } else {
            showStatus("Failed to import teams. Check JSON file.");
        }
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
