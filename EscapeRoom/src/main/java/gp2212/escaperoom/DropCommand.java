package gp2212.escaperoom;

/**
 * Command that allows the player to drop an object from their inventory
 * into the current location.
 *
 * Usage:
 *   drop cup
 *   drop key
 */
public class DropCommand extends Command {

    private final String objectName;

    public DropCommand(String objectName) {
        super("drop");
        this.objectName = objectName;
    }

    /**
     * Legacy text-based interface; delegate to execute(...) so both paths behave the same.
     */
    @Override
    public String perform(GameEngine engine, String[] args) {
        CommandResult result = execute(engine);
        return result.getMessage();
    }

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
