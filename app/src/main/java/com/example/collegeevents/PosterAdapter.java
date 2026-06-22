package com.example.collegeevents;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.collegeevents.models.Event;

import java.util.List;

public class PosterAdapter extends RecyclerView.Adapter<PosterAdapter.PosterViewHolder> {

    private final Context ctx;
    private final List<Event> events;
    private final int placeholderResId;

    public PosterAdapter(Context ctx, List<Event> events, int placeholderResId) {
        this.ctx = ctx;
        this.events = events;
        this.placeholderResId = placeholderResId;
    }

    @NonNull
    @Override
    public PosterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_event_poster, parent, false);
        return new PosterViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PosterViewHolder holder, int position) {
        Event e = events.get(position);
        holder.title.setText(e.getTitle() != null ? e.getTitle() : "Event");

        String posterUrl = null;
        // If your Event model has a getPosterUrl(), use it. Otherwise posterUrl stays null.
        try {
            posterUrl = (String) e.getClass().getMethod("getPosterUrl").invoke(e);
        } catch (Exception ex) {
            // method not present or invocation failed — ignore
        }

        if (posterUrl != null && !posterUrl.isEmpty()) {
            Glide.with(ctx)
                    .load(posterUrl)
                    .centerCrop()
                    .placeholder(placeholderResId)
                    .into(holder.image);
        } else {
            // fallback to placeholder drawable
            Glide.with(ctx)
                    .load(placeholderResId)
                    .centerCrop()
                    .into(holder.image);
        }

        holder.itemView.setOnClickListener(v -> {
            // optional: open EventListActivity or EventDetailActivity with event id
        });
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class PosterViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title;

        PosterViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.imgPoster);
            title = itemView.findViewById(R.id.tvPosterTitle);
        }
    }
}
