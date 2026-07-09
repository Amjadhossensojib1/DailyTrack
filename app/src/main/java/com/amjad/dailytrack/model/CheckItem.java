package com.amjad.dailytrack.model;

public class CheckItem {
    public String text;
    public boolean isChecked;

    public CheckItem() {
    }

    public CheckItem(String text, boolean isChecked) {
        this.text = text;
        this.isChecked = isChecked;
    }
}