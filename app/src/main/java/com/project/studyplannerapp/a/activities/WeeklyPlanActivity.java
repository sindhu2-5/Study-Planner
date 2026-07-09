package com.project.studyplannerapp.a.activities;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.project.studyplannerapp.R;
import com.project.studyplannerapp.a.adapters.WeeklyAdapter;
import com.project.studyplannerapp.a.models.DayPlan;
import com.project.studyplannerapp.a.models.Subject;
import com.project.studyplannerapp.a.models.StudyItem;

import java.text.SimpleDateFormat;
import java.util.*;

public class WeeklyPlanActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    WeeklyAdapter adapter;
    List<DayPlan> weekPlans = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weekly_plan);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        ArrayList<Subject> subjects =
                getIntent().getParcelableArrayListExtra("subjects");

        if (subjects == null || subjects.isEmpty()) {
            Toast.makeText(this, "No subjects found", Toast.LENGTH_SHORT).show();
            return;
        }

        List<Subject> validSubjects = filterValidSubjects(subjects);

        weekPlans = generateWeeklyPlan(validSubjects);

        adapter = new WeeklyAdapter(this, weekPlans);
        recyclerView.setAdapter(adapter);
    }

    private List<Subject> filterValidSubjects(List<Subject> subjects) {

        List<Subject> valid = new ArrayList<>();

        for (Subject s : subjects) {
            int daysLeft = getDaysLeft(s.getExam_date());

            if (daysLeft >= 0) {
                valid.add(s);
            }
        }

        return valid;
    }
    private List<DayPlan> generateWeeklyPlan(List<Subject> subjects) {

        List<DayPlan> plans = new ArrayList<>();

        HashMap<String, Integer> usageCount = new HashMap<>();

        Calendar base = Calendar.getInstance();

        for (int i = 0; i < 7; i++) {

            Calendar currentDay = (Calendar) base.clone();
            currentDay.add(Calendar.DAY_OF_YEAR, i);

            String dayName =
                    getDayName(currentDay.get(Calendar.DAY_OF_WEEK) - 1);

            List<StudyItem> items = new ArrayList<>();

            List<Subject> candidates = new ArrayList<>();

            for (Subject s : subjects) {

                int daysLeft =
                        getDaysLeftForDate(
                                s.getExam_date(),
                                currentDay
                        );

                if (daysLeft <= 0) continue;

                candidates.add(s);
            }

            Collections.sort(candidates, (a, b) -> {

                int daysA =
                        getDaysLeftForDate(
                                a.getExam_date(),
                                currentDay
                        );

                int daysB =
                        getDaysLeftForDate(
                                b.getExam_date(),
                                currentDay
                        );

                int diffA;
                int diffB;

                try {
                    diffA = Integer.parseInt(a.getDifficulty());
                } catch (Exception e) {
                    diffA = 1;
                }

                try {
                    diffB = Integer.parseInt(b.getDifficulty());
                } catch (Exception e) {
                    diffB = 1;
                }

                int usedA =
                        usageCount.getOrDefault(
                                a.getSubject_name(),
                                0
                        );

                int usedB =
                        usageCount.getOrDefault(
                                b.getSubject_name(),
                                0
                        );

                int scoreA =
                        (15 - daysA) +
                                (diffA * 4) -
                                (usedA * 3);

                int scoreB =
                        (15 - daysB) +
                                (diffB * 4) -
                                (usedB * 3);

                return scoreB - scoreA;
            });

            int count = Math.min(2, candidates.size());

            for (int j = 0; j < count; j++) {

                Subject s = candidates.get(j);

                int daysLeft =
                        getDaysLeftForDate(
                                s.getExam_date(),
                                currentDay
                        );

                int difficulty;

                try {
                    difficulty =
                            Integer.parseInt(
                                    s.getDifficulty()
                            );
                } catch (Exception e) {
                    difficulty = 1;
                }

                String label;

                if (daysLeft == 1) {
                    label = "Tomorrow";
                } else {
                    label = daysLeft + " days left";
                }

                String title =
                        s.getSubject_name() +
                                " (" + label + ")";

                String time;

                if (difficulty == 3) {
                    time = daysLeft <= 2 ? "3 hrs 🔥" : "2.5 hrs";
                } else if (difficulty == 2) {
                    time = daysLeft <= 2 ? "2.5 hrs ⚡" : "2 hrs";
                } else {
                    time = daysLeft <= 2 ? "2 hrs" : "1.5 hrs";
                }

                items.add(
                        new StudyItem(
                                title,
                                time,
                                difficulty
                        )
                );

                usageCount.put(
                        s.getSubject_name(),
                        usageCount.getOrDefault(
                                s.getSubject_name(),
                                0
                        ) + 1
                );
            }

            if (items.isEmpty()) {
                items.add(
                        new StudyItem(
                                "No Study Plan",
                                "Relax",
                                1
                        )
                );
            }

            plans.add(
                    new DayPlan(
                            dayName,
                            items,
                            ""
                    )
            );
        }

        return plans;
    }

    private int getDaysLeft(String examDate) {

        try {
            if (examDate == null) return -1;

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            Date exam = sdf.parse(examDate);
            if (exam == null) return -1;

            Calendar today = Calendar.getInstance();
            Calendar examCal = Calendar.getInstance();

            reset(today);
            reset(examCal);

            examCal.setTime(exam);

            long diff = examCal.getTimeInMillis() - today.getTimeInMillis();

            return (int) (diff / (1000 * 60 * 60 * 24));

        } catch (Exception e) {
            return -1;
        }
    }

    private void reset(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
    }

    private String getDayName(int index) {
        String[] days = {
                "Sunday","Monday","Tuesday",
                "Wednesday","Thursday","Friday","Saturday"
        };
        return days[index % 7];
    }
    private int getDaysLeftForDate(String examDate, Calendar currentDay) {

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            Date exam = sdf.parse(examDate);
            if (exam == null) return -999;

            Calendar examCal = Calendar.getInstance();
            examCal.setTime(exam);

            reset(examCal);
            reset(currentDay);

            long diff = examCal.getTimeInMillis() - currentDay.getTimeInMillis();

            return (int) (diff / (1000 * 60 * 60 * 24));

        } catch (Exception e) {
            return -999;
        }
    }
}