package com.example.luxevista.models;

import java.io.Serializable;

public class Attraction implements Serializable {
    private String attractionID;
    private String title;
    private String description;
    private String location;
    private String imageURL;
    private String details;
    private int imageResId;

    // Required empty constructor for Firebase
    public Attraction() {
    }

    public Attraction(String attractionID, String title, String description, String location, int imageResId, String details) {
        this.attractionID = attractionID;
        this.title = title;
        this.description = description;
        this.location = location;
        this.imageResId = imageResId;
        this.details = details;
    }

    public String getAttractionID() {
        return attractionID;
    }

    public void setAttractionID(String attractionID) {
        this.attractionID = attractionID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getImageURL() {
        return imageURL;
    }

    public void setImageURL(String imageURL) {
        this.imageURL = imageURL;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public int getImageResId() {
        return imageResId;
    }

    public void setImageResId(int imageResId) {
        this.imageResId = imageResId;
    }
}
