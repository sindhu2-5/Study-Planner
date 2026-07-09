package com.project.studyplannerapp.a.activities;

import static android.app.ProgressDialog.show;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.project.studyplannerapp.R;
import com.project.studyplannerapp.a.api.ApiService;
import com.project.studyplannerapp.a.api.RetrofitClient;

import java.util.Calendar;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditSubjectActivity extends AppCompatActivity {

    EditText nameEdit, dateEdit;
    Spinner difficultySpinner;
    Button updateBtn;
    int id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_subject);

        String idStr = getIntent().getStringExtra("id");

        if (idStr == null || idStr.isEmpty()) {
            Toast.makeText(this, "Invalid ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        id = Integer.parseInt(idStr);

        nameEdit = findViewById(R.id.nameEdit);
        dateEdit = findViewById(R.id.dateEdit);
        difficultySpinner = findViewById(R.id.difficultySpinner);
        updateBtn = findViewById(R.id.updateBtn);

        String[] levels = {"Easy (1)", "Medium (2)", "Hard (3)"};

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                levels
        );
        difficultySpinner.setAdapter(spinnerAdapter);

        nameEdit.setText(getIntent().getStringExtra("name"));

        String dbDate = getIntent().getStringExtra("date");
        dateEdit.setText(dbDate);

        String difficulty = getIntent().getStringExtra("difficulty");
        if (difficulty != null && !difficulty.isEmpty()) {
            try {
                difficultySpinner.setSelection(Integer.parseInt(difficulty) - 1);
            } catch (Exception ignored) {
            }
        }

        dateEdit.setFocusable(false);

        dateEdit.setOnClickListener(v -> {

            Calendar c = Calendar.getInstance();

            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, year, month, day) -> {

                        month++;

                        String formatted = String.format(
                                Locale.getDefault(),
                                "%04d-%02d-%02d",
                                year, month, day
                        );

                        dateEdit.setText(formatted);
                        dateEdit.setTag(formatted);

                    },
                    c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)
            );

            dialog.show();
        });
        updateBtn.setOnClickListener(v -> {

            String name = nameEdit.getText().toString().trim();

            String date = (dateEdit.getTag() != null)
                    ? dateEdit.getTag().toString()
                    : dateEdit.getText().toString().trim();

            String diff = difficultySpinner.getSelectedItem()
                    .toString().replaceAll("[^0-9]", "");

            ApiService api = RetrofitClient.getClient().create(ApiService.class);

            updateBtn.setEnabled(false);

            api.updateSubject(String.valueOf(id), name, diff, date)
                    .enqueue(new Callback<ResponseBody>() {

                        @Override
                        public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {

                            updateBtn.setEnabled(true);

                            if (response.body() != null) {

                                try {
                                    String res = response.body().string();

                                    if (res.contains("success")) {

                                        Toast.makeText(EditSubjectActivity.this,
                                                "Updated Successfully",
                                                Toast.LENGTH_SHORT).show();

                                        Intent intent = new Intent();
                                        intent.putExtra("updated", true);
                                        setResult(RESULT_OK, intent);

                                        finish();
                                    } else {
                                        Toast.makeText(EditSubjectActivity.this,
                                                "Failed: " + res,
                                                Toast.LENGTH_SHORT).show();
                                    }

                                } catch (Exception e) {
                                    Toast.makeText(EditSubjectActivity.this,
                                            e.getMessage(),
                                            Toast.LENGTH_SHORT).show();
                                }
                            }
                        }

                        @Override
                        public void onFailure(Call<ResponseBody> call, Throwable t) {

                            updateBtn.setEnabled(true);

                            Toast.makeText(EditSubjectActivity.this,
                                    t.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}