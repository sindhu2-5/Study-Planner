package com.project.studyplannerapp.a.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.project.studyplannerapp.R;
import com.project.studyplannerapp.a.adapters.SubjectAdapter;
import com.project.studyplannerapp.a.api.ApiService;
import com.project.studyplannerapp.a.api.RetrofitClient;
import com.project.studyplannerapp.a.models.Subject;

import java.text.SimpleDateFormat;
import java.util.*;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    SubjectAdapter adapter;
    List<Subject> subjectObjects = new ArrayList<>();
    int userId;

    ActivityResultLauncher<Intent> launcher;
    boolean isDataLoaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        userId = getIntent().getIntExtra("user_id", 0);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new SubjectAdapter(this, subjectObjects);
        recyclerView.setAdapter(adapter);
        launcher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        loadSubjects();
                    }
                }
        );

        findViewById(R.id.addSubjectBtn).setOnClickListener(v -> {
            Intent i = new Intent(this, AddSubjectActivity.class);
            i.putExtra("user_id", userId);
            launcher.launch(i);
        });

        findViewById(R.id.weeklyBtn).setOnClickListener(v -> {

            if (!isDataLoaded) {
                Toast.makeText(this, "Wait loading...", Toast.LENGTH_SHORT).show();
                return;
            }

            ArrayList<Subject> safeList = new ArrayList<>();

            for (Subject s : subjectObjects) {
                if (s != null &&
                        s.getSubject_name() != null &&
                        s.getExam_date() != null) {
                    safeList.add(s);
                }
            }

            Intent i = new Intent(this, WeeklyPlanActivity.class);
            i.putParcelableArrayListExtra("subjects", safeList);
            startActivity(i);
        });

        findViewById(R.id.logoutBtn).setOnClickListener(v -> {
            getSharedPreferences("user_session", MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply();

            Intent i = new Intent(this, MainActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });

        loadSubjects();
    }

    private void loadSubjects() {

        ApiService api = RetrofitClient.getClient().create(ApiService.class);

        api.getSubjects(String.valueOf(userId))
                .enqueue(new Callback<List<Subject>>() {

                    @Override
                    public void onResponse(Call<List<Subject>> call,
                                           Response<List<Subject>> response) {

                        if (response.body() != null) {

                            List<Subject> filtered =
                                    removeExpiredSubjects(response.body());

                            subjectObjects.clear();
                            subjectObjects.addAll(filtered);

                            adapter.notifyDataSetChanged();
                            isDataLoaded = true;

                        } else {

                            Toast.makeText(DashboardActivity.this,
                                    "Empty response",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Subject>> call,
                                          Throwable t) {

                        Toast.makeText(DashboardActivity.this,
                                t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private List<Subject> removeExpiredSubjects(List<Subject> subjects) {

        List<Subject> valid = new ArrayList<>();

        try {

            SimpleDateFormat sdf =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            Date today = sdf.parse(sdf.format(new Date()));

            for (Subject s : subjects) {

                if (s.getExam_date() == null) continue;

                Date exam = sdf.parse(s.getExam_date());

                if (exam != null && exam.after(today)) {
                    valid.add(s);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return valid;
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadSubjects();
    }
}