package com.example.collegeevents;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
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

public class MyRegistrationsFragment extends Fragment {

    private final User loggedInUser;
    private RecyclerView recyclerView;

    public MyRegistrationsFragment(User user) {
        this.loggedInUser = user;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.activity_my_registrations, container, false);
        recyclerView = v.findViewById(R.id.recyclerMyRegistrations);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        fetchRegisteredEvents();
        return v;
    }

    private void fetchRegisteredEvents() {
        ApiInterface apiService = ApiClient.getRetrofit().create(ApiInterface.class);
        apiService.getRegisteredEvents(loggedInUser.getId()).enqueue(new Callback<List<Event>>() {
            @Override
            public void onResponse(Call<List<Event>> call, Response<List<Event>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Event> registeredEvents = response.body();
                    MyRegistrationsAdapter adapter = new MyRegistrationsAdapter(
                            getContext(),
                            registeredEvents,
                            loggedInUser.getId()
                    );
                    recyclerView.setAdapter(adapter);
                } else {
                    Toast.makeText(getContext(), "No registered events found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Event>> call, Throwable t) {
                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
