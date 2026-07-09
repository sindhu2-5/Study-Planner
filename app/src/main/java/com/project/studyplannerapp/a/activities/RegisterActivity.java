package com.project.studyplannerapp.a.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.project.studyplannerapp.R;
import com.project.studyplannerapp.a.api.ApiService;
import com.project.studyplannerapp.a.api.RetrofitClient;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    ApiService apiService;

    EditText nameEditText, usernameEditText, emailEditText, passwordEditText;
    Button registerBtn;
    TextView loginText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        nameEditText = findViewById(R.id.nameEditText);
        usernameEditText = findViewById(R.id.usernameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        registerBtn = findViewById(R.id.registerBtn);
        loginText = findViewById(R.id.loginText);

        passwordEditText.setOnTouchListener((v, event) -> {
            final int DRAWABLE_RIGHT = 2;

            if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                if (event.getRawX() >= (passwordEditText.getRight()
                        - passwordEditText.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width())) {

                    if (passwordEditText.getTransformationMethod() != null) {
                        passwordEditText.setTransformationMethod(null);
                    } else {
                        passwordEditText.setTransformationMethod(
                                android.text.method.PasswordTransformationMethod.getInstance());
                    }
                    passwordEditText.setSelection(passwordEditText.getText().length());
                    return true;
                }
            }
            return false;
        });
        apiService = RetrofitClient.getClient().create(ApiService.class);

        emailEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String email = s.toString().trim();

                if (email.isEmpty()) {
                    emailEditText.setError("Enter email");
                } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    emailEditText.setError("Invalid email format");
                } else {
                    emailEditText.setError(null);
                }
            }
        });

        passwordEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String password = s.toString();

                if (password.length() < 6) {
                    passwordEditText.setError("Minimum 6 characters");
                } else if (!password.matches(".*[A-Z].*")) {
                    passwordEditText.setError("Add 1 uppercase letter");
                } else if (!password.matches(".*[a-z].*")) {
                    passwordEditText.setError("Add 1 lowercase letter");
                } else if (!password.matches(".*[@#$%^&+=!].*")) {
                    passwordEditText.setError("Add 1 special character");
                } else {
                    passwordEditText.setError(null);
                }
            }
        });


        registerBtn.setOnClickListener(v -> {

            String name = nameEditText.getText().toString().trim();
            String username = usernameEditText.getText().toString().trim();
            String email = emailEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            if (!validateInputs(name, username, email, password)) return;

            registerBtn.setEnabled(false);

            Call<ResponseBody> call = apiService.register(name, username, email, password);

            call.enqueue(new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {

                    registerBtn.setEnabled(true);

                    if (response.isSuccessful()) {
                        Toast.makeText(RegisterActivity.this, "Registered Successfully!", Toast.LENGTH_SHORT).show();

                        startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                        finish();
                    } else {
                        Toast.makeText(RegisterActivity.this, "Registration failed", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {

                    registerBtn.setEnabled(true);
                    Toast.makeText(RegisterActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        // ✅ Login redirect
        loginText.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, MainActivity.class));
            finish();
        });
    }

    private boolean validateInputs(String name, String username, String email, String password) {

        if (name.isEmpty()) {
            nameEditText.setError("Enter name");
            return false;
        }

        if (username.isEmpty()) {
            usernameEditText.setError("Enter username");
            return false;
        }

        if (email.isEmpty()) {
            emailEditText.setError("Enter email");
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("Invalid email format");
            return false;
        }

        if (password.isEmpty()) {
            passwordEditText.setError("Enter password");
            return false;
        }

        String pattern = "(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{6,}$";

        if (!password.matches(pattern)) {
            passwordEditText.setError("Invalid password format");
            return false;
        }

        return true;
    }
}