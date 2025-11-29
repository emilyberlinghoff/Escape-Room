package gp2212.escaperoom;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Base class for all entities that exist in the game world:
 *  - Items (pickable or not)
 *  - Characters
 *  - Player (which may extend Character)
 *
 * GameObjects have:
 *  - a unique ID (stable across save/load)
 *  - a name
 *  - a description
 *  - attributes (e.g., sharp, hot, reflective)
 *
 * Attributes are stored as a map of key → boolean flags,
 * allowing flexible rule-based puzzles such as:
 *     if (item.hasAttribute("sharp")) allow "cut"
 *     if (item.hasAttribute("reflective")) allow "reflect light"
 */
public abstract class GameObject {

    private final String id;            // Unique identifier
    private String name;                // Display name
    private String description;         // Long description
    private boolean canBePicked;        // can be picked up or not

    // Arbitrary attributes like “sharp”, “hot”, “heavy”, “flammable”
    private final Map<String, Boolean> attributes = new HashMap<>();

    /**
     * Constructor.
     * @param id unique stable ID
     * @param name display name
     * @param description long description
     * @param canBePicked whether it can be picked up
     */
    public GameObject(String id, String name, String description, boolean canBePicked) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.description = Objects.requireNonNull(description, "description must not be null");
        this.canBePicked = canBePicked;
    }

    // -------------------------------------------------------------------------
    // Identity
    // -------------------------------------------------------------------------

    public String getId() {
        return id;
    }

    // -------------------------------------------------------------------------
    // Naming & description
    // -------------------------------------------------------------------------

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name, "name must not be null");
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = Objects.requireNonNull(description, "description must not be null");
    }

    public boolean canBePickedUp() {
        return canBePicked;
    }

    // -------------------------------------------------------------------------
    // Attributes
    // -------------------------------------------------------------------------

    /**
     * Assign or change an attribute flag.
     * e.g., setAttribute("sharp", true)
     *       setAttribute("heavy", false)
     */
    public void setAttribute(String key, boolean value) {
        attributes.put(key.toLowerCase(), value);
    }

    /**
     * Check whether the object has an attribute (case-insensitive).
     */
    public boolean hasAttribute(String key) {
        return attributes.getOrDefault(key.toLowerCase(), false);
    }

    /**
     * Returns the entire attribute map (for saving/loading).
     */
    public Map<String, Boolean> getAttributes() {
        return attributes;
    }

    /**
     * Utility for debugging or UI purposes.
     */
    @Override
    public String toString() {
        return String.format("%s (%s): %s", name, id, description);
    }
}
