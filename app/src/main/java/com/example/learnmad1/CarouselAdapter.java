package com.example.learnmad1;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CarouselAdapter extends RecyclerView.Adapter<CarouselAdapter.SlideViewHolder> {

    private List<SliderItem> slides;
    private OnSlideClickListener slideClickListener;

    // Interface for click events
    public interface OnSlideClickListener {
        void onSlideClick(int position, SliderItem slide);
        void onButtonClick(int position, SliderItem slide);
    }

    // Constructor
    public CarouselAdapter(List<SliderItem> slides) {
        this.slides = slides;
    }

    // Set click listener
    public void setOnSlideClickListener(OnSlideClickListener listener) {
        this.slideClickListener = listener;
    }

    @NonNull
    @Override
    public SlideViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_carousel_slide, parent, false);
        return new SlideViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SlideViewHolder holder, int position) {
        SliderItem slide = slides.get(position);

        // Set data - FIXED ALL METHOD CALLS
        holder.titleTextView.setText(slide.getTitle());
        holder.descriptionTextView.setText(slide.getDescription());
        holder.button.setText(slide.getButtonText());
        holder.button.setBackgroundColor(slide.getButtonColor());

        // Handle icon - with null check
        int iconRes = slide.getIconRes();
        if (iconRes != 0) {
            holder.icon.setImageResource(iconRes);
        } else {
            // Set a default icon or hide if not available
            // holder.icon.setVisibility(View.GONE);
            // OR set a default drawable
            // holder.icon.setImageResource(R.drawable.ic_default);
        }

        // Set click listeners
        if (slideClickListener != null) {
            holder.itemView.setOnClickListener(v -> {
                slideClickListener.onSlideClick(position, slide);
            });

            holder.button.setOnClickListener(v -> {
                slideClickListener.onButtonClick(position, slide);
            });
        }
    }

    @Override
    public int getItemCount() {
        return slides != null ? slides.size() : 0;
    }

    // Update method to refresh data
    public void updateData(List<SliderItem> newSlides) {
        this.slides = newSlides;
        notifyDataSetChanged();
    }

    // ViewHolder class
    static class SlideViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView;
        TextView descriptionTextView;
        Button button;
        ImageView icon;

        public SlideViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.slideTitle);
            descriptionTextView = itemView.findViewById(R.id.slideDescription);
            button = itemView.findViewById(R.id.slideButton);
            icon = itemView.findViewById(R.id.slideIcon);
        }
    }
}