package io.github.raphaelgeiling.hausstudio.core.model;

import java.util.Set;
import java.util.UUID;

/** Building element of a storey, such as a wall. */
public interface Element {

    UUID id();

    /** Ids of the corners this element is attached to. */
    Set<UUID> cornerIds();
}
