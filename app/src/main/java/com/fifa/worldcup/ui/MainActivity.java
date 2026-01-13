package com.fifa.worldcup.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.fifa.worldcup.R;
import com.fifa.worldcup.databinding.ActivityMainBinding;

/**
 * Main Activity - Home screen with navigation to all features
 */
public class MainActivity extends AppCompatActivity {
    
    private ActivityMainBinding binding;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        // Team Registration
        binding.btnTeamRegistration.setOnClickListener(v -> {
            startActivity(new Intent(this, TeamRegistrationActivity.class));
        });
        
        // Group Formation
        binding.btnGroupFormation.setOnClickListener(v -> {
            startActivity(new Intent(this, GroupFormationActivity.class));
        });
        
        // Match Scheduling
        binding.btnMatchScheduling.setOnClickListener(v -> {
            startActivity(new Intent(this, MatchSchedulingActivity.class));
        });
        
        // Match Results
        binding.btnMatchResults.setOnClickListener(v -> {
            startActivity(new Intent(this, MatchResultsActivity.class));
        });
        
        // Points Table
        binding.btnPointsTable.setOnClickListener(v -> {
            startActivity(new Intent(this, PointsTableActivity.class));
        });
        
        // Match History
        binding.btnMatchHistory.setOnClickListener(v -> {
            startActivity(new Intent(this, MatchHistoryActivity.class));
        });
        
        // Knockout Bracket
        binding.btnKnockoutBracket.setOnClickListener(v -> {
            startActivity(new Intent(this, KnockoutBracketActivity.class));
        });
        
        // Exit / About
        binding.btnExit.setOnClickListener(v -> {
            showExitDialog();
        });
    }
    
    private void showExitDialog() {
        new AlertDialog.Builder(this)
                .setTitle("FIFA World Cup Manager")
                .setMessage("Do you want to exit the application?")
                .setPositiveButton("Exit", (dialog, which) -> {
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .setNeutralButton("About", (dialog, which) -> {
                    showAboutDialog();
                })
                .show();
    }
    
    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("About")
                .setMessage("FIFA World Cup Point Table Manager\n\n" +
                        "Version: 1.0\n\n" +
                        "A comprehensive mobile application for managing FIFA World Cup tournaments, " +
                        "including team registration, match scheduling, real-time points tracking, " +
                        "and knockout stage bracket management.\n\n" +
                        "Features:\n" +
                        "• Team Registration & Management\n" +
                        "• Group Stage Organization\n" +
                        "• Match Scheduling & Results\n" +
                        "• Real-time Points Table\n" +
                        "• FIFA-compliant Standings\n" +
                        "• Knockout Bracket System\n" +
                        "• JSON Import/Export")
                .setPositiveButton("OK", null)
                .show();
    }
    
    @Override
    public void onBackPressed() {
        showExitDialog();
    }
}
