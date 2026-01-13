package com.fifa.worldcup.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.fifa.worldcup.R;
import com.fifa.worldcup.model.Match;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying matches
 */
public class MatchAdapter extends RecyclerView.Adapter<MatchAdapter.MatchViewHolder> {
    
    private List<Match> matches = new ArrayList<>();
    private final OnMatchClickListener listener;
    private int selectedPosition = -1;
    
    public interface OnMatchClickListener {
        void onMatchClick(Match match);
    }
    
    public MatchAdapter(OnMatchClickListener listener) {
        this.listener = listener;
    }
    
    public void setMatches(List<Match> matches) {
        this.matches = matches != null ? matches : new ArrayList<>();
        selectedPosition = -1;
        notifyDataSetChanged();
    }
    
    public void setSelectedPosition(int position) {
        int oldPosition = selectedPosition;
        selectedPosition = position;
        if (oldPosition >= 0) {
            notifyItemChanged(oldPosition);
        }
        if (position >= 0) {
            notifyItemChanged(position);
        }
    }

    public void setSelectedMatch(Match match) {
        if (match == null) {
            setSelectedPosition(-1);
            return;
        }
        for (int i = 0; i < matches.size(); i++) {
            if (matches.get(i).getId() == match.getId()) {
                setSelectedPosition(i);
                return;
            }
        }
        setSelectedPosition(-1);
    }
    
    @NonNull
    @Override
    public MatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_match, parent, false);
        return new MatchViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull MatchViewHolder holder, int position) {
        Match match = matches.get(position);
        holder.bind(match, position == selectedPosition);
    }
    
    @Override
    public int getItemCount() {
        return matches.size();
    }
    
    class MatchViewHolder extends RecyclerView.ViewHolder {
        private final CardView cardView;
        private final TextView tvMatchNumber;
        private final TextView tvTeam1;
        private final TextView tvTeam2;
        private final TextView tvScore;
        private final TextView tvGroup;
        private final TextView tvStatus;
        
        MatchViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardMatch);
            tvMatchNumber = itemView.findViewById(R.id.tvMatchNumber);
            tvTeam1 = itemView.findViewById(R.id.tvTeam1);
            tvTeam2 = itemView.findViewById(R.id.tvTeam2);
            tvScore = itemView.findViewById(R.id.tvScore);
            tvGroup = itemView.findViewById(R.id.tvGroup);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
        
        void bind(Match match, boolean isSelected) {
            tvMatchNumber.setText("Match #" + match.getMatchNumber());
            tvTeam1.setText(match.getTeam1Name());
            tvTeam2.setText(match.getTeam2Name());
            tvScore.setText(match.getScoreDisplay());
            
            if (match.getGroup() != null) {
                tvGroup.setText("Group " + match.getGroup());
                tvGroup.setVisibility(View.VISIBLE);
            } else {
                tvGroup.setText(match.getStage());
                tvGroup.setVisibility(View.VISIBLE);
            }
            
            if (match.isCompleted()) {
                tvStatus.setText("Completed");
                tvStatus.setTextColor(Color.parseColor("#28a745"));
            } else {
                tvStatus.setText("Pending");
                tvStatus.setTextColor(Color.parseColor("#dc3545"));
            }
            
            // Highlight selected item
            if (isSelected) {
                cardView.setCardBackgroundColor(Color.parseColor("#E3F2FD"));
            } else {
                cardView.setCardBackgroundColor(Color.WHITE);
            }
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        setSelectedPosition(position);
                        listener.onMatchClick(match);
                    }
                }
            });
        }
    }
}
