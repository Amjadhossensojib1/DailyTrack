package com.amjad.dailytrack.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.amjad.dailytrack.model.Task;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;

public class TaskStorage {
    private static final String PREFS = "dailytrack_tasks";
    private static final String KEY = "tasks_json";

    public static int today() {
        return dayOf(System.currentTimeMillis());
    }
    public static int dayOf(long ms) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(ms);
        return (c.get(Calendar.DAY_OF_WEEK) + 5) % 7;
    }
    public static boolean isToday(long ms) {
        if (ms <= 0) return false;
        Calendar a = Calendar.getInstance();
        Calendar b = Calendar.getInstance();
        b.setTimeInMillis(ms);
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }

    public static long daysAgoMillis(int n) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -n);
        c.set(Calendar.HOUR_OF_DAY, 12);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
    public static ArrayList<Task> load(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String json = sp.getString(KEY, null);
        if (json == null) {
            ArrayList<Task> seed = seed();
            save(c, seed);
            return seed;
        }
        ArrayList<Task> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Task t = new Task(
                        o.getString("title"),
                        o.getBoolean("high"),
                        o.getInt("status"),
                        o.getInt("progress"),
                        o.getString("category"),
                        (float) o.getDouble("hours"),
                        o.getInt("doneDay"),
                        o.optInt("startMin", -1));

                long at = o.optLong("doneAt", 0);
                if (t.status == Task.DONE && at == 0) {
                    // old saved task: rebuild the date from its weekday
                    int ago = t.doneDay >= 0 ? today() - t.doneDay : 0;
                    if (ago < 0) ago += 7;
                    at = daysAgoMillis(ago);
                }
                t.doneAt = at;
                list.add(t);
            }
        } catch (JSONException ignored) {
        }
        return list;
    }
    public static void save(Context c, ArrayList<Task> tasks) {
        JSONArray arr = new JSONArray();
        try {
            for (Task t : tasks) {
                JSONObject o = new JSONObject();
                o.put("title", t.title);
                o.put("high", t.highPriority);
                o.put("status", t.status);
                o.put("progress", t.progress);
                o.put("category", t.category);
                o.put("hours", t.hours);
                o.put("doneDay", t.doneDay);
                o.put("startMin", t.startMin);
                o.put("doneAt", t.doneAt);
                arr.put(o);
            }
        } catch (JSONException ignored) {
        }
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY, arr.toString()).apply();
    }

    public static void complete(Task t) {
        t.prevStatus = t.status == Task.DONE ? Task.IN_PROGRESS : t.status;
        t.prevProgress = t.progress;
        t.status = Task.DONE;
        t.progress = 100;
        t.doneDay = today();
        t.doneAt = System.currentTimeMillis();
    }

    public static void reset(Context c) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY).apply();
    }
    private static Task doneTask(String title, String cat, float hrs, int daysAgo) {
        long at = daysAgoMillis(daysAgo);
        Task t = new Task(title, false, Task.DONE, 100, cat, hrs, dayOf(at), -1);
        t.doneAt = at;
        return t;
    }
    private static ArrayList<Task> seed() {
        ArrayList<Task> l = new ArrayList<>();
        l.add(new Task("Team Standup", true, Task.IN_PROGRESS, 75, "Meetings", 0.5f, -1, 10 * 60));
        l.add(new Task("Design Review", true, Task.IN_PROGRESS, 60, "Deep Work", 1f, -1, 11 * 60 + 30));
        l.add(new Task("Client Presentation", true, Task.IN_PROGRESS, 30, "Meetings", 1f, -1, 14 * 60));
        l.add(new Task("Competitor research", false, Task.TODO, 0, "Other", 1f, -1, -1));

        l.add(doneTask("User flow analysis", "Learning", 3f, 0));
        l.add(doneTask("Weekly planning", "Deep Work", 4f, 1));
        l.add(doneTask("Team sync", "Meetings", 3f, 2));
        l.add(doneTask("Online course", "Learning", 5f, 3));
        l.add(doneTask("Quarterly review", "Deep Work", 6f, 12));
        l.add(doneTask("Workshop", "Meetings", 4f, 25));
        l.add(doneTask("Certification study", "Learning", 8f, 70));
        return l;
    }
}