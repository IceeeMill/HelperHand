package com.helpinghand.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;

/**
 * A volunteer opportunity: when and where it happens, how long it lasts,
 * how many volunteers are recommended, and who has confirmed.
 */
public class Opportunity {

    private String title;
    private LocalDate date;
    private String location;
    private String duration;
    private int recommendedVolunteers;
    private final ObservableList<Volunteer> confirmedVolunteers = FXCollections.observableArrayList();

    public Opportunity(String title, LocalDate date, String location, String duration, int recommendedVolunteers) {
        this.title = title;
        this.date = date;
        this.location = location;
        this.duration = duration;
        this.recommendedVolunteers = recommendedVolunteers;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }

    public int getRecommendedVolunteers() { return recommendedVolunteers; }
    public void setRecommendedVolunteers(int n) { this.recommendedVolunteers = n; }

    public ObservableList<Volunteer> getConfirmedVolunteers() { return confirmedVolunteers; }

    public void confirm(Volunteer v) {
        if (!confirmedVolunteers.contains(v)) confirmedVolunteers.add(v);
    }

    public void unconfirm(Volunteer v) {
        confirmedVolunteers.remove(v);
    }

    /** Staffing summary, e.g. "3 / 5". */
    public String getStaffingText() {
        return confirmedVolunteers.size() + " / " + recommendedVolunteers;
    }

    @Override
    public String toString() { return title; }
}
