package gp2212.escaperoom;

/**
 * Command that allows the player to pick up an object from the current location.
 *
 * Usage:
 *   pick up bowl
 *   take bowl
 */
public class PickUpCommand extends Command {

    private final String objectName;

    public PickUpCommand(String objectName) {
        super("pickup");
        this.objectName = objectName;
    }

    /**
     * Legacy-style command interface – not used by the GUI right now.
     * We just delegate to execute(...) so it still does the same thing.
     */
    @Override
    public String perform(GameEngine engine, String[] args) {
        CommandResult result = execute(engine);
        return result.getMessage();
    }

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
        // SPECIAL: bowl reveals the code
        if ("bowl".equalsIgnoreCase(obj.getId()) ||
            "Red Bowl".equalsIgnoreCase(obj.getName()) ||
            "Ceramic Bowl".equalsIgnoreCase(obj.getName())) {
            message += " Underneath it, a number is scratched into the wood: 3142.";
        }

        if (!removed) {
            message += " (But something feels off; it still seems to be here.)";
        }

        return CommandResult.ofMessage(message);
    }
}
