package com.fifa.worldcup.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fifa.worldcup.R;
import com.fifa.worldcup.model.Team;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying teams
 */
public class TeamAdapter extends RecyclerView.Adapter<TeamAdapter.TeamViewHolder> {
    
    private List<Team> teams = new ArrayList<>();
    private final OnTeamClickListener listener;
    
    public interface OnTeamClickListener {
        void onTeamEdit(Team team);
        void onTeamDelete(Team team);
    }
    
    public TeamAdapter(OnTeamClickListener listener) {
        this.listener = listener;
    }
    
    public void setTeams(List<Team> teams) {
        this.teams = teams != null ? teams : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public TeamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_team, parent, false);
        return new TeamViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull TeamViewHolder holder, int position) {
        Team team = teams.get(position);
        holder.bind(team);
    }
    
    @Override
    public int getItemCount() {
        return teams.size();
    }
    
    class TeamViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTeamName;
        private final TextView tvTeamCode;
        private final TextView tvTeamGroup;
        private final ImageButton btnEdit;
        private final ImageButton btnDelete;
        
        TeamViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTeamName = itemView.findViewById(R.id.tvTeamName);
            tvTeamCode = itemView.findViewById(R.id.tvTeamCode);
            tvTeamGroup = itemView.findViewById(R.id.tvTeamGroup);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
        
        void bind(Team team) {
            tvTeamName.setText(team.getName());
            tvTeamCode.setText(team.getCode());
            tvTeamGroup.setText("Group " + team.getGroup());
            
            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTeamEdit(team);
                }
            });
            
            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onTeamDelete(team);
                }
            });
        }
    }
}
