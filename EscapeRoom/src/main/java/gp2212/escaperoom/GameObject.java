package gp2212.escaperoom;

import java.util.*;

/**
 * Base class for all entities that exist in the game world.
 * 
 * <p>This class represents the fundamental building block of the Escape Room game,
 * serving as the base for items (pickable or not), characters, and the player.
 * GameObjects provide a flexible system for defining interactive elements within
 * the game environment.</p>
 * 
 * <h2>Core Features:</h2>
 * <ul>
 *   <li><strong>Unique Identification:</strong> Each object has a stable ID for save/load operations</li>
 *   <li><strong>Descriptive Properties:</strong> Name and description for player interaction</li>
 *   <li><strong>Attribute System:</strong> Flexible key-value pairs for rule-based puzzles</li>
 *   <li><strong>Container Support:</strong> Objects can contain other objects (chests, boxes, etc.)</li>
 * </ul>
 * 
 * <h2>Attribute System:</h2>
 * <p>Attributes are stored as a map of string keys to boolean flags, enabling
 * flexible rule-based puzzles. Examples include:</p>
 * <pre>
 *     if (item.hasAttribute("sharp")) allow "cut"
 *     if (item.hasAttribute("reflective")) allow "reflect light"
 *     if (item.hasAttribute("heavy")) allow "break glass"
 * </pre>
 * 
 * <h2>Container Functionality:</h2>
 * <p>Objects can act as containers, holding other GameObjects. When examined,
 * contained objects can be revealed to the player. This supports puzzle mechanics
 * like finding hidden keys behind picture frames or notes under bowls.</p>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see Character
 * @see Player
 * @see Location
 */
public class GameObject {

    /** 
     * Unique identifier for this object.
     * Used for save/load operations and rule matching.
     */
    private final String id;
    
    /** 
     * Display name shown to the player.
     * This is the human-readable name used in game output.
     */
    private String name;
    
    /** 
     * Long description shown when examining the object.
     * Provides detailed information about the object's appearance and hints.
     */
    private String description;
    
    /** 
     * Flag indicating whether this object can be picked up by the player.
     * If true, the object can be added to the player's inventory.
     */
    private boolean canBePicked;

    /** 
     * Arbitrary attributes like sharp, hot, heavy, flammable.
     * Used for attribute-based rule matching in puzzles.
     */
    private final Map<String, Boolean> attributes = new HashMap<>();

    /** 
     * Objects contained within this object (for containers like chests, boxes, etc.).
     * These objects can be revealed when the container is examined.
     */
    private final List<GameObject> containedObjects = new ArrayList<>();

    /** 
     * Flag to track if this container has been opened/examined.
     * Prevents contained objects from being revealed multiple times.
     */
    private boolean hasBeenExamined = false;

