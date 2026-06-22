package com.example.collegeevents;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.collegeevents.models.Event;
import com.example.collegeevents.network.ApiClient;
import com.example.collegeevents.network.ApiInterface;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MyRegistrationsAdapter extends RecyclerView.Adapter<MyRegistrationsAdapter.ViewHolder> {

    private Context context;
    private List<Event> events;
    private Long userId;

    public MyRegistrationsAdapter(Context context, List<Event> events, Long userId) {
        this.context = context;
        this.events = events;
        this.userId = userId;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_my_registration, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Event event = events.get(position);
        holder.title.setText(event.getTitle());
        holder.date.setText("Date: " + event.getDate());
        holder.location.setText("Venue: " + event.getLocation());

        holder.cancelButton.setOnClickListener(v -> cancelRegistration(event.getId(), position));
    }

    private void cancelRegistration(Long eventId, int position) {
        ApiInterface apiService = ApiClient.getRetrofit().create(ApiInterface.class);
        apiService.cancelRegistration(userId, eventId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    events.remove(position);
                    notifyItemRemoved(position);
                    Toast.makeText(context, "Registration cancelled", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, "Failed to cancel registration", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, date, location;
        Button cancelButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvEventName);
            date = itemView.findViewById(R.id.tvEventDate);
            location = itemView.findViewById(R.id.tvEventVenue);
            cancelButton = itemView.findViewById(R.id.btnCancel);
        }
    }
}
