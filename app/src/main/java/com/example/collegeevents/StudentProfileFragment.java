package com.example.collegeevents;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.collegeevents.models.User;
import com.example.collegeevents.network.ApiClient;
import com.example.collegeevents.network.ApiInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StudentProfileFragment extends Fragment {

    private TextView tvName, tvEmail, tvRole;
    private ImageView imgProfile;
    private Button btnLogout, btnEditProfile;

    private ApiInterface apiInterface;
    private SharedPreferences prefs;
    private Long userId;

    public StudentProfileFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_student_profile, container, false);

        // UI references
        tvName = root.findViewById(R.id.tvName);
        tvEmail = root.findViewById(R.id.tvEmail);
        tvRole = root.findViewById(R.id.tvRole);
        imgProfile = root.findViewById(R.id.profile_image);
        btnLogout = root.findViewById(R.id.btnLogout);
        btnEditProfile = root.findViewById(R.id.btnEditProfile);

        // Init
        prefs = requireContext().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        apiInterface = ApiClient.getRetrofit().create(ApiInterface.class);
        userId = prefs.getLong("userId", -1);

        // Load from cache first (instantly updates UI)
        loadFromSharedPref();

        // Then load fresh from server (updates UI when fetched)
        loadFromServer();

        // --- Logout ---
        btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            Intent i = new Intent(requireContext(), LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        });

        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), EditProfileActivity.class);
            startActivity(intent);
        });


        return root;
    }

    private void loadFromSharedPref() {
        tvName.setText(prefs.getString("name", "Your Name"));
        tvEmail.setText(prefs.getString("email", "Your Email"));
        tvRole.setText("Role: " + prefs.getString("role", "STUDENT"));
    }

    private void loadFromServer() {
        if (userId == -1) return;

        apiInterface.getUserById(userId).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();

                    tvName.setText(user.getName());
                    tvEmail.setText(user.getEmail());
                    tvRole.setText("Role: " + user.getRole());

                    // ✅ Save to SharedPreferences for persistence
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("name", user.getName());
                    editor.putString("email", user.getEmail());
                    editor.putString("role", user.getRole());
                    editor.apply();

                } else {
                    Toast.makeText(getContext(), "Failed to refresh profile", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(getContext(), "Network Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditProfileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.activity_edit_profile, null);

        EditText etName = dialogView.findViewById(R.id.etName);
        EditText etEmail = dialogView.findViewById(R.id.etEmail);
        EditText etPassword = dialogView.findViewById(R.id.etPassword);

        etName.setText(tvName.getText());
        etEmail.setText(tvEmail.getText());

        builder.setView(dialogView);
        builder.setTitle("Edit Profile");

        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            User updatedUser = new User();
            updatedUser.setName(name);
            updatedUser.setEmail(email);
            if (!password.isEmpty()) updatedUser.setPassword(password);
            updatedUser.setRole("STUDENT");

            updateProfile(updatedUser);
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void updateProfile(User updatedUser) {
        apiInterface.updateUserProfile(userId, updatedUser).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {

                    User user = response.body();
                    tvName.setText(user.getName());
                    tvEmail.setText(user.getEmail());

                    // ✅ Update SharedPreferences so it persists
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("name", user.getName());
                    editor.putString("email", user.getEmail());
                    editor.apply();

                    Toast.makeText(getContext(), "Profile updated!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getContext(), "Failed to update profile", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(getContext(), "Error updating", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
