package com.amjad.dailytrack.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.amjad.dailytrack.model.Alarmitem;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class AlarmStorage {

    private static final String PREF_NAME = "daily_track_prefs";
    private static final String KEY_ALARMS = "alarm_list";

    public static void saveAlarms(Context context, List<Alarmitem> alarms) {
        if (context == null) return;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = new Gson().toJson(alarms);
        prefs.edit().putString(KEY_ALARMS, json).apply();
    }
    public static ArrayList<Alarmitem> loadAlarms(Context context) {
        if (context == null) return new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_ALARMS, null);

        if (json == null) return new ArrayList<>();

        Type type = new TypeToken<ArrayList<Alarmitem>>() {}.getType();
        ArrayList<Alarmitem> result = new Gson().fromJson(json, type);
        return result != null ? result : new ArrayList<>();
    }
}