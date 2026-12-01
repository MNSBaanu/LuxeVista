package com.example.luxevista.models;

public class ManagementItem {
    private String title;
    private int iconRes;
    private String subtitle;
    private Class<?> targetActivity;

    public ManagementItem(String title, int iconRes, String subtitle, Class<?> targetActivity) {
        this.title = title;
        this.iconRes = iconRes;
        this.subtitle = subtitle;
        this.targetActivity = targetActivity;
    }

    // Getters
    public String getTitle() { return title; }
    public int getIconRes() { return iconRes; }
    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
    public Class<?> getTargetActivity() { return targetActivity; }
} 