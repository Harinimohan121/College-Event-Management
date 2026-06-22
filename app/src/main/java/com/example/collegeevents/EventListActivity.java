package com.example.collegeevents;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.collegeevents.models.Event;
import com.example.collegeevents.models.User;
import com.example.collegeevents.network.ApiClient;
import com.example.collegeevents.network.ApiInterface;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EventListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private Button addEventButton, myRegistrationsButton;
    private EventAdapter eventAdapter;

    private User loggedInUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_list);

        recyclerView = findViewById(R.id.recyclerEvents);
        addEventButton = findViewById(R.id.addEventButton);
        myRegistrationsButton = findViewById(R.id.myRegistrationsButton);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // ✅ Get the logged-in user object from Intent
        loggedInUser = (User) getIntent().getSerializableExtra("loggedInUser");

        if (loggedInUser == null) {
            Toast.makeText(this, "User data not found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ✅ Normalize role safely
        String role = loggedInUser.getRole();
        if (role != null && role.equalsIgnoreCase("ADMIN")) {

            addEventButton.setVisibility(View.VISIBLE);
            myRegistrationsButton.setVisibility(View.GONE);

            // ✅ Keep the Add Event click only inside ADMIN block
            addEventButton.setOnClickListener(v -> {
                Intent intent = new Intent(EventListActivity.this, AddEventActivity.class);
                intent.putExtra("loggedInUser", loggedInUser);
                startActivity(intent);
            });

        } else { // Student or any other role

            // ✅ Hide Add Event Button for students
            addEventButton.setVisibility(View.GONE);

            // ✅ Show My Registrations button for students
            myRegistrationsButton.setVisibility(View.VISIBLE);

            myRegistrationsButton.setOnClickListener(v -> {
                Intent intent = new Intent(EventListActivity.this, MyRegistrationsActivity.class);
                intent.putExtra("loggedInUser", loggedInUser);
                startActivity(intent);
            });
        }


        // ✅ Fetch events list
        fetchEvents();
    }

    private void fetchEvents() {
        ApiInterface apiService = ApiClient.getRetrofit().create(ApiInterface.class);
        apiService.getAllEvents().enqueue(new Callback<List<Event>>() {
            @Override
            public void onResponse(Call<List<Event>> call, Response<List<Event>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Event> events = response.body();
                    eventAdapter = new EventAdapter(
                            EventListActivity.this,
                            events,
                            loggedInUser.getId(),
                            loggedInUser.getRole()
                    );
                    recyclerView.setAdapter(eventAdapter);
                } else {
                    Toast.makeText(EventListActivity.this, "Failed to load events", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Event>> call, Throwable t) {
                Toast.makeText(EventListActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
