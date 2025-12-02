package gp2212.escaperoom;

/**
 * Command that allows the player to move between locations using connections.
 *
 * Usage:
 *   go north
 *   go south
 *   go east
 *   go west
 *   go door
 *   etc.
 *
 * The command checks if a connection exists in the given direction,
 * verifies it's not locked, and moves the player to the destination.
 */
public class GoCommand extends Command {

    private final String direction;

    /**
     * Create a new GoCommand for moving in the specified direction.
     *
     * @param direction the direction to move (e.g., "north", "south", "door")
     */
    public GoCommand(String direction) {
        super("go");
        this.direction = direction;
    }

    /**
     * Legacy text-based interface.
     */
    @Override
    public String perform(GameEngine engine, String[] args) {
        CommandResult result = execute(engine);
        return result.getMessage();
    }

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
     * Get the direction this command will move the player.
     */
    public String getDirection() {
        return direction;
    }
}

