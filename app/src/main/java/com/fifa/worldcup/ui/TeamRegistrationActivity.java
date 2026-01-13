package com.fifa.worldcup.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.fifa.worldcup.R;
import com.fifa.worldcup.adapter.TeamAdapter;
import com.fifa.worldcup.databinding.ActivityTeamRegistrationBinding;
import com.fifa.worldcup.model.Team;
import com.fifa.worldcup.service.TeamService;
import com.fifa.worldcup.util.Constants;

import java.util.List;

/**
 * Team Registration Activity - Add, edit, and delete teams
 */
public class TeamRegistrationActivity extends AppCompatActivity implements TeamAdapter.OnTeamClickListener {
    
    private ActivityTeamRegistrationBinding binding;
    private TeamService teamService;
    private TeamAdapter teamAdapter;
    private Team editingTeam = null;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            binding = ActivityTeamRegistrationBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());
            
            teamService = new TeamService(this);
            
            setupToolbar();
            setupGroupSpinner();
            setupRecyclerView();
            setupClickListeners();
            setupTextWatchers();
            
            loadTeams();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error initializing activity: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Team Registration");
        }
    }
    
    private void setupGroupSpinner() {
        try {
            String[] groups = Constants.GROUPS;
            if (groups != null && groups.length > 0) {
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        groups
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spinnerGroup.setAdapter(adapter);
            } else {
                showStatus("Error: No groups available");
            }
        } catch (Exception e) {
            showStatus("Error setting up spinner: " + e.getMessage());
        }
    }
    
    private void setupRecyclerView() {
        teamAdapter = new TeamAdapter(this);
        binding.recyclerViewTeams.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewTeams.setAdapter(teamAdapter);
    }
    
    private void setupClickListeners() {
        binding.btnAddTeam.setOnClickListener(v -> addOrUpdateTeam());
        binding.btnClearForm.setOnClickListener(v -> clearForm());
        binding.btnImportTeams.setOnClickListener(v -> importTeams());
    }
    
    private void setupTextWatchers() {
        // Auto-uppercase for team code
        binding.editTeamCode.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            
            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString();
                if (!text.equals(text.toUpperCase())) {
                    binding.editTeamCode.removeTextChangedListener(this);
                    binding.editTeamCode.setText(text.toUpperCase());
                    binding.editTeamCode.setSelection(text.length());
                    binding.editTeamCode.addTextChangedListener(this);
                }
            }
        });
    }
    
    private void loadTeams() {
        try {
            List<Team> teams = teamService.getAllTeams();
            if (teams != null) {
                teamAdapter.setTeams(teams);
            } else {
                teamAdapter.setTeams(new java.util.ArrayList<>());
            }
        } catch (Exception e) {
            showStatus("Error loading teams: " + e.getMessage());
        }
    }
    
    private void addOrUpdateTeam() {
        String name = binding.editTeamName.getText().toString().trim();
        String code = binding.editTeamCode.getText().toString().trim().toUpperCase();
        String flag = binding.editTeamFlag.getText().toString().trim();
        String group = binding.spinnerGroup.getSelectedItem().toString();
        
        // Validation
        if (name.isEmpty()) {
            binding.editTeamName.setError("Team name is required");
            return;
        }
        
        if (code.isEmpty()) {
            binding.editTeamCode.setError("Team code is required");
            return;
        }
        
        if (code.length() != 3) {
            binding.editTeamCode.setError("Code must be 3 letters");
            return;
        }
        
        if (!code.matches("[A-Z]{3}")) {
            binding.editTeamCode.setError("Code must contain only letters");
            return;
        }
        
        if (editingTeam == null) {
            // Adding new team
            if (teamService.teamNameExists(name)) {
                binding.editTeamName.setError("Team name already exists");
                return;
            }
            
            if (teamService.teamCodeExists(code)) {
                binding.editTeamCode.setError("Team code already exists");
                return;
            }
            
            Team team = new Team(teamService.getNextId(), name, code, group);
            if (!flag.isEmpty()) {
                team.setFlag(flag);
            }
            long result = teamService.addTeam(team);
            
            if (result > 0) {
                showStatus("Team added successfully");
                clearForm();
                loadTeams();
            } else {
                showStatus("Failed to add team");
            }
        } else {
            // Updating existing team
            if (!name.equals(editingTeam.getName()) && teamService.teamNameExists(name)) {
                binding.editTeamName.setError("Team name already exists");
                return;
            }
            
            if (!code.equals(editingTeam.getCode()) && teamService.teamCodeExists(code)) {
                binding.editTeamCode.setError("Team code already exists");
                return;
            }
            
            editingTeam.setName(name);
            editingTeam.setCode(code);
            editingTeam.setGroup(group);
            if (!flag.isEmpty()) {
                editingTeam.setFlag(flag);
            }
            teamService.updateTeam(editingTeam);
            
            showStatus("Team updated successfully");
            clearForm();
            loadTeams();
        }
    }
    
    private void clearForm() {
        binding.editTeamName.setText("");
        binding.editTeamCode.setText("");
        binding.spinnerGroup.setSelection(0);
        binding.editTeamName.setError(null);
        binding.editTeamCode.setError(null);
        binding.btnAddTeam.setText("Add Team");
        editingTeam = null;
    }
    
    private void importTeams() {
        new AlertDialog.Builder(this)
                .setTitle("Import Teams")
                .setMessage("Import FIFA 2022 teams from JSON file?\n\nThis will add 32 teams to the database.")
                .setPositiveButton("Import", (dialog, which) -> {
                    int count = teamService.importTeamsFromAssets(Constants.JSON_TEAMS_FILE);
                    if (count > 0) {
                        showStatus("Imported " + count + " teams");
                        loadTeams();
                    } else {
                        showStatus("No teams imported. Check JSON file.");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    @Override
    public void onTeamEdit(Team team) {
        // Edit team
        editingTeam = team;
        binding.editTeamName.setText(team.getName());
        binding.editTeamCode.setText(team.getCode());
        if (team.getFlag() != null && !team.getFlag().isEmpty()) {
            binding.editTeamFlag.setText(team.getFlag());
        }
        
        // Select correct group
        String[] groups = Constants.GROUPS;
        for (int i = 0; i < groups.length; i++) {
            if (groups[i].equals(team.getGroup())) {
                binding.spinnerGroup.setSelection(i);
                break;
            }
        }
        
        binding.btnAddTeam.setText("Update Team");
    }
    
    @Override
    public void onTeamDelete(Team team) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Team")
                .setMessage("Are you sure you want to delete " + team.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    teamService.deleteTeam(team.getId());
                    showStatus("Team deleted");
                    clearForm();
                    loadTeams();
                })
                .setNegativeButton("Cancel", null)
                .show();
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
