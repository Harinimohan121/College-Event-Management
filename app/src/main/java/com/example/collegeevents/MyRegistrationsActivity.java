package com.example.collegeevents;

import android.os.Bundle;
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

// ... imports stay the same
public class MyRegistrationsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MyRegistrationsAdapter adapter;
    private User loggedInUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_registrations);

        recyclerView = findViewById(R.id.recyclerMyRegistrations);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // ✅ Get the full User object from Intent
        loggedInUser = (User) getIntent().getSerializableExtra("loggedInUser");

        if (loggedInUser == null) {
            Toast.makeText(this, "User not found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        fetchRegisteredEvents(loggedInUser.getId());
    }

    private void fetchRegisteredEvents(Long studentId) {
        ApiInterface apiService = ApiClient.getRetrofit().create(ApiInterface.class);
        apiService.getRegisteredEvents(studentId).enqueue(new Callback<List<Event>>() {
            @Override
            public void onResponse(Call<List<Event>> call, Response<List<Event>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Event> registeredEvents = response.body();
                    adapter = new MyRegistrationsAdapter(MyRegistrationsActivity.this, registeredEvents, loggedInUser.getId());
                    recyclerView.setAdapter(adapter);
                } else {
                    Toast.makeText(MyRegistrationsActivity.this, "No registered events found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Event>> call, Throwable t) {
                Toast.makeText(MyRegistrationsActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
