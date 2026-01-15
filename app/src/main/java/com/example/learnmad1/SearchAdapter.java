package com.example.learnmad1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.ViewHolder> {

    private List<String> items;
    private OnItemClickListener listener;
    private boolean showHistoryIcon = false;

    public interface OnItemClickListener {
        void onItemClick(String query);
    }

    public SearchAdapter(List<String> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    // Optional: Constructor with icon type
    public SearchAdapter(List<String> items, OnItemClickListener listener, boolean showHistoryIcon) {
        this.items = items;
        this.listener = listener;
        this.showHistoryIcon = showHistoryIcon;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_search_suggestion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        String item = items.get(position);
        holder.tvText.setText(item);

        // Show/hide history icon based on type
        if (showHistoryIcon) {
            holder.iconHistory.setVisibility(View.VISIBLE);
            holder.iconSearch.setVisibility(View.GONE);
        } else {
            holder.iconHistory.setVisibility(View.GONE);
            holder.iconSearch.setVisibility(View.VISIBLE);
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvText;
        ImageView iconSearch, iconHistory;

        ViewHolder(View itemView) {
            super(itemView);
            tvText = itemView.findViewById(R.id.tvText);
            iconSearch = itemView.findViewById(R.id.iconSearch);
            iconHistory = itemView.findViewById(R.id.iconHistory);
        }
    }
}