package com.amjad.dailytrack.model;

import android.graphics.Color;

import java.util.Locale;

public class Task {
    public static final int TODO = 0, IN_PROGRESS = 1, DONE = 2;
    public static final String[] CATEGORIES = {"Deep Work", "Meetings", "Learning", "Other"};

    public String title;
    public boolean highPriority;
    public int status;
    public int progress;
    public String category;
    public float hours;
    public int doneDay;
    public int startMin = -1;
    public long doneAt = 0;

    public int prevStatus;
    public int prevProgress;

    public Task(String title, boolean highPriority, int status, int progress,
                String category, float hours, int doneDay) {
        this.title = title;
        this.highPriority = highPriority;
        this.status = status;
        this.progress = progress;
        this.category = category;
        this.hours = hours;
        this.doneDay = doneDay;
        this.prevStatus = status == DONE ? IN_PROGRESS : status;
        this.prevProgress = status == DONE ? 50 : progress;
    }

    public Task(String title, boolean highPriority, int status, int progress,
                String category, float hours, int doneDay, int startMin) {
        this(title, highPriority, status, progress, category, hours, doneDay);
        this.startMin = startMin;
    }

    public int endMin() {
        return startMin + Math.round(hours * 60f);
    }

    public static String fmt(int min) {
        min = ((min % 1440) + 1440) % 1440;
        int h = min / 60, m = min % 60;
        String ap = h >= 12 ? "PM" : "AM";
        int h12 = h % 12 == 0 ? 12 : h % 12;
        return String.format(Locale.US, "%d:%02d %s", h12, m, ap);
    }
    public String timeRange() {
        if (startMin < 0) return String.format(Locale.US, "Anytime • %.1f hrs", hours);
        return fmt(startMin) + " - " + fmt(endMin());
    }
    public int categoryIndex() {
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(category)) return i;
        }
        return CATEGORIES.length - 1;
    }
    public String icon() {
        switch (categoryIndex()) {
            case 0: return "💼";
            case 1: return "👥";
            case 2: return "📚";
            default: return "📋";
        }
    }
    public int iconBg() {
        switch (categoryIndex()) {
            case 0: return Color.parseColor("#FFE0DC");
            case 1: return Color.parseColor("#E0ECFF");
            case 2: return Color.parseColor("#DCF5EA");
            default: return Color.parseColor("#FFE9CC");
        }
    }
}