package com.peernotesexchange.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.peernotesexchange.R;
import com.peernotesexchange.database.DatabaseHelper;
import com.peernotesexchange.database.SessionManager;
import com.peernotesexchange.databinding.ActivitySignupBinding;
import com.peernotesexchange.models.User;

public class SignupActivity extends AppCompatActivity {

    private ActivitySignupBinding binding;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        dbHelper = DatabaseHelper.getInstance(this);
        sessionManager = new SessionManager(this);

        binding.btnSignup.setOnClickListener(v -> attemptSignup());

        binding.tvLogin.setOnClickListener(v -> {
            startActivity(new Intent(SignupActivity.this, LoginActivity.class));
            finish();
        });

        binding.ivBack.setOnClickListener(v -> onBackPressed());
    }

    private void attemptSignup() {
        String fullName = binding.etFullName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();

        binding.tilFullName.setError(null);
        binding.tilEmail.setError(null);
        binding.tilPassword.setError(null);
        binding.tilConfirmPassword.setError(null);

        if (TextUtils.isEmpty(fullName)) {
            binding.tilFullName.setError("Full name is required");
            return;
        }
        if (fullName.length() < 3) {
            binding.tilFullName.setError("Name must be at least 3 characters");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            binding.tilEmail.setError("Email is required");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.setError("Enter a valid email");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            binding.tilPassword.setError("Password is required");
            return;
        }
        if (password.length() < 6) {
            binding.tilPassword.setError("Password must be at least 6 characters");
            return;
        }
        if (TextUtils.isEmpty(confirmPassword)) {
            binding.tilConfirmPassword.setError("Please confirm your password");
            return;
        }
        if (!password.equals(confirmPassword)) {
            binding.tilConfirmPassword.setError("Passwords do not match");
            return;
        }

        if (dbHelper.isEmailExists(email)) {
            binding.tilEmail.setError("Email already registered");
            return;
        }

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSignup.setEnabled(false);

        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            boolean success = dbHelper.registerUser(fullName, email, password);
            binding.progressBar.setVisibility(View.GONE);
            binding.btnSignup.setEnabled(true);

            if (success) {
                User user = dbHelper.loginUser(email, password);
                if (user != null) {
                    sessionManager.createLoginSession(user.getId(), user.getFullName(), user.getEmail());
                    Intent intent = new Intent(SignupActivity.this, HomeActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }
            } else {
                Snackbar.make(binding.getRoot(), "Registration failed. Please try again.",
                        Snackbar.LENGTH_LONG)
                        .setBackgroundTint(getColor(R.color.error_red))
                        .show();
            }
        }, 800);
    }
}
