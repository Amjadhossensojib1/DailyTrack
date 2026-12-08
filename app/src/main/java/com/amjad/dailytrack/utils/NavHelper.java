package com.amjad.dailytrack.utils;

import android.app.Activity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class NavHelper {

    public static boolean goTo(Activity activity, String title) {
        BottomNavigationView nav = find(activity.getWindow().getDecorView());
        if (nav == null) return false;
        Menu m = nav.getMenu();
        for (int i = 0; i < m.size(); i++) {
            MenuItem it = m.getItem(i);
            if (it.getTitle() != null && it.getTitle().toString().equalsIgnoreCase(title)) {
                nav.setSelectedItemId(it.getItemId());
                return true;
            }
        }
        return false;
    }

    private static BottomNavigationView find(View v) {
        if (v instanceof BottomNavigationView) return (BottomNavigationView) v;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                BottomNavigationView r = find(g.getChildAt(i));
                if (r != null) return r;
            }
        }
        return null;
    }
}