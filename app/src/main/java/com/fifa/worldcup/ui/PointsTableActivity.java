package com.fifa.worldcup.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.fifa.worldcup.R;
import com.fifa.worldcup.adapter.StandingsAdapter;
import com.fifa.worldcup.databinding.ActivityPointsTableBinding;
import com.fifa.worldcup.model.Team;
import com.fifa.worldcup.service.MatchService;
import com.fifa.worldcup.service.StandingsService;
import com.fifa.worldcup.util.Constants;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

/**
 * Points Table Activity - View real-time group standings
 */
public class PointsTableActivity extends AppCompatActivity {
    
    private ActivityPointsTableBinding binding;
    private StandingsService standingsService;
    private MatchService matchService;
    private StandingsAdapter standingsAdapter;
    private String currentGroup = "A";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPointsTableBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        standingsService = new StandingsService(this);
        matchService = new MatchService(this);
        
        setupToolbar();
        setupTabs();
        setupRecyclerView();
        setupClickListeners();
        
        loadStandings();
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Points Table");
        }
    }
    
    private void setupTabs() {
        for (String group : Constants.GROUPS) {
            binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Group " + group));
        }
        
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentGroup = Constants.GROUPS[tab.getPosition()];
                loadStandings();
            }
            
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }
    
    private void setupRecyclerView() {
        standingsAdapter = new StandingsAdapter();
        binding.recyclerViewStandings.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewStandings.setAdapter(standingsAdapter);
    }
    
    private void setupClickListeners() {
        binding.btnRefresh.setOnClickListener(v -> loadStandings());
        
        binding.btnRecalculate.setOnClickListener(v -> {
            showStatus("Recalculating all standings...");
            standingsService.recalculateAllStandings();
            loadStandings();
            showStatus("All standings recalculated");
        });
    }
    
    private void loadStandings() {
        List<Team> standings = standingsService.getGroupStandings(currentGroup);
        standingsAdapter.setTeams(standings);
        
        binding.tvGroupTitle.setText("Group " + currentGroup + " Standings");
        
        // Update match info for this group
        List matches = matchService.getMatchesByGroup(currentGroup);
        List completedMatches = matchService.getCompletedMatchesByGroup(currentGroup);
        binding.tvMatchInfo.setText("Matches: " + completedMatches.size() + "/" + matches.size() + " completed");
        
        if (standings.isEmpty()) {
            binding.tvEmptyMessage.setVisibility(View.VISIBLE);
            binding.cardTableHeader.setVisibility(View.GONE);
        } else {
            binding.tvEmptyMessage.setVisibility(View.GONE);
            binding.cardTableHeader.setVisibility(View.VISIBLE);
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
