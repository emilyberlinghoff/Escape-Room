package gp2212.escaperoom;

import java.util.List;

/**
 * Command that lets the player inspect objects, characters, or the current room.
 * 
 * <p>The ExamineCommand (also aliased as "look") provides detailed descriptions
 * of game elements. It's a fundamental command for discovering clues, hidden
 * objects, and understanding the game environment.</p>
 * 
 * <h2>Usage Examples:</h2>
 * <pre>
 *     examine          - Describes the current room
 *     examine table    - Describes the table object
 *     examine guard    - Describes the guard character
 *     look bowl        - Same as examine (alias)
 * </pre>
 * 
 * <h2>Container Discovery:</h2>
 * <p>When examining a container object (like a chest, bowl, or picture frame)
 * for the first time, any hidden objects inside are revealed and added to
 * the current location. This is a key puzzle mechanic for finding keys,
 * notes, and other hidden items.</p>
 * 
 * <h2>Search Priority:</h2>
 * <p>The command searches for targets in this order:</p>
 * <ol>
 *   <li>Player's inventory (by name)</li>
 *   <li>Player's inventory (by ID)</li>
 *   <li>Current location objects (by name)</li>
 *   <li>Current location objects (by ID)</li>
 *   <li>Characters in the location (by name)</li>
 * </ol>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see Command
 * @see GameObject
 * @see Location
 */
public class ExamineCommand extends Command {

    /** The name or ID of the target to examine (null for room). */
    private final String targetName;

    /**
     * Creates a new ExamineCommand for the specified target.
     * 
     * @param targetName the object, character, or ID to examine;
     *                   null or empty string to examine the room
     */
    public ExamineCommand(String targetName) {
        super("examine");
        this.targetName = targetName;
    }

    /**
     * Legacy text-based interface for command execution.
     * 
     * @param engine the game engine
     * @param args   additional command arguments (unused)
     * @return the result message
     */
    @Override
    public String perform(GameEngine engine, String[] args) {
        CommandResult result = execute(engine);
        return result.getMessage();
    }

    /**
     * Executes the examine command.
     * 
     * <p>If no target is specified, returns the current room description.
     * Otherwise, searches for the target in inventory and the current
     * location, returning its description if found.</p>
     * 
     * <p>Examining a container reveals any hidden objects inside.</p>
     * 
     * @param engine the game engine providing access to game state
     * @return a CommandResult with the description or error message
     */
    @Override
    public CommandResult execute(GameEngine engine) {
        Player player = engine.getPlayer();
        Location location = engine.getCurrentLocation();

        if (location == null) {
            return CommandResult.ofMessage("You are nowhere. There's nothing to examine.");
        }

        // If no target specified, describe the room
        if (targetName == null || targetName.isBlank()) {
            return CommandResult.ofMessage(location.getCurrentDescription(), false);
        }

        // Check inventory first
        GameObject inventoryObj = player.getInventoryObject(targetName);
        if (inventoryObj != null) {
            return examineObject(inventoryObj, location);
        }

        // Check by ID in inventory
        for (GameObject obj : player.getInventory()) {
            if (obj != null && targetName.equalsIgnoreCase(obj.getId())) {
                return examineObject(obj, location);
            }
        }

        // Check location objects
        GameObject roomObj = location.getObjectByName(targetName);
        if (roomObj != null) {
            return examineObject(roomObj, location);
        }

        // Check by ID in location
        for (GameObject obj : location.getObjects()) {
            if (obj != null && targetName.equalsIgnoreCase(obj.getId())) {
                return examineObject(obj, location);
            }
        }

        // Check characters in the room
        Character character = location.getCharacterByName(targetName);
        if (character != null) {
            return CommandResult.ofMessage(character.getDescription());
        }

        return CommandResult.ofMessage("You don't see that here.");
    }

    /**
     * Examines an object and reveals any contained objects.
     * 
     * <p>If this is the first time examining a container object, all
     * contained objects are removed from the container and added to
     * the current location, making them available for pickup.</p>
     * 
     * @param obj      the object to examine
     * @param location the current location (for adding revealed objects)
     * @return a CommandResult with the object description and any discoveries
     */
    private CommandResult examineObject(GameObject obj, Location location) {
        StringBuilder result = new StringBuilder();
        result.append(obj.getDescription());

        // If this object is a container and hasn't been examined yet
        if (obj.isContainer() && !obj.hasBeenExamined()) {
            // Mark as examined so contained objects aren't revealed again
            obj.markAsExamined();

            // Remove contained objects and add them to the location
            List<GameObject> containedObjects = obj.removeAllContainedObjects();

            if (!containedObjects.isEmpty()) {
                result.append("\n\nUpon closer examination, you discover:");
                for (GameObject contained : containedObjects) {
                    location.addObject(contained);
                    result.append("\n  - ").append(contained.getName());
                }
            }
        }

        return CommandResult.ofMessage(result.toString());
    }
}
