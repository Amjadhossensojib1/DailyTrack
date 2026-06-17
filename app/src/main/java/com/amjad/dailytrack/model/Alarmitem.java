package com.amjad.dailytrack.model;

import java.util.Arrays;

public class Alarmitem {

    private String time;
    private String dateLabel;
    private boolean[] days;
    private boolean enabled;
    private long id;

    public Alarmitem(String time, String dateLabel, boolean enabled) {
        this.time = time;
        this.dateLabel = dateLabel;
        this.days = null;
        this.enabled = enabled;
        this.id = System.currentTimeMillis();
    }

    public Alarmitem(String time, boolean[] days, boolean enabled) {
        this.time = time;
        this.days = days != null ? days.clone() : null;
        this.dateLabel = null;
        this.enabled = enabled;
        this.id = System.currentTimeMillis();
    }

    public boolean isRepeating() {
        return days != null;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getDateLabel() {
        return dateLabel;
    }

    public void setDateLabel(String dateLabel) {
        this.dateLabel = dateLabel;
    }

    public boolean[] getDays() {
        return days != null ? days.clone() : null;
    }

    public void setDays(boolean[] days) {
        this.days = days != null ? days.clone() : null;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    // AlarmManager / PendingIntent এর জন্য unique int request code।
    // id (timestamp) এর উপর ও নিচের 32 বিট XOR করে কোলিশন কমানো হলো।
    public int getRequestCode() {
        return (int) (id ^ (id >>> 32));
    }

    @Override
    public String toString() {
        return "AlarmItem{" +
                "time='" + time + '\'' +
                ", dateLabel='" + dateLabel + '\'' +
                ", days=" + Arrays.toString(days) +
                ", enabled=" + enabled +
                ", id=" + id +
                '}';
    }
}