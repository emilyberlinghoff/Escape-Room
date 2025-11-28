package gp2212.escaperoom;

/**
 * Minimal command abstraction for the Escape Room game.
 *
 * For now, commands are not fully wired; this exists so the engine compiles.
 * GameEngine.executeCommand(Command) calls Command.execute(GameEngine).
 */
public abstract class Command {

    private final String name;

    /**
     * Construct a new command with the given name.
     *
     * @param name the primary command name (e.g., "look", "use")
     */
    protected Command(String name) {
        this.name = name;
    }

    /**
     * @return the primary command name (e.g., "look", "use").
     */
    public String getName() {
        return name;
    }

    /**
     * Performs the command's action.
     *
     * Implemented by each subclass to define what the command does.
     *
     * @param engine the GameEngine managing the game's state
     * @param args   additional words following the command
     * @return result text describing the outcome
     */
    public abstract String perform(GameEngine engine, String[] args);

    /**
     * Execute this command against the given engine.
     *
     * @param engine the game engine
     * @return result to show in the UI
     */
    public abstract CommandResult execute(GameEngine engine);
}
