package com.example.myapplication;

public class ReportItem {
    public final String id;
    public final String username;
    public final String createdAt;
    public final String locationName;
    public final double latitude;
    public final double longitude;
    public final String category;
    public final String description;

    public ReportItem(String id, String username, String createdAt, String locationName,
                      double latitude, double longitude, String category, String description) {
        this.id = id;
        this.username = username;
        this.createdAt = createdAt;
        this.locationName = locationName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.category = category;
        this.description = description;
    }
}