package gp2212.escaperoom;

/**
 * Abstract base class for all player commands in the Escape Room game.
 * 
 * <p>The Command pattern is used to encapsulate player actions as objects,
 * allowing for flexible command processing, undo functionality, and
 * separation between input parsing and action execution.</p>
 * 
 * <h2>Command Types:</h2>
 * <ul>
 *   <li>{@link GoCommand} - Movement between locations</li>
 *   <li>{@link ExamineCommand} - Looking at objects, characters, or rooms</li>
 *   <li>{@link PickUpCommand} - Taking objects from a location</li>
 *   <li>{@link DropCommand} - Leaving objects in a location</li>
 *   <li>{@link UseCommand} - Using objects, potentially with other objects</li>
 *   <li>{@link TalkCommand} - Speaking with characters</li>
 *   <li>{@link GiveCommand} - Giving items to characters</li>
 * </ul>
 * 
 * <h2>Execution Flow:</h2>
 * <ol>
 *   <li>Player input is parsed by {@link GameEngine}</li>
 *   <li>A Command subclass is instantiated with parsed arguments</li>
 *   <li>{@link GameEngine#executeCommand(Command)} is called</li>
 *   <li>Command's {@link #execute(GameEngine)} method performs the action</li>
 *   <li>A {@link CommandResult} is returned to the UI</li>
 * </ol>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see GameEngine
 * @see CommandResult
 */
public abstract class Command {

    /** 
     * The primary name of this command (e.g., "look", "use", "go").
     * Used for identification and potentially for help text.
     */
    private final String name;

    /**
     * Constructs a new command with the given name.
     * 
     * @param name the primary command name (e.g., "look", "use")
     */
    protected Command(String name) {
        this.name = name;
    }

    /**
     * Returns the primary command name.
     * 
     * @return the command name string
     */
    public String getName() {
        return name;
    }

    /**
     * Performs the command's action using the legacy text-based interface.
     * 
     * <p>This method is maintained for backward compatibility. New code
     * should prefer using {@link #execute(GameEngine)} which returns
     * a structured {@link CommandResult}.</p>
     * 
     * @param engine the GameEngine managing the game's state
     * @param args   additional words following the command
     * @return result text describing the outcome
     */
    public abstract String perform(GameEngine engine, String[] args);

    /**
     * Executes this command against the given game engine.
     * 
     * <p>This is the primary method for command execution. Subclasses
     * implement this method to define their specific behavior, such as
     * moving the player, manipulating objects, or interacting with characters.</p>
     * 
     * <p>Commands should not directly modify the UI; instead, they return
     * a {@link CommandResult} that the UI can interpret appropriately.</p>
     * 
     * @param engine the game engine providing access to game state
     * @return a CommandResult containing the outcome message and metadata
     */
    public abstract CommandResult execute(GameEngine engine);
}