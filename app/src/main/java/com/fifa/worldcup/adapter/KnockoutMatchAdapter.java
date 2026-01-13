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
import com.fifa.worldcup.model.KnockoutMatch;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying knockout matches
 */
public class KnockoutMatchAdapter extends RecyclerView.Adapter<KnockoutMatchAdapter.KnockoutViewHolder> {
    
    private List<KnockoutMatch> matches = new ArrayList<>();
    private final OnKnockoutMatchClickListener listener;
    
    public interface OnKnockoutMatchClickListener {
        void onKnockoutMatchClick(KnockoutMatch match);
    }
    
    public KnockoutMatchAdapter(OnKnockoutMatchClickListener listener) {
        this.listener = listener;
    }
    
    public void setMatches(List<KnockoutMatch> matches) {
        this.matches = matches != null ? matches : new ArrayList<>();
        notifyDataSetChanged();
    }
    
    @NonNull
    @Override
    public KnockoutViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_knockout_match, parent, false);
        return new KnockoutViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull KnockoutViewHolder holder, int position) {
        KnockoutMatch match = matches.get(position);
        holder.bind(match);
    }
    
    @Override
    public int getItemCount() {
        return matches.size();
    }
    
    class KnockoutViewHolder extends RecyclerView.ViewHolder {
        private final CardView cardView;
        private final TextView tvRound;
        private final TextView tvMatchNumber;
        private final TextView tvTeam1;
        private final TextView tvTeam2;
        private final TextView tvScore1;
        private final TextView tvScore2;
        private final TextView tvWinner;
        private final TextView tvPenalties;
        
        KnockoutViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardKnockout);
            tvRound = itemView.findViewById(R.id.tvRound);
            tvMatchNumber = itemView.findViewById(R.id.tvMatchNumber);
            tvTeam1 = itemView.findViewById(R.id.tvTeam1);
            tvTeam2 = itemView.findViewById(R.id.tvTeam2);
            tvScore1 = itemView.findViewById(R.id.tvScore1);
            tvScore2 = itemView.findViewById(R.id.tvScore2);
            tvWinner = itemView.findViewById(R.id.tvWinner);
            tvPenalties = itemView.findViewById(R.id.tvPenalties);
        }
        
        void bind(KnockoutMatch match) {
            tvRound.setText(match.getRoundDisplayName());
            tvMatchNumber.setText("Match #" + match.getMatchNumber());
            tvTeam1.setText(match.getTeam1Name());
            tvTeam2.setText(match.getTeam2Name());
            
            if (match.isCompleted()) {
                tvScore1.setText(String.valueOf(match.getTeam1Score()));
                tvScore2.setText(String.valueOf(match.getTeam2Score()));
                
                // Highlight winner
                if (match.getWinnerName() != null) {
                    tvWinner.setText("Winner: " + match.getWinnerName());
                    tvWinner.setVisibility(View.VISIBLE);
                    
                    if (match.getWinnerName().equals(match.getTeam1Name())) {
                        tvTeam1.setTextColor(Color.parseColor("#2E7D32"));
                    } else {
                        tvTeam2.setTextColor(Color.parseColor("#2E7D32"));
                    }
                } else {
                    tvWinner.setVisibility(View.GONE);
                }
                
                // Show penalties if applicable
                if (match.getTeam1PenaltyScore() != null && match.getTeam2PenaltyScore() != null) {
                    tvPenalties.setText("Penalties: " + match.getTeam1PenaltyScore() + 
                            " - " + match.getTeam2PenaltyScore());
                    tvPenalties.setVisibility(View.VISIBLE);
                } else {
                    tvPenalties.setVisibility(View.GONE);
                }
                
                cardView.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
            } else {
                tvScore1.setText("-");
                tvScore2.setText("-");
                tvWinner.setVisibility(View.GONE);
                tvPenalties.setVisibility(View.GONE);
                tvTeam1.setTextColor(Color.parseColor("#333333"));
                tvTeam2.setTextColor(Color.parseColor("#333333"));
                cardView.setCardBackgroundColor(Color.WHITE);
            }
            
            itemView.setOnClickListener(v -> {
                if (listener != null && match.hasTeams()) {
                    listener.onKnockoutMatchClick(match);
                }
            });
        }
    }
}
