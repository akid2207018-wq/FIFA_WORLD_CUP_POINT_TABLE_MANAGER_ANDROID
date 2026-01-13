package com.fifa.worldcup.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.fifa.worldcup.R;
import com.fifa.worldcup.adapter.MatchHistoryAdapter;
import com.fifa.worldcup.databinding.ActivityMatchHistoryBinding;
import com.fifa.worldcup.model.Match;
import com.fifa.worldcup.service.MatchService;
import com.fifa.worldcup.util.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Match History Activity - View past match results
 */
public class MatchHistoryActivity extends AppCompatActivity {
    
    private ActivityMatchHistoryBinding binding;
    private MatchService matchService;
    private MatchHistoryAdapter matchAdapter;
    private List<Match> allMatches = new ArrayList<>();
    private String currentFilter = "ALL";
    private String searchQuery = "";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMatchHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        matchService = new MatchService(this);
        
        setupToolbar();
        setupFilterSpinner();
        setupRecyclerView();
        setupSearch();
        setupClickListeners();
        
        loadMatches();
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Match History");
        }
    }
    
    private void setupFilterSpinner() {
        List<String> filters = new ArrayList<>();
        filters.add("All Matches");
        filters.add("Completed Only");
        filters.add("Pending Only");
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
                switch (position) {
                    case 0:
                        currentFilter = "ALL";
                        break;
                    case 1:
                        currentFilter = "COMPLETED";
                        break;
                    case 2:
                        currentFilter = "PENDING";
                        break;
                    case 11:  // After 8 groups + 3 options
                        currentFilter = "KNOCKOUT";
                        break;
                    default:
                        if (position >= 3 && position <= 10) {
                            currentFilter = "GROUP_" + Constants.GROUPS[position - 3];
                        }
                        break;
                }
                applyFilters();
            }
            
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
    
    private void setupRecyclerView() {
        matchAdapter = new MatchHistoryAdapter();
        binding.recyclerViewHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewHistory.setAdapter(matchAdapter);
    }
    
    private void setupSearch() {
        binding.editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().toLowerCase().trim();
                applyFilters();
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    
    private void setupClickListeners() {
        binding.btnRefresh.setOnClickListener(v -> loadMatches());
        
        binding.btnClearSearch.setOnClickListener(v -> {
            binding.editSearch.setText("");
            searchQuery = "";
            applyFilters();
        });
    }
    
    private void loadMatches() {
        allMatches = matchService.getAllMatches();
        applyFilters();
        
        // Update total count
        int total = allMatches.size();
        int completed = (int) allMatches.stream().filter(Match::isCompleted).count();
        binding.tvTotalMatches.setText("Total: " + total + " matches (" + completed + " completed)");
    }
    
    private void applyFilters() {
        List<Match> filteredMatches = new ArrayList<>(allMatches);
        
        // Apply status/group filter
        switch (currentFilter) {
            case "ALL":
                // No filter
                break;
            case "COMPLETED":
                filteredMatches = filteredMatches.stream()
                        .filter(Match::isCompleted)
                        .collect(Collectors.toList());
                break;
            case "PENDING":
                filteredMatches = filteredMatches.stream()
                        .filter(m -> !m.isCompleted())
                        .collect(Collectors.toList());
                break;
            case "KNOCKOUT":
                filteredMatches = filteredMatches.stream()
                        .filter(m -> !m.isGroupMatch())
                        .collect(Collectors.toList());
                break;
            default:
                if (currentFilter.startsWith("GROUP_")) {
                    String group = currentFilter.replace("GROUP_", "");
                    filteredMatches = filteredMatches.stream()
                            .filter(m -> group.equals(m.getGroup()))
                            .collect(Collectors.toList());
                }
                break;
        }
        
        // Apply search filter
        if (!searchQuery.isEmpty()) {
            filteredMatches = filteredMatches.stream()
                    .filter(m -> 
                            m.getTeam1Name().toLowerCase().contains(searchQuery) ||
                            m.getTeam2Name().toLowerCase().contains(searchQuery))
                    .collect(Collectors.toList());
        }
        
        matchAdapter.setMatches(filteredMatches);
        
        // Update count
        binding.tvFilteredCount.setText("Showing: " + filteredMatches.size() + " matches");
        
        if (filteredMatches.isEmpty()) {
            binding.tvEmptyMessage.setVisibility(View.VISIBLE);
        } else {
            binding.tvEmptyMessage.setVisibility(View.GONE);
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
