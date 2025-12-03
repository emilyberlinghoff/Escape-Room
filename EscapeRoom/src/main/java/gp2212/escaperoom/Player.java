package gp2212.escaperoom;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents the player character in the Escape Room game.
 * 
 * <p>The Player class manages the player's state including their current
 * location, inventory of collected items, turn count, and optional name.
 * This is the central entity that the user controls throughout the game.</p>
 * 
 * <h2>Player State:</h2>
 * <ul>
 *   <li><strong>Location:</strong> The room/area where the player currently is</li>
 *   <li><strong>Inventory:</strong> Collection of objects the player has picked up</li>
 *   <li><strong>Turn Count:</strong> Number of actions taken (for turn-limited games)</li>
 *   <li><strong>Name:</strong> Optional player name for personalization</li>
 * </ul>
 * 
 * <h2>Inventory System:</h2>
 * <p>The player can carry multiple objects in their inventory. Objects can be
 * added (picked up), removed (dropped or used), and searched by name. The
 * inventory is essential for puzzle-solving as many interactions require
 * having specific items.</p>
 * 
 * <h2>Movement:</h2>
 * <p>Player movement between locations is managed by the {@link GameEngine}
 * through the {@link GoCommand}. The player's current location determines
 * what objects and characters they can interact with.</p>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see Location
 * @see GameObject
 * @see GameEngine
 */
public class Player {

    /** 
     * The location the player is currently in.
     * Determines available interactions and visible objects/characters.
     */
    private Location currentLocation;

    /** 
     * Objects the player is carrying.
     * Items are added via PickUpCommand and removed via DropCommand or UseCommand.
     */
    private final List<GameObject> inventory = new ArrayList<>();

    /** 
     * Number of turns taken so far.
     * Used for turn-limited gameplay mechanics.
     */
    private int turnCount;

    /** 
     * Name of the player (for flavor and personalization).
     * Defaults to "Player" if not set.
     */
    private String name = "Player";

    /**
     * Constructs a new player starting at the given location.
     * 
     * <p>The player begins with an empty inventory and zero turn count.
     * The starting location should be the designated entry point of
     * the game scenario.</p>
     * 
     * @param startingLocation the initial location for the player; must not be null
     * @throws NullPointerException if startingLocation is null
     */
    public Player(Location startingLocation) {
        this.currentLocation = Objects.requireNonNull(startingLocation);
    }

    // ---------------- Location Methods ----------------

    /**
     * Returns the location the player is currently in.
     * 
     * @return the current location
     */
    public Location getCurrentLocation() {
        return currentLocation;
    }

    /**
     * Sets the player's current location.
     * 
     * <p>This method is typically called by the {@link GameEngine} when
     * processing movement commands. It does not perform any validation
     * of connections between locations.</p>
     * 
     * @param location the new location; must not be null
     * @throws NullPointerException if location is null
     */
    public void setCurrentLocation(Location location) {
        this.currentLocation = Objects.requireNonNull(location);
    }

    // ---------------- Inventory Methods ----------------

    /**
     * Returns an unmodifiable view of the player's inventory.
     * 
     * <p>The returned list is a copy and cannot be used to modify
     * the actual inventory. Use {@link #addToInventory(GameObject)}
     * and {@link #removeFromInventory(GameObject)} to modify inventory.</p>
     * 
     * @return an immutable copy of the inventory list
     */
    public List<GameObject> getInventory() {
        return List.copyOf(inventory);
    }

    /**
     * Adds an object to the player's inventory.
     * 
     * <p>This method does not check if the object can be picked up;
     * that validation should be done by the calling command.</p>
     * 
     * @param obj the object to add to inventory; must not be null
     * @throws NullPointerException if obj is null
     */
    public void addToInventory(GameObject obj) {
        inventory.add(Objects.requireNonNull(obj));
    }

    /**
     * Checks if the player has an object with the given name in their inventory.
     * 
     * <p>Name matching is case-insensitive.</p>
     * 
     * @param name the object name to search for
     * @return {@code true} if an object with that name is in inventory;
     *         {@code false} otherwise
     */
    public boolean hasInInventory(String name) {
        for (GameObject obj : inventory) {
            if (obj.getName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Retrieves an object from the inventory by name.
     * 
     * <p>Name matching is case-insensitive. Returns the first object
     * that matches if multiple objects have the same name.</p>
     * 
     * @param name the object name to search for
     * @return the matching object, or {@code null} if not found
     */
    public GameObject getInventoryObject(String name) {
        for (GameObject obj : inventory) {
            if (obj.getName().equalsIgnoreCase(name)) {
                return obj;
            }
        }
        return null;
    }

    /**
     * Removes an object from the player's inventory.
     * 
     * <p>Uses object reference equality for removal. The object
     * must be the exact instance that was previously added.</p>
     * 
     * @param obj the object to remove
     * @return {@code true} if the object was removed;
     *         {@code false} if it wasn't in the inventory
     */
    public boolean removeFromInventory(GameObject obj) {
        return inventory.remove(obj);
    }

    // ---------------- Turn Methods ----------------

    /**
     * Increments the turn count by one.
     * 
     * <p>Called after each action that counts as a turn.
     * Used for tracking progress in turn-limited games.</p>
     */
    public void incrementTurn() {
        turnCount++;
    }

    /**
     * Returns the number of turns taken so far.
     * 
     * @return the current turn count
     */
    public int getTurnCount() {
        return turnCount;
    }

    // ---------------- Name Methods ----------------

    /**
     * Returns the player's name.
     * 
     * @return the player's name (defaults to "Player")
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the player's name.
     * 
     * @param name the new name; must not be null
     * @throws NullPointerException if name is null
     */
    public void setName(String name) {
        this.name = Objects.requireNonNull(name);
    }

    // ---------------- Reset Method ----------------

    /**
     * Resets the player's state for a new game.
     * 
     * <p>Clears the inventory, resets the turn count to zero,
     * and moves the player to the specified starting location.
     * The player's name is preserved.</p>
     * 
     * @param startingLocation the new starting location; must not be null
     * @throws NullPointerException if startingLocation is null
     */
    public void reset(Location startingLocation) {
        inventory.clear();
        turnCount = 0;
        this.currentLocation = Objects.requireNonNull(startingLocation);
    }
}
