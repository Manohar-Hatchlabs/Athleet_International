package com.athleet.academy.request.domain;

import java.util.List;

/** What an item request can be raised for; the same list for every academy for now. */
public final class ItemRequestTypes {

    public static final List<String> ALL = List.of(
            "Equipment", "Uniform / Kit", "Training Supplies", "Maintenance", "Event", "Other");

    private ItemRequestTypes() {
    }
}
