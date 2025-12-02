package gp2212.escaperoom;

/**
 * Allows the player to talk to a character (or optionally objects) in the room.
 *
 * Each time the command is used, the character says their next phrase.
 * When they run out of phrases, the player is informed that they have
 * nothing more to say.
 *
 * SPECIAL: The guard will kill you if you talk to him too many times!
 */
public class TalkCommand extends Command {

    private final String targetName;

    public TalkCommand(String targetName) {
        super("talk");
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
            return CommandResult.ofMessage("You are nowhere. You cannot talk to anyone.");
        }

        if (targetName == null || targetName.isBlank()) {
            return CommandResult.ofMessage("Talk to whom?");
        }

        String nameLower = targetName.toLowerCase();

        // Try to find a character by name
        Character character = location.getCharacterByName(nameLower);

        // If found, handle talking to a real character
        if (character != null) {
            String nextPhrase = character.getNextDialogueLine();

            if (nextPhrase == null) {
                return CommandResult.ofMessage(character.getName() + " has nothing more to say.");
            }

            // Special check: Guard's final dialogue kills the player
            if (character.getId().equals("dungeon_guard") &&
                    nextPhrase.contains("strikes you down")) {
                // Trigger death
                engine.triggerDeath("The guard has killed you for being too annoying!");
                return CommandResult.ofMessage(character.getName() + " says: \"" + nextPhrase + "\"");
            }

            return CommandResult.ofMessage(character.getName() + " says: \"" + nextPhrase + "\"");
        }

        // Optional: allow talking to objects
        GameObject obj = location.getObjectByName(targetName);

        if (obj != null) {
            // Object exists but does not talk
            return CommandResult.ofMessage("There is no response.");
        }

        // No character, no object
        return CommandResult.ofMessage("You don't see anyone by that name.");
    }
}