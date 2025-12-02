package gp2212.escaperoom;

public class Connection {

    // command that activates this connection, e.g. "north".
    private final String direction;

    // ID of the location the connection leads to.
    private final String targetLocationId;

    // Whether this connection is locked.
    private boolean locked;

    public Connection(String direction, String targetLocationId, boolean locked) {
        this.direction = direction;
        this.targetLocationId = targetLocationId;
        this.locked = locked;
    }

    //Direction text like "north", "south",...
    public String getDirection() {
        return direction;
    }

    // Whether this connection is locked.
    public boolean isLocked() {
        return locked;
    }

    /**
     * Unlock this connection (allows passage).
     */
    public void unlock() {
        this.locked = false;
    }

    /**
     * Lock this connection (blocks passage).
     */
    public void lock() {
        this.locked = true;
    }

    // ID of the location this connection leads to.
    public String getTargetLocationId() {
        return targetLocationId;
    }
}

