package com.example.collegeevents;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.collegeevents.models.User;
import com.example.collegeevents.network.ApiClient;
import com.example.collegeevents.network.ApiInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText emailEditText, passwordEditText;
    private Button loginButton;
    private TextView registerLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        registerLink = findViewById(R.id.registerLink);

        registerLink.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class))
        );

        loginButton.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiInterface apiService = ApiClient.getRetrofit().create(ApiInterface.class);
        User user = new User(email, password);

        Call<User> call = apiService.loginUser(user);
        call.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User loggedInUser = response.body();
                    Toast.makeText(LoginActivity.this,
                            "Login Successful: " + loggedInUser.getEmail(),
                            Toast.LENGTH_SHORT).show();

                    getSharedPreferences("user_prefs", MODE_PRIVATE)
                            .edit()
                            .putLong("userId", loggedInUser.getId())
                            .putString("name", loggedInUser.getName())
                            .putString("email", loggedInUser.getEmail())
                            .putString("role", loggedInUser.getRole())
                            .apply();

                    // ✅ Redirect based on role
                    if ("admin".equalsIgnoreCase(loggedInUser.getRole())) {
                        Intent adminIntent = new Intent(LoginActivity.this, AdminDashboardActivity.class);
                        adminIntent.putExtra("loggedInUser", loggedInUser);
                        startActivity(adminIntent);
                    } else {
                        // ✅ Send student to StudentMainActivity (with bottom nav + dashboard)
                        Intent studentIntent = new Intent(LoginActivity.this, StudentMainActivity.class);
                        studentIntent.putExtra("loggedInUser", loggedInUser);
                        startActivity(studentIntent);
                    }

                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Login Failed. Invalid credentials.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(LoginActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
