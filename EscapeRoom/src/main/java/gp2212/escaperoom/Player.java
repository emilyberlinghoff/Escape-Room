package gp2212.escaperoom;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents the player in the Escape Room game.
 *
 * Tracks:
 *  - current location
 *  - inventory
 *  - turn count
 *  - player name
 */
public class Player {

    /** The location the player is currently in. */
    private Location currentLocation;

    /** Objects the player is carrying. */
    private final List<GameObject> inventory = new ArrayList<>();

    /** Number of turns taken so far. */
    private int turnCount;

    /** Name of the player (for flavour). */
    private String name = "Player";

    /**
     * Construct a new player starting at the given location.
     */
    public Player(Location startingLocation) {
        this.currentLocation = Objects.requireNonNull(startingLocation);
    }

    // ---------------- Location ----------------

    public Location getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(Location location) {
        this.currentLocation = Objects.requireNonNull(location);
    }

    // ---------------- Inventory ----------------

    /**
     * @return an unmodifiable view of the player's inventory.
     */
    public List<GameObject> getInventory() {
        return List.copyOf(inventory);
    }

    public void addToInventory(GameObject obj) {
        inventory.add(Objects.requireNonNull(obj));
    }

    public boolean hasInInventory(String name) {
        for (GameObject obj : inventory) {
            if (obj.getName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    public GameObject getInventoryObject(String name) {
        for (GameObject obj : inventory) {
            if (obj.getName().equalsIgnoreCase(name)) {
                return obj;
            }
        }
        return null;
    }

    // ---------------- Turns ----------------

    public void incrementTurn() {
        turnCount++;
    }

    public int getTurnCount() {
        return turnCount;
    }

    // ---------------- Name ----------------

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    // ---------------- Reset ----------------

    /**
     * Reset the player's state for a new game.
     */
    public void reset(Location startingLocation) {
        inventory.clear();
        turnCount = 0;
        this.currentLocation = Objects.requireNonNull(startingLocation);
    }
}
