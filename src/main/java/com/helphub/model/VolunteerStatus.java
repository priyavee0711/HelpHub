package com.helphub.model;

/** REGISTERED = signed up, waiting for the organisation; CONFIRMED = counted as a volunteer. */
public enum VolunteerStatus {
    REGISTERED("Registered"), CONFIRMED("Confirmed"), CANCELLED("Cancelled");

    private final String label;
    VolunteerStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
