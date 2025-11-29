package gp2212.escaperoom;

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
    public ExamineCommand() {
        super("examine");
    }

    @Override
    public String perform(GameEngine engine, String[] args) {
        Player player = engine.getPlayer();

        if (args.length == 0) {
            return "Examine what?";
        }

        String targetName = args[0];

        // Check inventory first
        GameObject inventoryObj = player.getInventoryObject(targetName);
        if (inventoryObj != null) {
            return inventoryObj.getDescription();
        }

        // Check location objects
        GameObject roomObj = player.getCurrentLocation().getObjectByName(targetName);
        if (roomObj != null) {
            return roomObj.getDescription();
        }

       /* // Check characters in the room
        Character character = player.getCurrentLocation().getCharacter(targetName);
        if (character != null) {
            return character.getDescription();
        }*/

        return "You don't see that here.";
    }

    @Override
    public CommandResult execute(GameEngine engine) {
        return null;
    }
}
