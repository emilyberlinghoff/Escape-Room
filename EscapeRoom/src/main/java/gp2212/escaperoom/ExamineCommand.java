package gp2212.escaperoom;

import java.util.List;

/**
 * ExamineCommand lets the player inspect an object or character in the
 * current location or in their inventory.
 *
 * If the examined object contains other objects, those objects are added
 * to the current location to become available for interaction.
 *
 * Characters do not drop their items when examined.
 */
public class ExamineCommand extends Command{

    private final String targetName;

    public ExamineCommand(String targetName) {
        super("examine");
        this.targetName = targetName;
    }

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
     * Examine an object and reveal any contained objects.
     *
     * If this is the first time examining a container object,
     * all contained objects are added to the current location.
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
