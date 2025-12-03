package gp2212.escaperoom;

/**
 * Command that allows the player to move between locations using connections.
 * 
 * <p>The GoCommand handles all player movement in the game. It validates
 * that a connection exists in the requested direction, checks if the
 * path is locked, and moves the player to the destination location.</p>
 * 
 * <h2>Usage Examples:</h2>
 * <pre>
 *     go north
 *     go south
 *     go east
 *     go west
 *     go door
 *     go stairs
 * </pre>
 * 
 * <h2>Validation:</h2>
 * <p>The command performs several checks before allowing movement:</p>
 * <ul>
 *   <li>A direction must be specified</li>
 *   <li>A connection must exist in that direction from the current location</li>
 *   <li>The connection must not be locked</li>
 *   <li>The target location must exist in the game data</li>
 * </ul>
 * 
 * <h2>End Game:</h2>
 * <p>If the destination is an ending location, the game will end after
 * the move is completed. This is handled by the {@link GameEngine}.</p>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see Command
 * @see Connection
 * @see Location
 */
public class GoCommand extends Command {

    /** The direction the player wants to move. */
    private final String direction;

    /**
     * Creates a new GoCommand for moving in the specified direction.
     * 
     * @param direction the direction to move (e.g., "north", "south", "door")
     */
    public GoCommand(String direction) {
        super("go");
        this.direction = direction;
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
     * Executes the movement command.
     * 
     * <p>This method validates the movement request and, if valid, moves
     * the player to the destination location. The new location's description
     * is included in the result message.</p>
     * 
     * @param engine the game engine providing access to locations and player state
     * @return a CommandResult with the outcome (success message with room description,
     *         or an error message if movement is not possible)
     */
    @Override
    public CommandResult execute(GameEngine engine) {
        Location currentLocation = engine.getCurrentLocation();
        Player player = engine.getPlayer();

        if (currentLocation == null) {
            return CommandResult.ofMessage("You are nowhere. Start a new game first.");
        }

        if (direction == null || direction.isBlank()) {
            return CommandResult.ofMessage("Go where?");
        }

        // Normalize direction to lowercase
        String normalizedDirection = direction.trim().toLowerCase();

        // Find the connection in the current location
        Connection connection = currentLocation.getConnection(normalizedDirection);

        if (connection == null) {
            return CommandResult.ofMessage("You can't go that way.");
        }

        // Check if the connection is locked
        if (connection.isLocked()) {
            return CommandResult.ofMessage(
                "The path " + direction + " is locked. You need to find a way to unlock it first."
            );
        }

        // Get the destination location
        String targetLocationId = connection.getTargetLocationId();
        Location destination = engine.getLocations().get(targetLocationId);

        if (destination == null) {
            return CommandResult.ofMessage(
                "That path leads nowhere. (The game scenario is misconfigured.)"
            );
        }

        // Move the player to the new location
        engine.setCurrentLocation(destination);

        // Build the result message with the new location description
        String message = "You move " + direction + " to " + destination.getName() + ".\n\n" 
                       + destination.getCurrentDescription();

        return CommandResult.ofMessage(message);
    }

    /**
     * Returns the direction this command will move the player.
     * 
     * @return the direction string
     */
    public String getDirection() {
        return direction;
    }
}