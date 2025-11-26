package gp2212.escaperoom;

/**
 * Minimal placeholder for a connection between two locations.
 */
public class Connection {

    private final String targetLocationId;
    private final boolean locked;

    public Connection(String targetLocationId, boolean locked) {
        this.targetLocationId = targetLocationId;
        this.locked = locked;
    }

    public boolean isLocked() {
        return locked;
    }

    public String getTargetLocationId() {
        return targetLocationId;
    }
}
