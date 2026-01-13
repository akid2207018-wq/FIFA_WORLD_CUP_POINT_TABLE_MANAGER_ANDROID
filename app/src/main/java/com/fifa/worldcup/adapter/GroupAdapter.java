package com.fifa.worldcup.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fifa.worldcup.R;
import com.fifa.worldcup.model.Team;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter for displaying group cards with teams
 */
public class GroupAdapter extends RecyclerView.Adapter<GroupAdapter.GroupViewHolder> {

    private Map<String, List<Team>> groupMap = new HashMap<>();
    private List<String> groupNames = new ArrayList<>();

    public void setGroups(Map<String, List<Team>> groupMap) {
        this.groupMap = groupMap != null ? groupMap : new HashMap<>();
        this.groupNames = new ArrayList<>(this.groupMap.keySet());
        // Sort groups alphabetically
        this.groupNames.sort(String::compareTo);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GroupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_group_card, parent, false);
        return new GroupViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GroupViewHolder holder, int position) {
        String groupName = groupNames.get(position);
        List<Team> teams = groupMap.get(groupName);
        holder.bind(groupName, teams);
    }

    @Override
    public int getItemCount() {
        return groupNames.size();
    }

    static class GroupViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvGroupName;
        private final TextView tvTeamCount;
        private final RecyclerView recyclerViewTeams;

        GroupViewHolder(@NonNull View itemView) {
            super(itemView);
            tvGroupName = itemView.findViewById(R.id.tvGroupName);
            tvTeamCount = itemView.findViewById(R.id.tvTeamCount);
            recyclerViewTeams = itemView.findViewById(R.id.recyclerViewTeams);
        }

        void bind(String groupName, List<Team> teams) {
            tvGroupName.setText("Group " + groupName);
            
            int teamCount = teams != null ? teams.size() : 0;
            tvTeamCount.setText(teamCount + "/4 teams");
            
            // Setup nested RecyclerView
            GroupTeamAdapter teamAdapter = new GroupTeamAdapter();
            recyclerViewTeams.setLayoutManager(new LinearLayoutManager(itemView.getContext()));
            recyclerViewTeams.setAdapter(teamAdapter);
            teamAdapter.setTeams(teams != null ? teams : new ArrayList<>());
        }
    }
}
