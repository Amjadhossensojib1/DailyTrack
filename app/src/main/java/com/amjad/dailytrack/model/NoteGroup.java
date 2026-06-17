package com.amjad.dailytrack.model;

import java.util.ArrayList;

public class NoteGroup {
    public String title;
    public String tag;
    public boolean isExpanded = false;
    public ArrayList<CheckItem> items;

    public NoteGroup(String title, String tag) {
        this.title = title;
        this.tag = tag;
        this.items = new ArrayList<>();
    }

    public int getCheckedCount() {
        int count = 0;
        for (CheckItem item : items) {
            if (item.isChecked) count++;
        }
        return count;
    }
}