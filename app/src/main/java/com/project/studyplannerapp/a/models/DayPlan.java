package com.project.studyplannerapp.a.models;

import java.util.List;

public class DayPlan {

    private String day;

    private List<StudyItem> subjects;

    private String hours;

    public DayPlan(String day, List<StudyItem> subjects, String hours) {
        this.day = day;
        this.subjects = subjects;
        this.hours = hours;
    }

    public String getDay() {
        return day;
    }

    public List<StudyItem> getSubjects() {
        return subjects;
    }

    public String getHours() {
        return hours;
    }
}