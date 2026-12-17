package com.helphub.service;

/** One small statistic card on the dashboard. */
public class Stat {
    private final String label;
    private final String value;
    private final String hint;

    public Stat(String label, String value, String hint) {
        this.label = label;
        this.value = value;
        this.hint = hint;
    }
    public String getLabel() { return label; }
    public String getValue() { return value; }
    public String getHint() { return hint; }
}
