package gp2212.escaperoom;


/**
 * Command that allows the player to drop an item from their inventory
 * into the current location.
 *
 * Usage examples:
 *   drop key
 *   drop red apple
 *
 * The command attempts to locate the object in the player's inventory.
 * If found, the object is moved into the current location.
 */
public class DropCommand extends Command{
    /**
     * Constructs the drop command.
     */
    public DropCommand() {
        super("drop");
    }

    /**
     * Performs the drop action.
     *
     * @param engine the GameEngine managing the game state
     * @param args   the words following the command
     * @return message describing the result
     */
    @Override
    public String perform(GameEngine engine, String[] args) {
        if (args.length == 0) {
            return "Drop what?";
        }

        String targetName = String.join(" ", args).toLowerCase();

        GameObject obj = engine.getPlayer().getInventoryObject(targetName);

        if (obj == null) {
            return "You are not carrying '" + targetName + "'.";
        }

        // Move the object into the current location
        Location location = engine.getCurrentLocation();
        engine.getPlayer().removeFromInventory(obj);
        location.addObject(obj);

        return "You drop the " + obj.getName() + ".";
    }

    /**
     * Executes the drop command using the engine's argument pipeline.
     *
     * @param engine the game engine
     * @return a CommandResult containing the resulting text
     */
    @Override
    public CommandResult execute(GameEngine engine) {
        return null;
    }
}
