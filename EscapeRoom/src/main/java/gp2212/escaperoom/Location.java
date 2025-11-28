package gp2212.escaperoom;

import java.util.Collections;
import java.util.List;
import java.util.Map;

// Represents a room/location in the escape room world.
public class Location {

    private final String id;
    private final String name;
    private final String longDescription;
    private final boolean endingLocation;

    // Characters currently in this location.
    private final List<Character> characters;

    // Objects currently in this location.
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
                : List.copyOf(characters);

        this.objects = objects == null
                ? Collections.emptyList()
                : List.copyOf(objects);

        this.connections = connections == null
                ? Collections.emptyMap()
                : Map.copyOf(connections);
    }

    public String getId() { return id; }

    public String getName() { return name; }

    public String getLongDescription() { return longDescription; }

    public boolean isEndingLocation() { return endingLocation; }

    // All characters here
    public List<Character> getCharacters() { return characters; }

    // All objects here
    public List<GameObject> getObjects() { return objects; }

    // Map of all exits from this room
    public Map<String, Connection> getConnections() { return connections; }

    // Get a connection for a direction.
    public Connection getConnection(String direction) {
        if (direction == null || connections.isEmpty()) {
            return null;
        }
        return connections.get(direction.toLowerCase());
    }

    // Finds an object in this location by its name
     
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
}
