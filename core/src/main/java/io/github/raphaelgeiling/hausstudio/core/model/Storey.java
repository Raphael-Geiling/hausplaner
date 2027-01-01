package io.github.raphaelgeiling.hausstudio.core.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Level of the building with its corners and elements. Every change returns a new storey. */
public final class Storey {

    private final Map<UUID, Corner> corners;
    private final Map<UUID, Element> elements;

    private Storey(Map<UUID, Corner> corners, Map<UUID, Element> elements) {
        this.corners = corners;
        this.elements = elements;
    }

    public static Storey empty() {
        return new Storey(Map.of(), Map.of());
    }

    /** Adds the corner or replaces the one with the same id. */
    public Storey with(Corner corner) {
        return new Storey(copyWith(corners, corner.id(), corner), elements);
    }

    /** Adds the element or replaces the one with the same id. Its corners must already exist. */
    public Storey with(Element element) {
        element.cornerIds().forEach(this::corner);
        return new Storey(corners, copyWith(elements, element.id(), element));
    }

    public Corner corner(UUID id) {
        Corner corner = corners.get(id);
        if (corner == null) {
            throw new IllegalArgumentException("Storey has no corner " + id);
        }
        return corner;
    }

    /** Returns all elements of one kind in the order they were added. */
    public <T extends Element> List<T> elements(Class<T> type) {
        return elements.values().stream().filter(type::isInstance).map(type::cast).toList();
    }

    private static <T> Map<UUID, T> copyWith(Map<UUID, T> entries, UUID id, T entry) {
        Map<UUID, T> copy = new LinkedHashMap<>(entries);
        copy.put(id, entry);
        return copy;
    }
}
