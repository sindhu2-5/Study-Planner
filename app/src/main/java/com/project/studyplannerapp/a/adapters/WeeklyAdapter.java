package com.project.studyplannerapp.a.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.*;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.checkbox.MaterialCheckBox;
import com.project.studyplannerapp.R;
import com.project.studyplannerapp.a.database.DBHelper;
import com.project.studyplannerapp.a.models.DayPlan;
import com.project.studyplannerapp.a.models.StudyItem;

import java.util.List;

public class WeeklyAdapter extends RecyclerView.Adapter<WeeklyAdapter.ViewHolder> {

    Context context;
    private List<DayPlan> list;
    DBHelper dbHelper;

    public WeeklyAdapter(Context context, List<DayPlan> list) {
        this.context = context;
        this.list = list;
        dbHelper = new DBHelper(context);
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        TextView statusText, dayText, hoursText, progressText;
        LinearLayout subjectContainer;
        CardView card;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            statusText = itemView.findViewById(R.id.statusText);
            dayText = itemView.findViewById(R.id.dayText);
            hoursText = itemView.findViewById(R.id.hoursText);
            progressText = itemView.findViewById(R.id.progressText);
            subjectContainer = itemView.findViewById(R.id.subjectContainer);
            card = itemView.findViewById(R.id.cardView);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_week, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        DayPlan d = list.get(position);
        boolean isToday = position == 0;

        holder.dayText.setText(d.getDay());

        holder.subjectContainer.removeAllViews();

        List<StudyItem> subjects = d.getSubjects();

        holder.card.setCardBackgroundColor(
                isToday ? Color.parseColor("#E8F5E9") : Color.WHITE
        );

        int doneCount = 0;

        int totalSubjects = subjects.size();
        int daysLeft = list.size() - position;

        for (int i = 0; i < subjects.size(); i++) {

            StudyItem item = subjects.get(i);

            String fullText = item.getTitle() + " - " + item.getTime();

            String subjectName = item.getTitle();

            MaterialCheckBox cb = new MaterialCheckBox(context);
            cb.setText(" " + fullText);
            cb.setTextSize(15);
            cb.setButtonTintList(ColorStateList.valueOf(Color.parseColor("#6200EE")));

            boolean isChecked = dbHelper.getStatus(d.getDay(), subjectName);
            cb.setChecked(isChecked);
            cb.setEnabled(isToday);

            if (isChecked) {
                cb.setPaintFlags(cb.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                doneCount++;
            }

            cb.setOnCheckedChangeListener((buttonView, checked) -> {

                if (!isToday) {
                    Toast.makeText(context,
                            "Only today's plan allowed",
                            Toast.LENGTH_SHORT).show();
                    cb.setChecked(!checked);
                    return;
                }

                dbHelper.saveStatus(d.getDay(), subjectName, checked);

                if (checked) {
                    cb.setPaintFlags(cb.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                } else {
                    cb.setPaintFlags(0);
                }

                notifyItemChanged(position);
            });

            holder.subjectContainer.addView(cb);

            int hours = calculateStudyHours(
                    item.getDifficulty(),
                    daysLeft,
                    totalSubjects
            );

            TextView aiText = new TextView(context);

            holder.subjectContainer.addView(aiText);
        }

        holder.progressText.setText("Progress: " + doneCount + "/" + totalSubjects);

        if (doneCount == totalSubjects && totalSubjects > 0) {
            holder.statusText.setText("Completed");
            holder.statusText.setTextColor(Color.parseColor("#4CAF50"));
        } else if (doneCount > 0) {
            holder.statusText.setText("In Progress");
            holder.statusText.setTextColor(Color.parseColor("#2196F3"));
        } else {
            holder.statusText.setText("Pending");
            holder.statusText.setTextColor(Color.parseColor("#FF9800"));
        }

        int totalHours = 0;
        for (StudyItem item : subjects) {
            totalHours += calculateStudyHours(
                    item.getDifficulty(),
                    daysLeft,
                    totalSubjects
            );
        }
    }

    private int calculateStudyHours(int difficulty, int daysLeft, int subjectsCount) {

        if (daysLeft <= 0) return 1;

        int base;

        switch (difficulty) {
            case 1: base = 1; break;
            case 2: base = 2; break;
            case 3: base = 3; break;
            default: base = 1;
        }

        int hours = (base * 10) / Math.max(daysLeft, 1);

        if (subjectsCount > 0) {
            hours = hours / subjectsCount;
        }

        if (hours < 1) hours = 1;
        if (hours > 6) hours = 6;

        return hours;
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}
