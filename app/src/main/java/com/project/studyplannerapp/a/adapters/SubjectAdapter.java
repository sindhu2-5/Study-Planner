package com.project.studyplannerapp.a.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.app.Activity;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.project.studyplannerapp.a.activities.EditSubjectActivity;
import com.project.studyplannerapp.R;
import com.project.studyplannerapp.a.api.ApiService;
import com.project.studyplannerapp.a.api.RetrofitClient;
import com.project.studyplannerapp.a.models.Subject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.ViewHolder> {

    Context context;
    List<Subject> list;

    public SubjectAdapter(Context context, List<Subject> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_subject, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Subject s = list.get(position);

        holder.name.setText(s.getSubject_name());
        holder.date.setText(formatDate(s.getExam_date()));
        holder.diff.setText("Difficulty: " + s.getDifficulty());

        String difficulty = s.getDifficulty().trim();

        if (difficulty.equals("1")) {
            holder.cardView.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
            holder.diff.setTextColor(Color.parseColor("#1B5E20"));
        } else if (difficulty.equals("2")) {
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFF3E0"));
            holder.diff.setTextColor(Color.parseColor("#E65100"));
        } else if (difficulty.equals("3")) {
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFEBEE"));
            holder.diff.setTextColor(Color.parseColor("#B71C1C"));
        }

        holder.editBtn.setOnClickListener(v -> {
            Intent i = new Intent(context, EditSubjectActivity.class);
            i.putExtra("id", s.getId());
            i.putExtra("name", s.getSubject_name());
            i.putExtra("difficulty", s.getDifficulty());
            i.putExtra("date", s.getExam_date());
            ((Activity) context).startActivity(i);
        });

        holder.deleteBtn.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(context)
                    .setTitle("Delete")
                    .setMessage("Delete this subject?")
                    .setPositiveButton("Yes", (d, w) -> {

                        ApiService api = RetrofitClient.getClient().create(ApiService.class);

                        api.deleteSubject(Integer.parseInt(s.getId()))
                                .enqueue(new Callback<ResponseBody>() {
                                    @Override
                                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                                        if (response.isSuccessful()) {
                                            int pos = holder.getAdapterPosition();
                                            list.remove(pos);
                                            notifyItemRemoved(pos);
                                            Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show();
                                        }
                                    }

                                    @Override
                                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                                        Toast.makeText(context, "Delete Failed", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }
    private String formatDate(String dateStr) {
        try {
            SimpleDateFormat input = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat output = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            Date date = input.parse(dateStr);
            return output.format(date);
        } catch (Exception e) {
            return dateStr;
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
    class ViewHolder extends RecyclerView.ViewHolder {

        TextView name, date, diff;
        Button editBtn, deleteBtn;
        androidx.cardview.widget.CardView cardView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            name = itemView.findViewById(R.id.subjectName);
            date = itemView.findViewById(R.id.examDate);
            diff = itemView.findViewById(R.id.difficulty);

            editBtn = itemView.findViewById(R.id.editBtn);
            deleteBtn = itemView.findViewById(R.id.deleteBtn);
            cardView = itemView.findViewById(R.id.cardView);
        }
    }
}