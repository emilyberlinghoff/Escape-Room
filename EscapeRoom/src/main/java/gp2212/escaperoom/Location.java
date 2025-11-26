package gp2212.escaperoom;

import java.util.Collections;
import java.util.List;

/**
 * Very small placeholder implementation of a Location.
 *
 * Exists so GameEngine + GameUi can compile.
 */
public class Location {

    private final String id;
    private final String name;
    private final String longDescription;
    private final boolean endingLocation;

    public Location(String id, String name, String longDescription, boolean endingLocation) {
        this.id = id;
        this.name = name;
        this.longDescription = longDescription;
        this.endingLocation = endingLocation;
    }

    public String getId() { return id; }

    public String getName() { return name; }

    public String getLongDescription() { return longDescription; }

    public boolean isEndingLocation() { return endingLocation; }

    public Connection getConnection(String direction) {
        // No real map yet; always "no connection".
        return null;
    }

    public List<Character> getCharacters() {
        // No characters by default.
        return Collections.emptyList();
    }
}
