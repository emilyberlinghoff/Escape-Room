package gp2212.escaperoom;

/**
 * Command that allows the player to talk to characters in the current room.
 * 
 * <p>The TalkCommand initiates dialogue with NPCs. Each time the command
 * is used on a character, they deliver their next dialogue line. When
 * all dialogue is exhausted, the character indicates they have nothing
 * more to say.</p>
 * 
 * <h2>Usage Examples:</h2>
 * <pre>
 *     talk guard
 *     talk old prisoner
 *     talk wizard
 * </pre>
 * 
 * <h2>Dialogue System:</h2>
 * <p>Characters have a predetermined sequence of dialogue lines. Each
 * talk command advances to the next line. This allows for:</p>
 * <ul>
 *   <li>Story progression through conversation</li>
 *   <li>Revealing hints and puzzle clues</li>
 *   <li>Building character personality</li>
 * </ul>
 * 
 * <h2>Special Characters:</h2>
 * <p>Some characters have special behavior triggered by their dialogue.
 * For example, the dungeon guard may attack the player if annoyed too
 * many times, triggering game over.</p>
 * 
 * <h2>Talking to Objects:</h2>
 * <p>The command also handles attempts to talk to objects (not characters),
 * responding appropriately that there is no response.</p>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see Command
 * @see Character
 * @see GiveCommand
 */
public class TalkCommand extends Command {

    /** The name of the character to talk to. */
    private final String targetName;

    /**
     * Creates a new TalkCommand for the specified character.
     * 
     * @param targetName the name of the character to talk to
     */
    public TalkCommand(String targetName) {
        super("talk");
        this.targetName = targetName;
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
     * Executes the talk command.
     * 
     * <p>Searches for a character with the given name in the current
     * location and retrieves their next dialogue line. Handles special
     * cases like the guard's death trigger.</p>
     * 
     * @param engine the game engine providing access to game state
     * @return a CommandResult with the character's dialogue or an error message
     */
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

        // Optional: allow talking to objects (they don't respond)
        GameObject obj = location.getObjectByName(targetName);

        if (obj != null) {
            // Object exists but does not talk
            return CommandResult.ofMessage("There is no response.");
        }

        // No character, no object
        return CommandResult.ofMessage("You don't see anyone by that name.");
    }
}