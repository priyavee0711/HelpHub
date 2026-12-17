package com.helphub.model;

/**
 * Status of a money or item contribution.
 * PLEDGED   = donor says they will give (NOT counted as received)
 * RECEIVED  = the organisation confirmed it actually arrived (counted)
 * CANCELLED = withdrawn (never counted)
 */
public enum ContributionStatus {
    PLEDGED("Pledged"), RECEIVED("Received"), CANCELLED("Cancelled");

    private final String label;
    ContributionStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
