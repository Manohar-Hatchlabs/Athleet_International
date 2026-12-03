package com.athleet.academy.drill.service;

import com.athleet.academy.drill.domain.ActivityCategory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** One academy's categories as a tree, built from a single read. */
public final class CategoryTree {

    public static final int MAX_LEVELS = 4;
    public static final int MAX_CATEGORIES = 500;
    private static final String SEPARATOR = " › ";

    private final Map<UUID, ActivityCategory> byId = new LinkedHashMap<>();
    private final Map<UUID, List<ActivityCategory>> children = new HashMap<>();
    private final List<ActivityCategory> roots = new ArrayList<>();

    public CategoryTree(List<ActivityCategory> categories) {
        categories.forEach(this::add);
    }

    public void add(ActivityCategory c) {
        byId.put(c.getId(), c);
        if (c.getParentId() == null) {
            roots.add(c);
        } else {
            children.computeIfAbsent(c.getParentId(), k -> new ArrayList<>()).add(c);
        }
    }

    public int size() {
        return byId.size();
    }

    public Optional<ActivityCategory> find(UUID id) {
        return Optional.ofNullable(byId.get(id));
    }

    /** The category and everything above it, top first. */
    public List<ActivityCategory> lineage(ActivityCategory c) {
        List<ActivityCategory> line = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        for (ActivityCategory at = c; at != null && seen.add(at.getId()); at = byId.get(at.getParentId())) {
            line.add(0, at);
        }
        return line;
    }

    /** "Age › U10", or null when there is no such category. */
    public String path(UUID id) {
        ActivityCategory c = id == null ? null : byId.get(id);
        return c == null ? null : String.join(SEPARATOR, lineage(c).stream().map(ActivityCategory::getName).toList());
    }

    /** 1 for a top-level category. */
    public int level(ActivityCategory c) {
        return lineage(c).size();
    }

    /** How many levels the category and its sub-categories span. */
    public int height(UUID id) {
        return 1 + children.getOrDefault(id, List.of()).stream().mapToInt(c -> height(c.getId())).max().orElse(0);
    }

    /** The category followed by everything under it, parents before their children. */
    public List<UUID> withDescendants(UUID id) {
        List<UUID> out = new ArrayList<>();
        out.add(id);
        for (int i = 0; i < out.size(); i++) {
            children.getOrDefault(out.get(i), List.of()).forEach(c -> out.add(c.getId()));
        }
        return out;
    }

    public boolean hasChildren(UUID id) {
        return !children.getOrDefault(id, List.of()).isEmpty();
    }

    /** The category with this name (case ignored) directly under {@code parentId}; null parent means the top level. */
    public Optional<ActivityCategory> child(UUID parentId, String name) {
        List<ActivityCategory> siblings = parentId == null ? roots : children.getOrDefault(parentId, List.of());
        String wanted = name.toLowerCase(Locale.ROOT);
        return siblings.stream().filter(c -> Objects.equals(c.getName().toLowerCase(Locale.ROOT), wanted)).findFirst();
    }

    /** Every category in reading order: each one followed by its sub-categories. */
    public List<ActivityCategory> inOrder() {
        List<ActivityCategory> out = new ArrayList<>();
        walk(roots, out);
        return out;
    }

    private void walk(List<ActivityCategory> level, List<ActivityCategory> out) {
        level.stream()
                .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
                .forEach(c -> {
                    out.add(c);
                    walk(children.getOrDefault(c.getId(), List.of()), out);
                });
    }
}
