package com.athleet.academy.common;

/** The age groups used by the dashboard and report filters. */
public enum AgeBand {

    UNDER_6("Under 6", 0, 5),
    AGE_6_8("6-8", 6, 8),
    AGE_9_11("9-11", 9, 11),
    AGE_12_14("12-14", 12, 14),
    AGE_15_17("15-17", 15, 17),
    ADULT("18+", 18, 200);

    private final String label;
    private final int from;
    private final int to;

    AgeBand(String label, int from, int to) {
        this.label = label;
        this.from = from;
        this.to = to;
    }

    public static AgeBand of(int age) {
        for (AgeBand band : values()) {
            if (age <= band.to) {
                return band;
            }
        }
        return ADULT;
    }

    public String label() { return label; }
    public int from() { return from; }
    public int to() { return to; }
}
