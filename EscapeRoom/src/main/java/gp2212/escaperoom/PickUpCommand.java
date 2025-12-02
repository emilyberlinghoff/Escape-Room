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

        // ---- Find the object in this location by id OR name (case-insensitive) ----
        GameObject found = null;
        for (GameObject obj : location.getObjects()) {   // if your method is different, adapt this line
            if (obj == null) continue;

            String id = obj.getId();
            String name = obj.getName();

            if (id != null && id.equalsIgnoreCase(objectName)) {
                found = obj;
                break;
            }
            if (name != null && name.equalsIgnoreCase(objectName)) {
                found = obj;
                break;
            }
        }

        if (found == null) {
            return CommandResult.ofMessage("There is no " + objectName + " here.");
        }

        if (!found.canBePickedUp()) {
            return CommandResult.ofMessage("You cannot pick up the " + found.getName() + ".");
        }

        // ---- Move object from room to inventory ----
        engine.getPlayer().addToInventory(found);

        // Remove from the location – adjust to your Location API
        // If you have removeObject(GameObject):
        location.removeObject(found);
        // or if you have removeObjectByName:
        // location.removeObjectByName(found.getName());

        // ---- Special bowl behavior ----
        String message = "You pick up the " + found.getName() + ".";
        if ("bowl".equalsIgnoreCase(found.getId())) {
            message += " Underneath it, a number is scratched into the wood: 3142.";
        }

        return CommandResult.ofMessage(message);
    }
}