    /**
     * Constructs a new GameObject with the specified properties.
     * 
     * <p>Creates a game object with a unique identifier, display name, description,
     * and pickup capability. The object starts with no attributes and no contained
     * objects.</p>
     * 
     * @param id          unique stable identifier for this object; must not be null
     * @param name        display name shown to the player; must not be null
     * @param description long description shown when examining; must not be null
     * @param canBePicked whether this object can be picked up by the player
     * @throws NullPointerException if id, name, or description is null
     */
    public GameObject(String id, String name, String description, boolean canBePicked) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.description = Objects.requireNonNull(description, "description must not be null");
        this.canBePicked = canBePicked;
    }

    // -------------------------------------------------------------------------
    // Identity Methods
    // -------------------------------------------------------------------------

    /**
     * Returns the unique identifier for this object.
     * 
     * <p>The ID is stable across save/load operations and is used for
     * rule matching and object lookup.</p>
     * 
     * @return the unique identifier string
     */
    public String getId() {
        return id;
    }

    // -------------------------------------------------------------------------
    // Naming and Description Methods
    // -------------------------------------------------------------------------

    /**
     * Returns the display name of this object.
     * 
     * <p>This is the human-readable name shown to the player in
     * game output, inventory lists, and room descriptions.</p>
     * 
     * @return the display name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the display name of this object.
     * 
     * @param name the new display name; must not be null
     * @throws NullPointerException if name is null
     */
    public void setName(String name) {
        this.name = Objects.requireNonNull(name, "name must not be null");
    }

    /**
     * Returns the long description of this object.
     * 
     * <p>This description is shown when the player examines the object
     * and should provide detailed information about its appearance,
     * potential uses, or hints for puzzles.</p>
     * 
     * @return the description text
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the long description of this object.
     * 
     * @param description the new description text; must not be null
     * @throws NullPointerException if description is null
     */
    public void setDescription(String description) {
        this.description = Objects.requireNonNull(description, "description must not be null");
    }

    /**
     * Checks whether this object can be picked up by the player.
     * 
     * <p>Objects that cannot be picked up (like furniture, doors, or
     * fixed fixtures) remain in their location and can only be
     * interacted with in place.</p>
     * 
     * @return {@code true} if the object can be added to inventory;
     *         {@code false} otherwise
     */
    public boolean canBePickedUp() {
        return canBePicked;
    }

    // -------------------------------------------------------------------------
    // Attribute Methods
    // -------------------------------------------------------------------------

    /**
     * Assigns or changes an attribute flag on this object.
     * 
     * <p>Attributes are used for rule-based puzzle mechanics. Common
     * attributes include "sharp", "heavy", "hot", "reflective", etc.</p>
     * 
     * <p>Example usage:</p>
     * <pre>
     *     knife.setAttribute("sharp", true);
     *     rock.setAttribute("heavy", true);
     *     torch.setAttribute("hot", true);
     * </pre>
     * 
     * @param key   the attribute name (case-insensitive)
     * @param value the boolean value to set
     */
    public void setAttribute(String key, boolean value) {
        attributes.put(key.toLowerCase(), value);
    }

    /**
     * Checks whether this object has a specific attribute.
     * 
     * <p>Attribute lookup is case-insensitive. This method is used
     * by UseRules to determine if an object can perform certain actions.</p>
     * 
     * @param key the attribute name to check (case-insensitive)
     * @return {@code true} if the object has the attribute set to true;
     *         {@code false} otherwise
     */
    public boolean hasAttribute(String key) {
        return attributes.getOrDefault(key.toLowerCase(), false);
    }

    /**
     * Returns the entire attribute map for this object.
     * 
     * <p>This method is primarily used for saving/loading game state
     * and for debugging purposes.</p>
     * 
     * @return a map of attribute names to boolean values
     */
    public Map<String, Boolean> getAttributes() {
        return attributes;
    }

    // -------------------------------------------------------------------------
    // Container Functionality Methods
    // -------------------------------------------------------------------------

    /**
     * Adds an object to be contained within this object.
     * 
     * <p>Used for containers like chests, boxes, picture frames, etc.
     * Contained objects are revealed when this object is examined
     * for the first time.</p>
     * 
     * @param obj the object to add as contained; if null, no action is taken
     */
    public void addContainedObject(GameObject obj) {
        if (obj != null) {
            containedObjects.add(obj);
        }
    }

    /**
     * Returns a copy of all objects contained within this object.
     * 
     * <p>Returns a new list to prevent external modification of the
     * internal container state.</p>
     * 
     * @return a new list containing all contained objects
     */
    public List<GameObject> getContainedObjects() {
        return new ArrayList<>(containedObjects);
    }

    /**
     * Removes and returns all contained objects.
     * 
     * <p>Used when examining a container to reveal hidden items.
     * After calling this method, the container will be empty.</p>
     * 
     * @return a list of all previously contained objects
     */
    public List<GameObject> removeAllContainedObjects() {
        List<GameObject> items = new ArrayList<>(containedObjects);
        containedObjects.clear();
        return items;
    }

    /**
     * Checks if this object has been examined or opened.
     * 
     * <p>Used to prevent revealing contained objects multiple times.</p>
     * 
     * @return {@code true} if this object has been examined;
     *         {@code false} otherwise
     */
    public boolean hasBeenExamined() {
        return hasBeenExamined;
    }

    /**
     * Marks this object as having been examined or opened.
     * 
     * <p>After calling this method, contained objects will not be
     * revealed again on subsequent examinations.</p>
     */
    public void markAsExamined() {
        this.hasBeenExamined = true;
    }

    /**
     * Checks if this object contains other objects.
     * 
     * @return {@code true} if this object has contained objects;
     *         {@code false} otherwise
     */
    public boolean isContainer() {
        return !containedObjects.isEmpty();
    }

    /**
     * Returns a string representation of this object for debugging.
     * 
     * @return a formatted string with name, id, and description
     */
    @Override
    public String toString() {
        return String.format("%s (%s): %s", name, id, description);
    }
}