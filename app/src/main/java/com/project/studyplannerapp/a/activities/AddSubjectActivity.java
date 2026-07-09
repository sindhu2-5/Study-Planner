package com.project.studyplannerapp.a.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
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

public class AddSubjectActivity extends AppCompatActivity {

    EditText nameEdit, dateEdit;
    Spinner difficultySpinner;
    Button addBtn;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_subject);

        userId = getIntent().getIntExtra("user_id", 0);

        nameEdit = findViewById(R.id.nameEditText);
        dateEdit = findViewById(R.id.dateEditText);
        difficultySpinner = findViewById(R.id.difficultySpinner);
        addBtn = findViewById(R.id.addSubjectBtn);

        String[] levels = {"Easy (1)", "Medium (2)", "Hard (3)"};
        difficultySpinner.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                levels
        ));

        dateEdit.setFocusable(false);

        // ✅ DATE PICKER (CORRECT)
        dateEdit.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            DatePickerDialog picker = new DatePickerDialog(
                    this,
                    (view, year, month, day) -> {

                        month = month + 1;

                        // ✅ SHOW to user (dd-MM-yyyy)
                        String displayDate = String.format(Locale.getDefault(),
                                "%02d-%02d-%04d", day, month, year);

                        dateEdit.setText(displayDate);

                        // ✅ STORE real value (yyyy-MM-dd)
                        String realDate = String.format(Locale.getDefault(),
                                "%04d-%02d-%02d", year, month, day);

                        dateEdit.setTag(realDate);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );

            picker.show();
        });

        addBtn.setOnClickListener(v -> {

            String name = nameEdit.getText().toString().trim();
            String displayDate = dateEdit.getText().toString().trim();

            String realDate = (String) dateEdit.getTag();

            String diff = difficultySpinner.getSelectedItem()
                    .toString()
                    .replaceAll("[^0-9]", "");

            if (name.isEmpty() || displayDate.isEmpty() || realDate == null) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            ApiService api = RetrofitClient.getClient().create(ApiService.class);

            api.addSubject(name, realDate, diff, String.valueOf(userId))
                    .enqueue(new Callback<ResponseBody>() {

                        @Override
                        public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {

                            if (response.isSuccessful()) {
                                Toast.makeText(AddSubjectActivity.this, "Added Successfully", Toast.LENGTH_SHORT).show();

                                Log.d("ADD_API", "SUCCESS");

                                setResult(RESULT_OK);
                                finish();

                            } else {
                                Log.d("ADD_API", "FAILED");
                            }
                        }

                        @Override
                        public void onFailure(Call<ResponseBody> call, Throwable t) {
                            Toast.makeText(AddSubjectActivity.this, "Network Error", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }
}
