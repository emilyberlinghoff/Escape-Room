package game.commands;

import game.core.GameEngine;

/**
 * Represents a command the player can execute.
 *
 * Each command has:
 * - A name (primary keyword)
 * - Zero or more aliases
 *
 * All command classes extend this abstract class and implement the perform method,
 * which defines how the command behaves when executed.
 */
public abstract class Command {

    /** Primary name of the command (example: "go"). */
    private final String name;

    /** List of alternative names for the same command. */
    private final String[] aliases;

    /**
     * Constructs a command with a primary name and optional aliases.
     *
     * @param name    the main command word
     * @param aliases optional alternative names
     */
    public Command(String name, String... aliases) {
        this.name = name;
        this.aliases = aliases != null ? aliases : new String[0];
    }

    /**
     * Returns the main command name.
     *
     * @return the command name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns all alias words for this command.
     *
     * @return array of aliases
     */
    public String[] getAliases() {
        return aliases;
    }

    /**
     * Executes the command's behavior.
     *
     * This is implemented in each individual command subclass.
     *
     * @param engine the GameEngine managing the game state
     * @param args   any additional words the player typed after the command
     * @return text describing the result of the action
     */
    public abstract String perform(GameEngine engine, String[] args);
}
