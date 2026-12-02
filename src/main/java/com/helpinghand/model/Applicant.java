package com.helpinghand.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Someone who filled out the recruiting form and is waiting for a manager to review them. */
public class Applicant {

    private final String fullName;
    private final LocalDate dateOfBirth;
    private final String email;
    private final String phone;
    private final LocalDateTime submitted;

    public Applicant(String fullName, LocalDate dateOfBirth, String email, String phone, LocalDateTime submitted) {
        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.email = email;
        this.phone = phone;
        this.submitted = submitted;
    }

    public String getFullName() { return fullName; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public LocalDateTime getSubmitted() { return submitted; }

    /** Turns an approved applicant into a volunteer. Availability is set later from the roster. */
    public Volunteer toVolunteer() {
        Volunteer v = new Volunteer(fullName, phone, null);
        v.setEmail(email);
        return v;
    }
}
