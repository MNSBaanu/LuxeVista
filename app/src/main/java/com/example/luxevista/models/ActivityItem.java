package com.example.luxevista.models;

public class ActivityItem {
    private String title;
    private String time;
    private int iconRes;

    public ActivityItem(String title, String time, int iconRes) {
        this.title = title;
        this.time = time;
        this.iconRes = iconRes;
    }

    // Getters
    public String getTitle() { return title; }
    public String getTime() { return time; }
    public int getIconRes() { return iconRes; }
} 