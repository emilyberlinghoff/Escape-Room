package gp2212.escaperoom;

/**
 * Go command: moves the player in a given direction.
 * Examples:
 *   go north
 *   go east
 */
public class GoCommand extends Command {

    private final String direction;

    public GoCommand(String direction) {
        super("go");
        this.direction = (direction == null ? "" : direction.trim());
    }

    @Override
    public String perform(GameEngine engine, String[] args) {
        // Legacy parser entry — delegate to execute()
        return execute(engine).getMessage();
    }

    @Override
    public CommandResult execute(GameEngine engine) {
        if (direction.isEmpty()) {
            return CommandResult.ofMessage("Go where?");
        }

        // Delegate movement logic to the GameEngine
        return engine.movePlayer(direction);
    }
}
