package com.amjad.dailytrack.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.amjad.dailytrack.model.NoteGroup;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class NoteStorage {

    private static final String PREF_NAME = "daily_track_prefs";
    private static final String KEY_GROUPS = "note_groups";

    public static void saveGroups(Context context, ArrayList<NoteGroup> groups) {
        if (context == null) return;
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        String json = new Gson().toJson(groups);
        editor.putString(KEY_GROUPS, json);
        editor.apply();
    }

    public static ArrayList<NoteGroup> loadGroups(Context context) {
        if (context == null) return new ArrayList<>();
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_GROUPS, null);

        if (json == null) {
            return new ArrayList<>();
        }

        Type type = new TypeToken<ArrayList<NoteGroup>>() {}.getType();
        ArrayList<NoteGroup> result = new Gson().fromJson(json, type);
        return result != null ? result : new ArrayList<>();
    }
}