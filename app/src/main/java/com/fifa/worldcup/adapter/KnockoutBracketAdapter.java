package com.fifa.worldcup.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.fifa.worldcup.R;
import com.fifa.worldcup.model.KnockoutMatch;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter for displaying knockout bracket with round headers
 */
public class KnockoutBracketAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_MATCH = 1;

    private List<Object> items = new ArrayList<>();
    private OnKnockoutMatchClickListener listener;
    private KnockoutMatch selectedMatch = null;

    public interface OnKnockoutMatchClickListener {
        void onKnockoutMatchClick(KnockoutMatch match);
    }

    public KnockoutBracketAdapter(OnKnockoutMatchClickListener listener) {
        this.listener = listener;
    }

    public void setSelectedMatch(KnockoutMatch match) {
        this.selectedMatch = match;
        notifyDataSetChanged();
    }

    public void setMatches(List<KnockoutMatch> matches) {
        items.clear();
        
        if (matches == null || matches.isEmpty()) {
            notifyDataSetChanged();
            return;
        }

        // Group matches by round
        Map<String, List<KnockoutMatch>> roundMap = new LinkedHashMap<>();
        String[] roundOrder = {"Round of 16", "Quarter Finals", "Semi Finals", "Third Place", "Final"};
        
        for (String round : roundOrder) {
            roundMap.put(round, new ArrayList<>());
        }

        for (KnockoutMatch match : matches) {
            String round = match.getRound();
            if (roundMap.containsKey(round)) {
                roundMap.get(round).add(match);
            }
        }

        // Build items list with headers and matches
        for (String round : roundOrder) {
            List<KnockoutMatch> roundMatches = roundMap.get(round);
            if (roundMatches != null && !roundMatches.isEmpty()) {
                items.add(round); // Header
                items.addAll(roundMatches); // Matches
            }
        }

        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof String ? VIEW_TYPE_HEADER : VIEW_TYPE_MATCH;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_bracket_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_knockout_match, parent, false);
            return new MatchViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            ((HeaderViewHolder) holder).bind((String) items.get(position));
        } else if (holder instanceof MatchViewHolder) {
            KnockoutMatch match = (KnockoutMatch) items.get(position);
            ((MatchViewHolder) holder).bind(match, listener);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvRoundName;

        HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoundName = itemView.findViewById(R.id.tvRoundName);
        }

        void bind(String roundName) {
            tvRoundName.setText(roundName);
            
            // Set background color based on round
            int colorRes;
            switch (roundName) {
                case "Round of 16":
                    colorRes = R.color.round_16;
                    break;
                case "Quarter Finals":
                    colorRes = R.color.quarter_finals;
                    break;
                case "Semi Finals":
                    colorRes = R.color.semi_finals;
                    break;
                case "Final":
                    colorRes = R.color.finals;
                    break;
                case "Third Place":
                    colorRes = R.color.third_place;
                    break;
                default:
                    colorRes = R.color.fifa_blue;
            }
            itemView.setBackgroundColor(ContextCompat.getColor(itemView.getContext(), colorRes));
        }
    }

    static class MatchViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTeam1Name;
        private final TextView tvTeam2Name;
        private final TextView tvTeam1Score;
        private final TextView tvTeam2Score;
        private final TextView tvPenalties;
        private final TextView tvWinner;
        private final View cardView;

        MatchViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTeam1Name = itemView.findViewById(R.id.tvTeam1);
            tvTeam2Name = itemView.findViewById(R.id.tvTeam2);
            tvTeam1Score = itemView.findViewById(R.id.tvScore1);
            tvTeam2Score = itemView.findViewById(R.id.tvScore2);
            tvPenalties = itemView.findViewById(R.id.tvPenalties);
            tvWinner = itemView.findViewById(R.id.tvWinner);
            cardView = itemView.findViewById(R.id.cardKnockout);
        }

        void bind(KnockoutMatch match, OnKnockoutMatchClickListener listener) {
            // Set team names
            tvTeam1Name.setText(match.getTeam1Name() != null ? match.getTeam1Name() : "TBD");
            tvTeam2Name.setText(match.getTeam2Name() != null ? match.getTeam2Name() : "TBD");

            // Set flags (removed as layout doesn't have flag TextViews)

            // Set scores
            if (match.isCompleted()) {
                tvTeam1Score.setText(String.valueOf(match.getTeam1Score()));
                tvTeam2Score.setText(String.valueOf(match.getTeam2Score()));

                // Show penalties if applicable
                if (match.getTeam1PenaltyScore() != null && match.getTeam2PenaltyScore() != null) {
                    tvPenalties.setVisibility(View.VISIBLE);
                    tvPenalties.setText("PEN: " + match.getTeam1PenaltyScore() + "-" + match.getTeam2PenaltyScore());
                } else {
                    tvPenalties.setVisibility(View.GONE);
                }

                // Show winner
                if (tvWinner != null) {
                    tvWinner.setVisibility(View.VISIBLE);
                    tvWinner.setText("Winner: " + match.getWinnerName());
                }
            } else {
                tvTeam1Score.setText("-");
                tvTeam2Score.setText("-");
                if (tvPenalties != null) tvPenalties.setVisibility(View.GONE);
                if (tvWinner != null) tvWinner.setVisibility(View.GONE);
            }

            // Click listener
            if (cardView != null && listener != null) {
                cardView.setOnClickListener(v -> listener.onKnockoutMatchClick(match));
            } else {
                itemView.setOnClickListener(v -> {
                    if (listener != null) listener.onKnockoutMatchClick(match);
                });
            }
        }
    }
}
