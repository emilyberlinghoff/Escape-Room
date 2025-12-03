package gp2212.escaperoom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit tests for Connection class
 */
class ConnectionTest {

    private Connection unlockedConnection;
    private Connection lockedConnection;

    @BeforeEach
    void setUp() {
        unlockedConnection = new Connection("north", "room2", false);
        lockedConnection = new Connection("south", "room1", true);
    }

    @Test
    @DisplayName("Test Connection constructor with unlocked connection")
    void testConstructorUnlocked() {
        assertEquals("north", unlockedConnection.getDirection());
        assertEquals("room2", unlockedConnection.getTargetLocationId());
        assertFalse(unlockedConnection.isLocked());
    }

    @Test
    @DisplayName("Test Connection constructor with locked connection")
    void testConstructorLocked() {
        assertEquals("south", lockedConnection.getDirection());
        assertEquals("room1", lockedConnection.getTargetLocationId());
        assertTrue(lockedConnection.isLocked());
    }

    @Test
    @DisplayName("Test unlock changes locked state")
    void testUnlock() {
        assertTrue(lockedConnection.isLocked());
        lockedConnection.unlock();
        assertFalse(lockedConnection.isLocked());
    }

    @Test
    @DisplayName("Test unlock on already unlocked connection")
    void testUnlockAlreadyUnlocked() {
        assertFalse(unlockedConnection.isLocked());
        unlockedConnection.unlock();
        assertFalse(unlockedConnection.isLocked());
    }

    @Test
    @DisplayName("Test lock changes unlocked state")
    void testLock() {
        assertFalse(unlockedConnection.isLocked());
        unlockedConnection.lock();
        assertTrue(unlockedConnection.isLocked());
    }

    @Test
    @DisplayName("Test lock on already locked connection")
    void testLockAlreadyLocked() {
        assertTrue(lockedConnection.isLocked());
        lockedConnection.lock();
        assertTrue(lockedConnection.isLocked());
    }

    @Test
    @DisplayName("Test multiple lock and unlock cycles")
    void testMultipleLockUnlockCycles() {
        Connection connection = new Connection("east", "room3", false);
        
        assertFalse(connection.isLocked());
        connection.lock();
        assertTrue(connection.isLocked());
        connection.unlock();
        assertFalse(connection.isLocked());
        connection.lock();
        assertTrue(connection.isLocked());
    }

    @Test
    @DisplayName("Test getDirection returns correct value")
    void testGetDirection() {
        assertEquals("north", unlockedConnection.getDirection());
        assertEquals("south", lockedConnection.getDirection());
    }

    @Test
    @DisplayName("Test getTargetLocationId returns correct value")
    void testGetTargetLocationId() {
        assertEquals("room2", unlockedConnection.getTargetLocationId());
        assertEquals("room1", lockedConnection.getTargetLocationId());
    }

    @Test
    @DisplayName("Test connection with various direction names")
    void testVariousDirections() {
        Connection door = new Connection("door", "hallway", false);
        assertEquals("door", door.getDirection());
        
        Connection up = new Connection("up", "attic", true);
        assertEquals("up", up.getDirection());
        
        Connection portal = new Connection("portal", "dimension", false);
        assertEquals("portal", portal.getDirection());
    }
}
