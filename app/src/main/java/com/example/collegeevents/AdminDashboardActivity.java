package com.example.collegeevents;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminDashboardActivity extends AppCompatActivity {

    private MaterialToolbar topAppBar;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        topAppBar = findViewById(R.id.topAppBar);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Default fragment
        loadFragment(new DashboardFragment());
        topAppBar.setTitle("Dashboard");

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_dashboard) {
                selectedFragment = new DashboardFragment();
                topAppBar.setTitle("Dashboard");
            } else if (itemId == R.id.nav_all_events) {
                selectedFragment = new AllEventsFragment();
                topAppBar.setTitle("All Events");
            } else if (itemId == R.id.nav_add_event) {
                startActivity(new Intent(AdminDashboardActivity.this, AddEventActivity.class));
                return true;
            } else if (itemId == R.id.nav_logout) {
                finishAffinity();
                startActivity(new Intent(AdminDashboardActivity.this, LoginActivity.class));
                return true;
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
            }

            return true;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
