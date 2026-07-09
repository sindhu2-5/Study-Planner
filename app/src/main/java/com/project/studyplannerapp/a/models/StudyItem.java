package com.project.studyplannerapp.a.models;

import android.os.Parcel;
import android.os.Parcelable;

public class StudyItem implements Parcelable {
    private int difficulty;
    private String title;
    private String time;
    public StudyItem(String title, String time, int difficulty) {
        this.title = title;
        this.time = time;
        this.difficulty = difficulty;
    }

    public String getTitle() {
        return title;
    }

    public String getTime() {
        return time;
    }

    protected StudyItem(Parcel in) {
        title = in.readString();
        time = in.readString();
    }

    public static final Creator<StudyItem> CREATOR = new Creator<StudyItem>() {
        @Override
        public StudyItem createFromParcel(Parcel in) {
            return new StudyItem(in);
        }

        @Override
        public StudyItem[] newArray(int size) {
            return new StudyItem[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(title);
        dest.writeString(time);
    }
    public int getDifficulty() {
        return difficulty;
    }
}
