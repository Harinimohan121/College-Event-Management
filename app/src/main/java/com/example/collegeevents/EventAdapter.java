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
import com.example.collegeevents.models.EventRegistration;
import com.example.collegeevents.network.ApiClient;
import com.example.collegeevents.network.ApiInterface;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private Context context;
    private List<Event> events;
    private Long userId;
    private String userRole;

    public EventAdapter(Context context, List<Event> events, Long userId, String userRole) {
        this.context = context;
        this.events = events;
        this.userId = userId;
        this.userRole = userRole;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = events.get(position);

        holder.title.setText(event.getTitle());
        holder.date.setText("Date: " + event.getDate());
        holder.location.setText("Venue: " + event.getLocation());

        if ("STUDENT".equalsIgnoreCase(userRole)) {
            holder.registerButton.setVisibility(View.VISIBLE);
            checkAlreadyRegistered(event.getId(), holder.registerButton); // ✅ Disable if already registered

            holder.registerButton.setOnClickListener(v -> {
                registerWithValidation(event.getId(), holder.registerButton);
            });
        } else {
            holder.registerButton.setVisibility(View.GONE);
        }

    }

    private void checkAlreadyRegistered(Long eventId, Button btn) {
        ApiInterface apiService = ApiClient.getRetrofit().create(ApiInterface.class);

        apiService.hasRegistered(userId, eventId).enqueue(new Callback<Boolean>() {
            @Override
            public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                if (response.isSuccessful() && Boolean.TRUE.equals(response.body())) {
                    btn.setText("Already Registered");
                    btn.setEnabled(false); // ✅ Button disabled if already registered
                }
            }

            @Override
            public void onFailure(Call<Boolean> call, Throwable t) {
                // do nothing
            }
        });
    }

    private void registerWithValidation(Long eventId, Button btn) {
        ApiInterface apiService = ApiClient.getRetrofit().create(ApiInterface.class);

        apiService.hasRegistered(userId, eventId).enqueue(new Callback<Boolean>() {
            @Override
            public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                if (response.isSuccessful() && Boolean.TRUE.equals(response.body())) {
                    Toast.makeText(context, "You already registered for this event!", Toast.LENGTH_SHORT).show();
                    btn.setText("Already Registered");
                    btn.setEnabled(false);
                } else {
                    // 👇 Call actual register API
                    registerForEvent(eventId, btn);
                }
            }

            @Override
            public void onFailure(Call<Boolean> call, Throwable t) {
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


    @Override
    public int getItemCount() {
        return events.size();
    }

    private void registerForEvent(Long eventId, Button btn) {
        ApiInterface apiService = ApiClient.getRetrofit().create(ApiInterface.class);
        apiService.registerForEvent(userId, eventId).enqueue(new Callback<EventRegistration>() {
            @Override
            public void onResponse(Call<EventRegistration> call, Response<EventRegistration> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(context, "Registered successfully!", Toast.LENGTH_SHORT).show();
                    btn.setText("Already Registered");   // ✅ Add this
                    btn.setEnabled(false);
                } else {
                    Toast.makeText(context, "Failed to register", Toast.LENGTH_SHORT).show();
                    btn.setEnabled(true);
                }
            }

            @Override
            public void onFailure(Call<EventRegistration> call, Throwable t) {
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                btn.setEnabled(true);
            }
        });
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView title, date, location;
        Button registerButton;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvEventName);
            date = itemView.findViewById(R.id.tvEventDate);
            location = itemView.findViewById(R.id.tvEventVenue);
            registerButton = itemView.findViewById(R.id.btnRegister);
        }
    }
}
