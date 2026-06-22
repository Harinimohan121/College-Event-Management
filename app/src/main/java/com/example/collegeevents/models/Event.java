package com.example.collegeevents.models;

public class Event {
    private Long id;
    private String title;
    private String description;
    private String date;
    private String location;
    private String posterUrl; // 🆕 Added for poster image

    // --- Constructors ---
    public Event() {
    }

    // Overloaded constructor (for testing or manual creation)
    public Event(String title, String posterUrl) {
        this.title = title;
        this.posterUrl = posterUrl;
    }

    public Event(Long id, String title, String description, String date, String location, String posterUrl) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.location = location;
        this.posterUrl = posterUrl;
    }

    // --- Getters & Setters ---
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }
}
