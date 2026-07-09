package com.project.studyplannerapp.a.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.project.studyplannerapp.R;
import com.project.studyplannerapp.a.api.ApiService;
import com.project.studyplannerapp.a.api.RetrofitClient;
import com.project.studyplannerapp.a.models.LoginResponse;
import com.project.studyplannerapp.a.activities.DashboardActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    EditText emailEdit, passwordEdit;
    Button loginBtn;
    TextView registerText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        emailEdit = findViewById(R.id.emailEdit);
        passwordEdit = findViewById(R.id.passwordEdit);
        loginBtn = findViewById(R.id.loginBtn);
        registerText = findViewById(R.id.registerText);

        // 👁️ Password show/hide toggle
        passwordEdit.setOnTouchListener((v, event) -> {
            final int DRAWABLE_RIGHT = 2;

            if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                if (event.getRawX() >= (passwordEdit.getRight()
                        - passwordEdit.getCompoundDrawables()[DRAWABLE_RIGHT].getBounds().width())) {

                    if (passwordEdit.getTransformationMethod() != null) {
                        passwordEdit.setTransformationMethod(null);
                    } else {
                        passwordEdit.setTransformationMethod(
                                android.text.method.PasswordTransformationMethod.getInstance());
                    }

                    passwordEdit.setSelection(passwordEdit.getText().length());
                    return true;
                }
            }
            return false;
        });
        loginBtn.setOnClickListener(v -> {
            String email = emailEdit.getText().toString().trim();
            String password = passwordEdit.getText().toString().trim();
            if (!validateInputs(email, password)) return;

            loginBtn.setEnabled(false); // prevent multiple clicks
            Log.d("Login_debug", "Email:"+email);
            Log.d("Login_debug", "password:" +password);
            ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
            Call<LoginResponse> call = apiService.login(email, password);

            call.enqueue(new Callback<LoginResponse>() {

                @Override
                public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {

                    loginBtn.setEnabled(true);
                    if (response.isSuccessful()
                            && response.body() != null
                            && "success".equals(response.body().status)) {

                        int userId = response.body().getUserId();

                        Intent intent = new Intent(MainActivity.this, DashboardActivity.class);
                        intent.putExtra("user_id", userId);
                        startActivity(intent);
                        finish();

                    } else {
                        Toast.makeText(MainActivity.this,
                                response.body() != null ? response.body().message : "Login failed",
                                Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<LoginResponse> call, Throwable t) {
                    loginBtn.setEnabled(true);
                    Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });

        // ✅ Register Redirect
        registerText.setOnClickListener(v -> {
            if (!isFinishing() && !isDestroyed()) {
                startActivity(new Intent(MainActivity.this, RegisterActivity.class));
            }
        });
    }

    // ✅ Validation
    private boolean validateInputs(String email, String password) {

        if (email.isEmpty()) {
            emailEdit.setError("Enter email");
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEdit.setError("Invalid email format");
            return false;
        }

        if (password.isEmpty()) {
            passwordEdit.setError("Enter password");
            return false;
        }

        return true;
    }
}