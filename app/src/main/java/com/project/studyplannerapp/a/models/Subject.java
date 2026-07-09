package com.project.studyplannerapp.a.models;

import android.os.Parcel;
import android.os.Parcelable;
public class Subject implements Parcelable {
    private String id;
    private String subject_name;
    private String difficulty;
    private String exam_date;
    // Empty constructor
    public Subject() {}

    // Full constructor
    public Subject(String id, String subject_name, String difficulty, String exam_date) {
        this.id = id;
        this.subject_name = subject_name;
        this.difficulty = difficulty;
        this.exam_date = exam_date;
    }

    protected Subject(Parcel in) {
        id = in.readString();
        subject_name = in.readString();
        difficulty = in.readString();
        exam_date = in.readString();
    }

    public static final Creator<Subject> CREATOR = new Creator<Subject>() {
        @Override
        public Subject createFromParcel(Parcel in) {
            return new Subject(in);
        }

        @Override
        public Subject[] newArray(int size) {
            return new Subject[size];
        }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(subject_name);
        dest.writeString(difficulty);
        dest.writeString(exam_date);
    }

    @Override
    public int describeContents() {
        return 0;
    }


    public String getId() {
        return id;
    }

    public String getSubject_name() {
        return subject_name;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getExam_date() {
        return exam_date;
    }

    public void setId(String id) {
        this.id = id;
    }
}