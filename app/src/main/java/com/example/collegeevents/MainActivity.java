package com.example.collegeevents;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.collegeevents.models.Event;
import com.example.collegeevents.models.User;
import com.example.collegeevents.network.ApiClient;
import com.example.collegeevents.network.ApiInterface;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private Button addEventButton;
    private RecyclerView eventsRecyclerView;
    private EventAdapter eventAdapter;
    private List<Event> eventsList = new ArrayList<>();

    private Long userId;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        addEventButton = findViewById(R.id.addEventButton);
        eventsRecyclerView = findViewById(R.id.eventsRecyclerView);

        // Get user data from intent
        Intent intent = getIntent();
        userId = intent.getLongExtra("user_id", -1);
        userRole = intent.getStringExtra("user_role");

        // Setup RecyclerView
        eventAdapter = new EventAdapter(this, eventsList, userId, userRole);
        eventsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        eventsRecyclerView.setAdapter(eventAdapter);

        // Admin: show Add Event button
        if ("ADMIN".equalsIgnoreCase(userRole)) {
            addEventButton.setVisibility(Button.VISIBLE);
            addEventButton.setOnClickListener(v -> {
                Intent addIntent = new Intent(MainActivity.this, AddEventActivity.class);
                startActivityForResult(addIntent, 101);
            });
        } else {
            addEventButton.setVisibility(Button.GONE);
        }

        loadEvents();
    }

    // Refresh list after adding an event
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101 && resultCode == RESULT_OK) {
            loadEvents();
        }
    }

    private void loadEvents() {
        ApiInterface apiService = ApiClient.getRetrofit().create(ApiInterface.class);
        apiService.getAllEvents().enqueue(new Callback<List<Event>>() {
            @Override
            public void onResponse(Call<List<Event>> call, Response<List<Event>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    eventsList.clear();
                    eventsList.addAll(response.body());
                    eventAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(MainActivity.this, "Failed to load events", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Event>> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
