package gp2212.escaperoom;

/**
 * Represents a directional connection between two locations in the game world.
 * 
 * <p>Connections define the pathways that allow the player to navigate between
 * locations. Each connection has a direction (like "north" or "door"), a target
 * location, and a locked/unlocked state.</p>
 * 
 * <h2>Connection Properties:</h2>
 * <ul>
 *   <li><strong>Direction:</strong> The command word to use this connection (e.g., "north", "door")</li>
 *   <li><strong>Target:</strong> The ID of the destination location</li>
 *   <li><strong>Lock State:</strong> Whether the connection is currently locked</li>
 * </ul>
 * 
 * <h2>Locked Connections:</h2>
 * <p>Locked connections cannot be traversed until they are unlocked. Unlocking
 * typically requires using a key item on a door or solving a puzzle. Once
 * unlocked, a connection remains open for the rest of the game.</p>
 * 
 * <h2>Usage:</h2>
 * <p>Connections are stored in {@link Location} objects and accessed when
 * the player uses movement commands through {@link GoCommand}.</p>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see Location
 * @see GoCommand
 */
public class Connection {

    /** 
     * The command/direction that activates this connection.
     * Examples: "north", "south", "east", "west", "door", "stairs".
     */
    private final String direction;

    /** 
     * The unique ID of the location this connection leads to.
     * Must match a valid location ID in the game data.
     */
    private final String targetLocationId;

    /** 
     * Whether this connection is currently locked.
     * Locked connections block passage until unlocked.
     */
    private boolean locked;

    /**
     * Constructs a new connection between locations.
     * 
     * @param direction        the direction/command to use this connection
     * @param targetLocationId the ID of the destination location
     * @param locked           initial locked state of the connection
     */
    public Connection(String direction, String targetLocationId, boolean locked) {
        this.direction = direction;
        this.targetLocationId = targetLocationId;
        this.locked = locked;
    }

    /**
     * Returns the direction text for this connection.
     * 
     * <p>This is the command word the player types to use this connection,
     * such as "north", "south", "door", etc.</p>
     * 
     * @return the direction string
     */
    public String getDirection() {
        return direction;
    }

    /**
     * Checks whether this connection is currently locked.
     * 
     * <p>Locked connections cannot be traversed until {@link #unlock()}
     * is called.</p>
     * 
     * @return {@code true} if the connection is locked; {@code false} if open
     */
    public boolean isLocked() {
        return locked;
    }

    /**
     * Unlocks this connection, allowing passage.
     * 
     * <p>Once unlocked, the connection remains open for the rest of the game.
     * This is typically called when a key is used or a puzzle is solved.</p>
     */
    public void unlock() {
        this.locked = false;
    }

    /**
     * Locks this connection, blocking passage.
     * 
     * <p>This can be used for puzzle mechanics where doors can be
     * re-locked after being opened.</p>
     */
    public void lock() {
        this.locked = true;
    }

    /**
     * Returns the ID of the destination location.
     * 
     * @return the target location ID
     */
    public String getTargetLocationId() {
        return targetLocationId;
    }
}