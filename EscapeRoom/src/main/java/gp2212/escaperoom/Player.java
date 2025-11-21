package game.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the player in the point-and-click adventure game.
 *
 * This class tracks all player-specific state, including:
 *     The player's current location in the game world.
 *     The player's inventory (objects they have picked up).
 *     The number of turns the player has taken.
 *
 * The Player does NOT directly handle command execution logic or UI updates.
 * Those are handled by the GameEngine and the GUI (JavaFX) layer.
 *
 * The Player class closely follows the requirements in the project
 * specification:
 *     Inventory must only contain objects that are marked as pick-up-able.
 *     Turns increment each time the user performs any command.
 *     Current location must be tracked so the engine can update the view.
 */
public class Player {

    /** The location the player is currently in. */
    private Location currentLocation;

    /** List of objects currently in the player's inventory. */
    private final List<GameObject> inventory;

    /** Number of turns taken so far. */
    private int turnCount;

    /** Name of the player. */
    private String name;

    /**
     * Constructs a new Player with an empty inventory and zero turns.
     *
     * @param startingLocation the initial location where the player begins
     */
    public Player(Location startingLocation) {
        this.currentLocation = startingLocation;
        this.inventory = new ArrayList<>();
        this.turnCount = 0;
    }


    /**
     * Gets the current location of the player.
     *
     * @return the player's current Location
     */
    public Location getCurrentLocation() {
        return currentLocation;
    }

    /**
     * Moves the player to a new location.
     *
     * This does NOT increment turn count; the GameEngine is responsible
     * for incrementing turns whenever a command is executed.
     *
     * @param newLocation the destination location
     */
    public void setCurrentLocation(Location newLocation) {
        this.currentLocation = newLocation;
    }

    /**
     * Gets the name of the player
     *
     * @return the name of the current player
     */
    public String getName() {return this.name;}


    /**
     * Returns the player's inventory as an unmodifiable list.
     *
     * @return list of GameObject items in inventory
     */
    public List<GameObject> getInventory() {
        return List.copyOf(inventory);
    }

    /**
     * Adds an object to the player's inventory.
     *
     * This should only be called after verifying the object:
     *
     *     exists in the current location
     *     is pick-up-able (not fixed)
     *
     * @param obj the GameObject to add
     */
    public void addToInventory(GameObject obj) {
        inventory.add(obj);
    }

    /**
     * Removes an object from the player's inventory.
     *
     * @param obj the GameObject to remove
     * @return true if the object was removed, false if it was not found
     */
    public boolean removeFromInventory(GameObject obj) {
        return inventory.remove(obj);
    }

    /**
     * Checks whether a specific object is in the player's inventory.
     *
     * @param name the unique name of the object
     * @return true if the object is in inventory, false otherwise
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
     * Retrieves an object from inventory by name.
     *
     * @param name the object's unique name
     * @return the matching GameObject, or null if not found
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
     * Increments the player's turn count by 1.
     *
     * <p>This is called by GameEngine after any command executes.</p>
     */
    public void incrementTurnCount() {
        turnCount++;
    }

    /**
     * Gets the number of turns taken by the player.
     *
     * @return turn count
     */
    public int getTurnCount() {
        return turnCount;
    }

    /**
     * Resets the player's state to begin a new game.
     *
     * <p>Inventory is cleared, turn count is set to zero,
     * and the location is set to the specified starting location.</p>
     *
     * @param startingLocation the location the player should restart in
     */
    public void reset(Location startingLocation) {
        inventory.clear();
        turnCount = 0;
        this.currentLocation = startingLocation;
    }
}