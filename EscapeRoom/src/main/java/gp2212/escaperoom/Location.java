package gp2212.escaperoom;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Represents a room or location in the Escape Room game world.
 * 
 * <p>Locations are the fundamental spatial units of the game. Each location
 * contains objects, characters, and connections to other locations. The player
 * navigates through locations to explore the game world and solve puzzles.</p>
 * 
 * <h2>Location Components:</h2>
 * <ul>
 *   <li><strong>Objects:</strong> Interactive items that can be examined, picked up, or used</li>
 *   <li><strong>Characters:</strong> NPCs that the player can talk to and interact with</li>
 *   <li><strong>Connections:</strong> Paths to other locations (may be locked)</li>
 *   <li><strong>Description:</strong> Text describing the location to the player</li>
 * </ul>
 * 
 * <h2>Dynamic State:</h2>
 * <p>A location's state changes during gameplay as objects are picked up,
 * dropped, or created through puzzle solutions. The {@link #getCurrentDescription()}
 * method provides an up-to-date view of the location including all present
 * objects and characters.</p>
 * 
 * <h2>Ending Locations:</h2>
 * <p>Some locations are designated as ending locations. When the player
 * enters an ending location, the game ends (either victory or defeat
 * depending on the specific location).</p>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see Connection
 * @see GameObject
 * @see Character
 * @see Player
 */
public class Location {

    /** Unique identifier for this location. */
    private final String id;
    
    /** Display name of the location. */
    private final String name;
    
    /** Full description shown when entering or examining the location. */
    private final String longDescription;
    
    /** Whether reaching this location ends the game. */
    private final boolean endingLocation;
    
    /** Path to the background image for this location (may be null). */
    private String imagePath;

    /** Characters currently present in this location. */
    private final List<Character> characters;

    /** Objects currently in this location (mutable for pickup/drop operations). */
    private final List<GameObject> objects;

    /** Exits from this location, keyed by direction ("north", "east", etc.). */
    private final Map<String, Connection> connections;

    /**
     * Constructs a new location with all properties.
     * 
     * @param id              unique identifier for this location
     * @param name            display name shown to the player
     * @param longDescription detailed description of the location
     * @param endingLocation  true if entering this location ends the game
     * @param characters      list of characters in this location (may be null)
     * @param objects         list of objects in this location (may be null)
     * @param connections     map of direction to connection (may be null)
     */
    public Location(String id,
                    String name,
                    String longDescription,
                    boolean endingLocation,
                    List<Character> characters,
                    List<GameObject> objects,
                    Map<String, Connection> connections) {

        this.id = id;
        this.name = name;
        this.longDescription = longDescription;
        this.endingLocation = endingLocation;

        this.characters = characters == null
                ? Collections.emptyList()
                : new ArrayList<>(characters);

        // Make a mutable copy so we can add/remove items
        this.objects = objects == null
                ? new ArrayList<>()
                : new ArrayList<>(objects);

        this.connections = connections == null
                ? Collections.emptyMap()
                : Map.copyOf(connections);
    }

    /**
     * Returns the unique identifier for this location.
     * 
     * @return the location ID
     */
    public String getId() { 
        return id; 
    }

    /**
     * Returns the display name of this location.
     * 
     * @return the location name
     */
    public String getName() { 
        return name; 
    }

    /**
     * Returns the static long description of this location.
     * 
     * <p>For a dynamic description including current objects and characters,
     * use {@link #getCurrentDescription()} instead.</p>
     * 
     * @return the base description text
     */
    public String getLongDescription() { 
        return longDescription; 
    }

    /**
     * Returns a dynamic description of the room including all currently present
     * objects and characters.
     * 
     * <p>This description updates automatically as objects are added or removed
     * from the location. It includes:</p>
     * <ul>
     *   <li>The base long description</li>
     *   <li>List of visible objects</li>
     *   <li>List of present characters</li>
     *   <li>Available exits</li>
     * </ul>
     * 
     * @return a formatted string describing the current state of the location
     */
    public String getCurrentDescription() {
        StringBuilder description = new StringBuilder();
        description.append(longDescription);

        // List objects in the room
        if (!objects.isEmpty()) {
            description.append("\n\nYou can see:");
            for (GameObject obj : objects) {
                if (obj != null) {
                    description.append("\n  - ").append(obj.getName());
                }
            }
        }

        // List characters in the room
        if (!characters.isEmpty()) {
            description.append("\n\nAlso here:");
            for (Character character : characters) {
                if (character != null) {
                    description.append("\n  - ").append(character.getName());
                }
            }
        }

        // List exits
        if (!connections.isEmpty()) {
            description.append("\n\nExits:");
            for (String direction : connections.keySet()) {
                description.append("\n  - ").append(direction);
            }
        }

        return description.toString();
    }

    /**
     * Checks if this is an ending location.
     * 
     * <p>When the player enters an ending location, the game ends.
     * This could be a victory condition (freedom) or defeat (death).</p>
     * 
     * @return {@code true} if this location ends the game; {@code false} otherwise
     */
    public boolean isEndingLocation() { 
        return endingLocation; 
    }

    /**
     * Returns an unmodifiable list of characters in this location.
     * 
     * @return immutable view of the characters list
     */
    public List<Character> getCharacters() { 
        return Collections.unmodifiableList(characters); 
    }

    /**
     * Finds a character in this location by name.
     * 
     * <p>Name matching is case-insensitive.</p>
     * 
     * @param name the character name to search for
     * @return the matching character, or {@code null} if not found
     */
    public Character getCharacterByName(String name) {
        if (name == null || characters.isEmpty()) {
            return null;
        }
        for (Character c : characters) {
            if (c != null && name.equalsIgnoreCase(c.getName())) {
                return c;
            }
        }
        return null;
    }

    /**
     * Returns an unmodifiable list of objects in this location.
     * 
     * @return immutable view of the objects list
     */
    public List<GameObject> getObjects() { 
        return Collections.unmodifiableList(objects); 
    }

    /**
     * Returns the map of all connections (exits) from this location.
     * 
     * @return map of direction names to Connection objects
     */
    public Map<String, Connection> getConnections() { 
        return connections; 
    }

    /**
     * Gets a connection for the specified direction.
     * 
     * <p>Direction matching is case-insensitive.</p>
     * 
     * @param direction the direction to look up (e.g., "north", "south")
     * @return the Connection object, or {@code null} if no connection exists
     */
    public Connection getConnection(String direction) {
        if (direction == null || connections.isEmpty()) {
            return null;
        }
        return connections.get(direction.toLowerCase());
    }

    /**
     * Finds an object in this location by its name.
     * 
     * <p>Name matching is case-insensitive.</p>
     * 
     * @param name the object name to search for
     * @return the matching object, or {@code null} if not found
     */
    public GameObject getObjectByName(String name) {
        if (name == null || objects.isEmpty()) {
            return null;
        }
        for (GameObject obj : objects) {
            if (obj != null && name.equalsIgnoreCase(obj.getName())) {
                return obj;
            }
        }
        return null;
    }

    /**
     * Removes the first object whose name matches the given name.
     * 
     * <p>Name matching is case-insensitive.</p>
     * 
     * @param name the object name to remove
     * @return {@code true} if an object was removed; {@code false} otherwise
     */
    public boolean removeObjectByName(String name) {
        if (name == null || objects.isEmpty()) {
            return false;
        }
        for (GameObject obj : objects) {
            if (obj != null && name.equalsIgnoreCase(obj.getName())) {
                objects.remove(obj);
                return true;
            }
        }
        return false;
    }

    /**
     * Removes a specific object instance from this location.
     * 
     * @param obj the object to remove
     * @return {@code true} if the object was removed; {@code false} otherwise
     */
    public boolean removeObject(GameObject obj) {
        if (obj == null) {
            return false;
        }
        return objects.remove(obj);
    }

    /**
     * Adds an object to this location.
     * 
     * <p>Used when dropping items or when puzzle solutions create new objects.</p>
     * 
     * @param obj the object to add; if null, no action is taken
     */
    public void addObject(GameObject obj) {
        if (obj != null) {
            objects.add(obj);
        }
    }

    /**
     * Removes a character from this location.
     * 
     * <p>Used when a character is killed or leaves the location.</p>
     * 
     * @param character the character to remove
     * @return {@code true} if the character was removed; {@code false} otherwise
     */
    public boolean removeCharacter(Character character) {
        if (character == null) {
            return false;
        }
        return characters.remove(character);
    }

    /**
     * Returns the path to the background image for this location.
     * 
     * @return the image path, or {@code null} if no image is set
     */
    public String getImagePath() {
        return imagePath;
    }

    /**
     * Sets the path to the background image for this location.
     * 
     * @param imagePath the image path (may be null)
     */
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}
