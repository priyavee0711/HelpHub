package com.helphub.model;

/** The three kinds of account. */
public enum Role {
    ORGANISATION("Organisation"), DONOR("Donor"), VOLUNTEER("Volunteer");

    private final String label;
    Role(String label) { this.label = label; }
    public String getLabel() { return label; }
}
