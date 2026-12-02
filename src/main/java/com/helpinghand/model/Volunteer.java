package com.helpinghand.model;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** A volunteer on the roster: name, phone number, email and the days they are available. */
public class Volunteer {

    private String name;
    private String phone;
    private String email = "";
    private final Set<DayOfWeek> availability = EnumSet.noneOf(DayOfWeek.class);

    public Volunteer(String name, String phone, Set<DayOfWeek> availability) {
        this.name = name;
        this.phone = phone;
        setAvailability(availability);
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email == null ? "" : email; }

    public Set<DayOfWeek> getAvailability() { return availability; }

    public void setAvailability(Set<DayOfWeek> days) {
        availability.clear();
        if (days != null) availability.addAll(days);
    }

    public boolean isAvailableOn(DayOfWeek day) {
        return availability.contains(day);
    }

    /** Availability as short day names, e.g. "Mon, Wed, Sat". */
    public String getAvailabilityText() {
        if (availability.isEmpty()) return "Not set";
        if (availability.size() == 7) return "Every day";
        return availability.stream()
                .map(d -> d.getDisplayName(TextStyle.SHORT, Locale.US))
                .collect(Collectors.joining(", "));
    }

    @Override
    public String toString() { return name; }
}
