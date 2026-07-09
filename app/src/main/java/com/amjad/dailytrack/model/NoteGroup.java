package com.amjad.dailytrack.model;

import java.util.ArrayList;

public class NoteGroup {
    public String title;
    public String tag;
    public ArrayList<CheckItem> items = new ArrayList<>();
    public boolean isExpanded = false;

    public NoteGroup() {
    }

    public NoteGroup(String title, String tag) {
        this.title = title;
        this.tag = tag;
    }

    public int getCheckedCount() {
        int count = 0;
        for (CheckItem item : items) {
            if (item.isChecked) count++;
        }
        return count;
    }
}