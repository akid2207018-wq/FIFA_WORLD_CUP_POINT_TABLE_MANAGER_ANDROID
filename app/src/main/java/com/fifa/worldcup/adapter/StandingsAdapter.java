package com.fifa.worldcup.adapter;

import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fifa.worldcup.R;
import com.fifa.worldcup.model.Team;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying standings table
 */
public class StandingsAdapter extends RecyclerView.Adapter<StandingsAdapter.StandingsViewHolder> {
    
    private List<Team> teams = new ArrayList<>();
    
    public void setTeams(List<Team> teams) {
        this.teams = teams != null ? teams : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public StandingsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_standings, parent, false);
        return new StandingsViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull StandingsViewHolder holder, int position) {
        Team team = teams.get(position);
        holder.bind(team, position + 1);
    }
    
    @Override
    public int getItemCount() {
        return teams.size();
    }
    
    class StandingsViewHolder extends RecyclerView.ViewHolder {
        private final View rowLayout;
        private final TextView tvPosition;
        private final TextView tvTeamName;
        private final TextView tvPlayed;
        private final TextView tvWon;
        private final TextView tvDrawn;
        private final TextView tvLost;
        private final TextView tvGF;
        private final TextView tvGA;
        private final TextView tvGD;
        private final TextView tvPoints;
        
        StandingsViewHolder(@NonNull View itemView) {
            super(itemView);
            rowLayout = itemView.findViewById(R.id.rowLayout);
            tvPosition = itemView.findViewById(R.id.tvPosition);
            tvTeamName = itemView.findViewById(R.id.tvTeamName);
            tvPlayed = itemView.findViewById(R.id.tvPlayed);
            tvWon = itemView.findViewById(R.id.tvWon);
            tvDrawn = itemView.findViewById(R.id.tvDrawn);
            tvLost = itemView.findViewById(R.id.tvLost);
            tvGF = itemView.findViewById(R.id.tvGF);
            tvGA = itemView.findViewById(R.id.tvGA);
            tvGD = itemView.findViewById(R.id.tvGD);
            tvPoints = itemView.findViewById(R.id.tvPoints);
        }
        
        void bind(Team team, int position) {
            tvPosition.setText(String.valueOf(position));
            tvTeamName.setText(team.getName());
            tvPlayed.setText(String.valueOf(team.getPlayed()));
            tvWon.setText(String.valueOf(team.getWon()));
            tvDrawn.setText(String.valueOf(team.getDrawn()));
            tvLost.setText(String.valueOf(team.getLost()));
            tvGF.setText(String.valueOf(team.getGoalsFor()));
            tvGA.setText(String.valueOf(team.getGoalsAgainst()));
            
            int gd = team.getGoalDifference();
            tvGD.setText(gd > 0 ? "+" + gd : String.valueOf(gd));
            
            tvPoints.setText(String.valueOf(team.getPoints()));
            tvPoints.setTypeface(null, Typeface.BOLD);
            
            // Highlight qualified teams (top 2)
            if (position <= 2) {
                rowLayout.setBackgroundColor(Color.parseColor("#E8F5E9"));
                tvPosition.setTextColor(Color.parseColor("#2E7D32"));
            } else {
                rowLayout.setBackgroundColor(Color.WHITE);
                tvPosition.setTextColor(Color.parseColor("#666666"));
            }
        }
    }
}
