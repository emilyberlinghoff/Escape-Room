  package gp2212.escaperoom;

/**
 * Command that allows the player to drop an object from their inventory.
 * 
 * <p>The DropCommand transfers objects from the player's inventory to
 * the current location. Dropped objects become available for pickup
 * again and can be seen in the room description.</p>
 * 
 * <h2>Usage Examples:</h2>
 * <pre>
 *     drop key
 *     drop brass key
 *     drop torch
 * </pre>
 * 
 * <h2>Object Lookup:</h2>
 * <p>The command searches the player's inventory by both name and ID,
 * supporting flexible player input. Name matching is case-insensitive.</p>
 * 
 * <h2>Use Cases:</h2>
 * <ul>
 *   <li>Clearing inventory space (if a limit is implemented)</li>
 *   <li>Leaving items for puzzle solutions</li>
 *   <li>Correcting mistakes (picking up the wrong item)</li>
 * </ul>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see Command
 * @see PickUpCommand
 * @see Player
 */
public class DropCommand extends Command {

    /** The name or ID of the object to drop. */
    private final String objectName;

    /**
     * Creates a new DropCommand for the specified object.
     * 
     * @param objectName the name or ID of the object to drop
     */
    public DropCommand(String objectName) {
        super("drop");
        this.objectName = objectName;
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
     * Executes the drop command.
     * 
     * <p>Searches for the specified object in the player's inventory
     * and transfers it to the current location if found.</p>
     * 
     * @param engine the game engine providing access to game state
     * @return a CommandResult indicating success or the reason for failure
     */
    @Override
    public CommandResult execute(GameEngine engine) {
        Player player = engine.getPlayer();
        Location location = engine.getCurrentLocation();

        if (location == null) {
            return CommandResult.ofMessage("You are nowhere. You cannot drop anything.");
        }

        if (objectName == null || objectName.isBlank()) {
            return CommandResult.ofMessage("Drop what?");
        }

        // 1) Try finding by object *name* in inventory
        GameObject obj = player.getInventoryObject(objectName);

        // 2) Try finding by object *id* in inventory
        if (obj == null) {
            for (GameObject candidate : player.getInventory()) {
                if (candidate != null &&
                        objectName.equalsIgnoreCase(candidate.getId())) {
                    obj = candidate;
                    break;
                }
            }
        }

        if (obj == null) {
            return CommandResult.ofMessage("You are not carrying '" + objectName + "'.");
        }

        // Move from inventory to location
        boolean removed = player.removeFromInventory(obj);
        location.addObject(obj);

        String message = "You drop the " + obj.getName() + ".";
        if (!removed) {
            message += " (But something feels off; it still seems to be in your inventory.)";
        }

        return CommandResult.ofMessage(message);
    }
}
