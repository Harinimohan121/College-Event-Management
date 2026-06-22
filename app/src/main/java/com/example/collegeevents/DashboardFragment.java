package com.example.collegeevents;

import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.CompositePageTransformer;
import androidx.viewpager2.widget.MarginPageTransformer;
import androidx.viewpager2.widget.ViewPager2;

import com.example.collegeevents.models.Event;
import com.example.collegeevents.models.EventRegistration;
import com.example.collegeevents.network.ApiClient;
import com.example.collegeevents.network.ApiInterface;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardFragment extends Fragment {

    private TextView tvTotalEvents, tvUpcomingEvents, tvTotalParticipants;
    private ViewPager2 viewPagerPosters;
    private PosterAdapter posterAdapter;
    private List<Event> posterEvents = new ArrayList<>();
    private ApiInterface apiInterface;

    // auto-slide
    private Timer sliderTimer;
    private final Handler sliderHandler = new Handler();

    public DashboardFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_dashboard, container, false);

        tvTotalEvents = root.findViewById(R.id.tv_total_events);
        tvUpcomingEvents = root.findViewById(R.id.tv_upcoming_events);
        tvTotalParticipants = root.findViewById(R.id.tv_total_participants);
        viewPagerPosters = root.findViewById(R.id.viewPagerPosters);

        // ViewPager2 styling (peek + scale)
        viewPagerPosters.setClipToPadding(false);
        viewPagerPosters.setClipChildren(false);
        viewPagerPosters.setOffscreenPageLimit(3);
        if (viewPagerPosters.getChildCount() > 0) {
            viewPagerPosters.getChildAt(0).setOverScrollMode(RecyclerView.OVER_SCROLL_NEVER);
        }

        CompositePageTransformer transformer = new CompositePageTransformer();
        transformer.addTransformer(new MarginPageTransformer(24));
        transformer.addTransformer((page, position) -> {
            float r = 1 - Math.abs(position);
            page.setScaleY(0.85f + r * 0.15f);
        });
        viewPagerPosters.setPageTransformer(transformer);

        // Adapter
        int placeholder = R.drawable.poster_placeholder;
        posterAdapter = new PosterAdapter(requireContext(), posterEvents, placeholder);
        viewPagerPosters.setAdapter(posterAdapter);

        apiInterface = ApiClient.getRetrofit().create(ApiInterface.class);

        // Load stats & posters
        fetchDashboardStats();
        loadPostersFromBackend(root); // ✅ FIXED: pass the inflated root view

        // Stop auto-scroll when user manually swipes
        viewPagerPosters.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                restartAutoScroll();
            }
        });

        return root;
    }

    private void fetchDashboardStats() {
        fetchTotalEvents();
        fetchUpcomingEvents();
        fetchTotalParticipants();
    }

    private void fetchTotalEvents() {
        apiInterface.getAllEvents().enqueue(new Callback<List<Event>>() {
            @Override
            public void onResponse(Call<List<Event>> call, Response<List<Event>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    tvTotalEvents.setText(String.valueOf(response.body().size()));
                } else tvTotalEvents.setText("0");
            }

            @Override
            public void onFailure(Call<List<Event>> call, Throwable t) {
                Toast.makeText(getContext(), "Failed to load total events", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchUpcomingEvents() {
        apiInterface.getAllEvents().enqueue(new Callback<List<Event>>() {
            @Override
            public void onResponse(Call<List<Event>> call, Response<List<Event>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    int count = 0;
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    Date today = Calendar.getInstance().getTime();

                    for (Event e : response.body()) {
                        try {
                            String dateStr = null;
                            try {
                                dateStr = (String) e.getClass().getMethod("getDate").invoke(e);
                            } catch (Exception ex) {
                                try {
                                    dateStr = (String) e.getClass().getMethod("getEventDate").invoke(e);
                                } catch (Exception ex2) { /* no date available */ }
                            }

                            if (dateStr != null && !dateStr.isEmpty()) {
                                Date eventDate = sdf.parse(dateStr);
                                if (eventDate != null && eventDate.after(today)) count++;
                            }
                        } catch (Exception ex) { ex.printStackTrace(); }
                    }
                    tvUpcomingEvents.setText(String.valueOf(count));
                } else tvUpcomingEvents.setText("0");
            }

            @Override
            public void onFailure(Call<List<Event>> call, Throwable t) {
                Toast.makeText(getContext(), "Failed to load upcoming events", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchTotalParticipants() {
        apiInterface.getAllRegistrations().enqueue(new Callback<List<EventRegistration>>() {
            @Override
            public void onResponse(Call<List<EventRegistration>> call, Response<List<EventRegistration>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    tvTotalParticipants.setText(String.valueOf(response.body().size()));
                } else tvTotalParticipants.setText("0");
            }

            @Override
            public void onFailure(Call<List<EventRegistration>> call, Throwable t) {
                Toast.makeText(getContext(), "Failed to load participants", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ✅ Fixed function
    private void loadPostersFromBackend(View rootView) {
        List<Event> sampleEvents = new ArrayList<>();
        sampleEvents.add(new Event("Cultural Fest 2024",
                "https://images.unsplash.com/photo-1507525428034-b723cf961d3e"));
        sampleEvents.add(new Event("Women's Day Celebration",
                "https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e"));
        sampleEvents.add(new Event("Pongal Festival",
                "https://images.unsplash.com/photo-1608848461952-0a82d8751650"));
        sampleEvents.add(new Event("Tech Symposium",
                "https://images.unsplash.com/photo-1522071820081-009f0129c71c"));
        sampleEvents.add(new Event("Music Night",
                "https://images.unsplash.com/photo-1511379938547-c1f69419868d"));


        PosterAdapter adapter = new PosterAdapter(requireContext(), sampleEvents, R.drawable.poster_placeholder);
        ViewPager2 viewPager = rootView.findViewById(R.id.viewPagerPosters); // ✅ fixed
        viewPager.setAdapter(adapter);

        // Auto-scroll
        viewPager.postDelayed(new Runnable() {
            int currentPage = 0;
            @Override
            public void run() {
                if (adapter.getItemCount() > 0) {
                    currentPage = (currentPage + 1) % adapter.getItemCount();
                    viewPager.setCurrentItem(currentPage, true);
                    viewPager.postDelayed(this, 3000);
                }
            }
        }, 3000);
    }

    // Auto-scroll helpers
    private void startAutoScroll() {
        stopAutoScroll();
        sliderTimer = new Timer();
        sliderTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (getActivity() == null) return;
                requireActivity().runOnUiThread(() -> {
                    int count = posterAdapter.getItemCount();
                    if (count == 0) return;
                    int next = (viewPagerPosters.getCurrentItem() + 1) % count;
                    viewPagerPosters.setCurrentItem(next, true);
                });
            }
        }, 4000, 4000);
    }

    private void stopAutoScroll() {
        if (sliderTimer != null) {
            sliderTimer.cancel();
            sliderTimer = null;
        }
    }

    private void restartAutoScroll() {
        stopAutoScroll();
        if (posterAdapter.getItemCount() > 1) startAutoScroll();
    }

    @Override
    public void onPause() {
        stopAutoScroll();
        super.onPause();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (posterAdapter != null && posterAdapter.getItemCount() > 1) startAutoScroll();
    }
}
