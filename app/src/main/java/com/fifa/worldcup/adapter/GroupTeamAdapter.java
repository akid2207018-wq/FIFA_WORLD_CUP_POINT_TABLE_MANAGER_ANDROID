package com.fifa.worldcup.adapter;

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
 * RecyclerView Adapter for displaying teams in a group
 */
public class GroupTeamAdapter extends RecyclerView.Adapter<GroupTeamAdapter.GroupTeamViewHolder> {
    
    private List<Team> teams = new ArrayList<>();
    
    public void setTeams(List<Team> teams) {
        this.teams = teams != null ? teams : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public GroupTeamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_group_team, parent, false);
        return new GroupTeamViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull GroupTeamViewHolder holder, int position) {
        Team team = teams.get(position);
        holder.bind(team);
    }
    
    @Override
    public int getItemCount() {
        return teams.size();
    }
    
    class GroupTeamViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvFlag;
        private final TextView tvTeamName;
        private final TextView tvTeamCode;
        
        GroupTeamViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFlag = itemView.findViewById(R.id.tvFlag);
            tvTeamName = itemView.findViewById(R.id.tvTeamName);
            tvTeamCode = itemView.findViewById(R.id.tvTeamCode);
        }
        
        void bind(Team team) {
            if (team.getFlag() != null && !team.getFlag().isEmpty()) {
                tvFlag.setText(team.getFlag());
            } else {
                tvFlag.setText("🏳️");
            }
            tvTeamName.setText(team.getName());
            tvTeamCode.setText(team.getCode());
        }
    }
}
