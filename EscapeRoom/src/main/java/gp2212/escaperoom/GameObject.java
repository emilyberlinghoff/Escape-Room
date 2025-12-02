package gp2212.escaperoom;

import java.util.*;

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
 * Attributes are stored as a map of key â†’ boolean flags,
 * allowing flexible rule-based puzzles such as:
 *     if (item.hasAttribute("sharp")) allow "cut"
 *     if (item.hasAttribute("reflective")) allow "reflect light"
 */
public class GameObject {

    private final String id;            // Unique identifier
    private String name;                // Display name
    private String description;         // Long description
    private boolean canBePicked;        // can be picked up or not

    // Arbitrary attributes like â€œsharpâ€, â€œhotâ€, â€œheavyâ€, â€œflammableâ€
    private final Map<String, Boolean> attributes = new HashMap<>();

    // Objects contained within this object (for containers like chests, boxes, etc.)
    private final List<GameObject> containedObjects = new ArrayList<>();

    // Flag to track if this container has been opened/examined
    private boolean hasBeenExamined = false;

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

    // -------------------------------------------------------------------------
    // Container functionality
    // -------------------------------------------------------------------------

    /**
     * Add an object to be contained within this object.
     * Used for containers like chests, boxes, picture frames, etc.
     */
    public void addContainedObject(GameObject obj) {
        if (obj != null) {
            containedObjects.add(obj);
        }
    }

    /**
     * Returns all objects contained within this object.
     */
    public List<GameObject> getContainedObjects() {
        return new ArrayList<>(containedObjects);
    }

    /**
     * Removes and returns all contained objects.
     * Used when examining a container to reveal hidden items.
     */
    public List<GameObject> removeAllContainedObjects() {
        List<GameObject> items = new ArrayList<>(containedObjects);
        containedObjects.clear();
        return items;
    }

    /**
     * Check if this object has been examined/opened.
     */
    public boolean hasBeenExamined() {
        return hasBeenExamined;
    }

    /**
     * Mark this object as having been examined/opened.
     */
    public void markAsExamined() {
        this.hasBeenExamined = true;
    }

    /**
     * Check if this object contains other objects.
     */
    public boolean isContainer() {
        return !containedObjects.isEmpty();
    }


    /**
     * Utility for debugging or UI purposes.
     */
    @Override
    public String toString() {
        return String.format("%s (%s): %s", name, id, description);
    }
}
