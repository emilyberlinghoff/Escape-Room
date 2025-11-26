package gp2212.escaperoom;

/**
 * Minimal placeholder for a connection between two locations.
 */
public class Connection {

    /** ID of the location this connection leads to. */
    private final String targetLocationId;

    /** Whether this connection is locked. */
    private final boolean locked;

    /**
     * Construct a new connection.
     *
     * @param targetLocationId ID of the location this connection leads to
     * @param locked whether this connection is locked
     */
    public Connection(String targetLocationId, boolean locked) {
        this.targetLocationId = targetLocationId;
        this.locked = locked;
    }

    /** @return whether this connection is locked. */
    public boolean isLocked() {
        return locked;
    }

    /** @return ID of the location this connection leads to. */
    public String getTargetLocationId() {
        return targetLocationId;
    }
}
