package gp2212.escaperoom;

/**
 * Command that allows the player to pick up objects from the current location.
 * 
 * <p>The PickUpCommand (also aliased as "take") transfers objects from the
 * current location into the player's inventory. Only objects marked as
 * pickable can be picked up; fixed objects like furniture or doors
 * cannot be taken.</p>
 * 
 * <h2>Usage Examples:</h2>
 * <pre>
 *     pick up key
 *     pick up brass key
 *     take bowl
 *     take rusty knife
 * </pre>
 * 
 * <h2>Object Lookup:</h2>
 * <p>The command searches for objects by both name and ID, supporting
 * flexible player input. Name matching is case-insensitive.</p>
 * 
 * <h2>Validation:</h2>
 * <ul>
 *   <li>The object must exist in the current location</li>
 *   <li>The object must be marked as pickable ({@code canBePicked = true})</li>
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
 * @see DropCommand
 * @see GameObject
 * @see Player
 */
public class PickUpCommand extends Command {

    /** The name or ID of the object to pick up. */
    private final String objectName;

    /**
     * Creates a new PickUpCommand for the specified object.
     * 
     * @param objectName the name or ID of the object to pick up
     */
    public PickUpCommand(String objectName) {
        super("pickup");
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
     * Executes the pick up command.
     * 
     * <p>Searches for the specified object in the current location,
     * validates that it can be picked up, and transfers it to the
     * player's inventory.</p>
     * 
     * @param engine the game engine providing access to game state
     * @return a CommandResult indicating success or the reason for failure
     */
    @Override
    public CommandResult execute(GameEngine engine) {
        Location location = engine.getCurrentLocation();
        if (location == null) {
            return CommandResult.ofMessage("You are nowhere. You cannot pick anything up.");
        }

        if (objectName == null || objectName.isBlank()) {
            return CommandResult.ofMessage("Pick up what?");
        }

        // 1) Try by object *name* (what Location already supports)
        GameObject obj = location.getObjectByName(objectName);

        // 2) If that fails, try matching by object *id* instead
        if (obj == null) {
            for (GameObject candidate : location.getObjects()) {
                if (candidate != null &&
                    objectName.equalsIgnoreCase(candidate.getId())) {
                    obj = candidate;
                    break;
                }
            }
        }

        if (obj == null) {
            return CommandResult.ofMessage("There is no " + objectName + " here.");
        }

        if (!obj.canBePickedUp()) {
            return CommandResult.ofMessage("You cannot pick up the " + obj.getName() + ".");
        }

        // Move object from room to inventory
        engine.getPlayer().addToInventory(obj);
        boolean removed = location.removeObjectByName(obj.getName());

        String message = "You pick up the " + obj.getName() + ".";

        if (!removed) {
            message += " (But something feels off; it still seems to be here.)";
        }

        return CommandResult.ofMessage(message);
    }
}
