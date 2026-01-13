package com.fifa.worldcup.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fifa.worldcup.R;
import com.fifa.worldcup.model.Match;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying match history
 */
public class MatchHistoryAdapter extends RecyclerView.Adapter<MatchHistoryAdapter.MatchViewHolder> {

    private List<Match> matches = new ArrayList<>();

    public void setMatches(List<Match> matches) {
        this.matches = matches != null ? matches : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_match_history, parent, false);
        return new MatchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MatchViewHolder holder, int position) {
        Match match = matches.get(position);
        holder.bind(match);
    }

    @Override
    public int getItemCount() {
        return matches.size();
    }

    static class MatchViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTeam1Name;
        private final TextView tvTeam2Name;
        private final TextView tvScore;
        private final TextView tvPenalties;
        private final TextView tvMatchInfo;
        private final TextView tvStatus;
        private final View cardView;

        MatchViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTeam1Name = itemView.findViewById(R.id.tvTeam1Name);
            tvTeam2Name = itemView.findViewById(R.id.tvTeam2Name);
            tvScore = itemView.findViewById(R.id.tvScore);
            tvPenalties = itemView.findViewById(R.id.tvPenalties);
            tvMatchInfo = itemView.findViewById(R.id.tvMatchInfo);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            cardView = itemView.findViewById(R.id.cardMatch);
        }

        void bind(Match match) {
            tvTeam1Name.setText(match.getTeam1Name());
            tvTeam2Name.setText(match.getTeam2Name());

            // Set score
            if (match.isCompleted()) {
                tvScore.setText(match.getTeam1Score() + " - " + match.getTeam2Score());
                tvStatus.setText("COMPLETED");
                tvStatus.setBackgroundResource(R.drawable.badge_background);
                
                // Show penalties if applicable
                if (match.getTeam1PenaltyScore() != null && match.getTeam2PenaltyScore() != null) {
                    tvPenalties.setVisibility(View.VISIBLE);
                    tvPenalties.setText("PEN: " + match.getTeam1PenaltyScore() + " - " + match.getTeam2PenaltyScore());
                } else {
                    tvPenalties.setVisibility(View.GONE);
                }
            } else {
                tvScore.setText("vs");
                tvStatus.setText("SCHEDULED");
                tvStatus.setBackgroundResource(R.drawable.badge_primary_background);
                if (tvPenalties != null) {
                    tvPenalties.setVisibility(View.GONE);
                }
            }

            // Set match info (group or stage)
            if (match.isGroupMatch()) {
                tvMatchInfo.setText("Group " + match.getGroup());
            } else {
                tvMatchInfo.setText(match.getStage());
            }
        }
    }
}
