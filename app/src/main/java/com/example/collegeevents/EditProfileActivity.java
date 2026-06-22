package com.example.collegeevents;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.collegeevents.models.User;
import com.example.collegeevents.network.ApiClient;
import com.example.collegeevents.network.ApiInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {

    EditText etName, etEmail, etContact, etDepartment, etYear, etPassword;
    Button btnSave;
    SharedPreferences prefs;
    Long userId;
    ApiInterface api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etContact = findViewById(R.id.etContact);
        etDepartment = findViewById(R.id.etDepartment);
        etYear = findViewById(R.id.etYear);
        etPassword = findViewById(R.id.etPassword);
        btnSave = findViewById(R.id.btnSave);

        prefs = getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        api = ApiClient.getRetrofit().create(ApiInterface.class);

        userId = prefs.getLong("userId", -1);

        etName.setText(prefs.getString("name", ""));
        etEmail.setText(prefs.getString("email", ""));
        etEmail.setEnabled(false); // email not editable for safety

        btnSave.setOnClickListener(v -> updateProfile());
    }

    private void updateProfile() {
        String name = etName.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        User user = new User();
        user.setName(name);
        if (!password.isEmpty()) user.setPassword(password);

        api.updateUserProfile(userId, user).enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {

                    // update shared preferences
                    prefs.edit().putString("name", name).apply();

                    Toast.makeText(EditProfileActivity.this, "Profile Updated!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(EditProfileActivity.this, "Update failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(EditProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
