package gp2212.escaperoom;

/**
 * Command that allows the player to pick up an object from the current location.
 *
 * Usage:
 *   pickup key
 *   pickup small coin
 *
 * The command attempts to find an object with the given name in the current
 * location. If the object exists and can be picked up, it is added to the
 * player's inventory and removed from the location.
 */
public class PickUpCommand extends Command {

    /**
     * Constructs the pickup command.
     */
    public PickUpCommand() {
        super("pickup");
    }

    /**
     * Performs the pickup action.
     *
     * @param engine the GameEngine managing the game state
     * @param args   the words following the command
     * @return text describing the result of the action
     */
    @Override
    public String perform(GameEngine engine, String[] args) {
        if (args.length == 0) {
            return "Pick up what?";
        }

        String targetName = String.join(" ", args).toLowerCase();

        Location location = engine.getCurrentLocation();
        GameObject obj = location.getObjectByName(targetName);

        if (obj == null) {
            return "There is no '" + targetName + "' here.";
        }

        if (!obj.canBePickedUp()) {
            return "You cannot pick up the " + obj.getName() + ".";
        }

        // Move object to inventory
        engine.getPlayer().addToInventory(obj);
        boolean remove = location.removeObjectByName(obj.getName());
        if(remove) {
            return "You pick up the " + obj.getName() + ".";
        }
        return "error picking up " + obj.getName() + ".";

    }

    @Override
    public CommandResult execute(GameEngine engine) {
        return null;
    }
}
