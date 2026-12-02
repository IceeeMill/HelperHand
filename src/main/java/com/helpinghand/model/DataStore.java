package com.helpinghand.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;

import static java.time.DayOfWeek.*;

/** Holds every volunteer and opportunity the app knows about, shared by all pages. */
public class DataStore {

    private final ObservableList<Volunteer> volunteers = FXCollections.observableArrayList();
    private final ObservableList<Opportunity> opportunities = FXCollections.observableArrayList();
    private final ObservableList<Applicant> applicants = FXCollections.observableArrayList();

    public ObservableList<Volunteer> getVolunteers() { return volunteers; }
    public ObservableList<Opportunity> getOpportunities() { return opportunities; }
    public ObservableList<Applicant> getApplicants() { return applicants; }

    /** Removes a volunteer from the roster and from every opportunity they confirmed. */
    public void removeVolunteer(Volunteer v) {
        volunteers.remove(v);
        for (Opportunity o : opportunities) o.unconfirm(v);
    }

    /** Starter data so every page has something to show on first launch. */
    public void loadSampleData() {
        Volunteer nicholas = add("Nicholas Buzio", "(954) 555-0142", EnumSet.of(SATURDAY, SUNDAY));
        Volunteer avi = add("Avi Gupta", "(954) 555-0187", EnumSet.of(MONDAY, WEDNESDAY, FRIDAY));
        Volunteer daniel = add("Daniel Busch", "(954) 555-0119", EnumSet.of(TUESDAY, THURSDAY, SATURDAY));
        Volunteer breno = add("Breno Engelsdorf", "(954) 555-0164", EnumSet.allOf(DayOfWeek.class));
        Volunteer josh = add("Josh Corallo", "(954) 555-0133", EnumSet.of(FRIDAY, SATURDAY));
        Volunteer luke = add("Luke Gonzalez", "(954) 555-0108", EnumSet.of(SUNDAY));
        add("Walker Harris", "(954) 555-0175", EnumSet.of(MONDAY, TUESDAY));
        add("Chase Clary", "(954) 555-0151", EnumSet.of(WEDNESDAY, SATURDAY, SUNDAY));

        LocalDate today = LocalDate.now();
        Opportunity pantry = new Opportunity("Food Pantry Sorting", today.plusDays(3),
                "Feeding South Florida", "3 hours", 6);
        pantry.confirm(nicholas);
        pantry.confirm(breno);
        pantry.confirm(josh);

        Opportunity beach = new Opportunity("Beach Cleanup", today.plusDays(9),
                "Fort Lauderdale Beach", "2 hours", 10);
        beach.confirm(daniel);
        beach.confirm(luke);

        Opportunity reading = new Opportunity("Reading Buddies", today.plusDays(14),
                "Broward County Library", "1.5 hours", 4);
        reading.confirm(avi);

        Opportunity drive = new Opportunity("Coat Drive", today.plusDays(21),
                "Community Center", "4 hours", 8);

        opportunities.addAll(pantry, beach, reading, drive);
    }

    private Volunteer add(String name, String phone, EnumSet<DayOfWeek> days) {
        Volunteer v = new Volunteer(name, phone, days);
        volunteers.add(v);
        return v;
    }
}
