package gp2212.escaperoom;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

// Represents a room/location in the escape room world.
public class Location {

    private final String id;
    private final String name;
    private final String longDescription;
    private final boolean endingLocation;
    private String imagePath;


    // Characters currently in this location.
    private final List<Character> characters;

    // Objects currently in this location (mutable list).
    private final List<GameObject> objects;

    // Exits from this location, keyed by direction "north", "east"...
    private final Map<String, Connection> connections;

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

        // make a mutable copy so we can add/remove items
        this.objects = objects == null
                ? new ArrayList<>()
                : new ArrayList<>(objects);

        this.connections = connections == null
                ? Collections.emptyMap()
                : Map.copyOf(connections);

    }

    public String getId() { return id; }

    public String getName() { return name; }

    public String getLongDescription() { return longDescription; }

    /**
     * Get a dynamic description of the room that includes all currently present objects and characters.
     * This updates as objects are added/removed from the room.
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

    public boolean isEndingLocation() { return endingLocation; }

    // All characters here
    public List<Character> getCharacters() { return Collections.unmodifiableList(characters); }

    // Finds a character in this location by name.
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

    // All objects here
    public List<GameObject> getObjects() { return Collections.unmodifiableList(objects); }

    // Map of all exits from this room
    public Map<String, Connection> getConnections() { return connections; }

    // Get a connection for a direction.
    public Connection getConnection(String direction) {
        if (direction == null || connections.isEmpty()) {
            return null;
        }
        return connections.get(direction.toLowerCase());
    }

    // public String getLocationImagePath() { return locationImagePath; }

    // Finds an object in this location by its name.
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

    //Remove the first object whose name matches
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

    // Remove a specific object instance from the location
    public boolean removeObject(GameObject obj) {
        if (obj == null) {
            return false;
        }
        return objects.remove(obj);
    }

    // Add an object into this location.
    public void addObject(GameObject obj) {
        if (obj != null) {
            objects.add(obj);
        }
    }

    // Remove a character from this location (used when character dies)
    public boolean removeCharacter(Character character) {
        if (character == null) {
            return false;
        }
        return characters.remove(character);
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
}
