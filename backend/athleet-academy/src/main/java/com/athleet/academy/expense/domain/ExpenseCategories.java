package com.athleet.academy.expense.domain;

import java.util.List;

/** Categories offered when claiming an expense; the same list for every academy for now. */
public final class ExpenseCategories {

    public static final List<String> ALL = List.of(
            "Travel", "Equipment", "Food & Refreshments", "Training Supplies",
            "Utilities", "Maintenance", "Event", "Other");

    private ExpenseCategories() {
    }
}
