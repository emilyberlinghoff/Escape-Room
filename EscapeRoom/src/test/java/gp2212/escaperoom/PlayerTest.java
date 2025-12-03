package gp2212.escaperoom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;

/**
 * JUnit tests for Player class
 */
class PlayerTest {

    private Player player;
    private Location startLocation;
    private GameObject testItem;

    @BeforeEach
    void setUp() {
        startLocation = createTestLocation("start", "Start Room", "The starting room");
        player = new Player(startLocation);
        testItem = new TestGameObject("key", "Golden Key", "A shiny key", true);
    }

    @Test
    @DisplayName("Test Player constructor")
    void testConstructor() {
        assertEquals(startLocation, player.getCurrentLocation());
        assertTrue(player.getInventory().isEmpty());
        assertEquals(0, player.getTurnCount());
        assertEquals("Player", player.getName());
    }

    @Test
    @DisplayName("Test constructor with null location throws exception")
    void testConstructorNullLocation() {
        assertThrows(NullPointerException.class, () -> {
            new Player(null);
        });
    }

    @Test
    @DisplayName("Test setCurrentLocation")
    void testSetCurrentLocation() {
        Location newLocation = createTestLocation("new", "New Room", "A new room");
        player.setCurrentLocation(newLocation);
        assertEquals(newLocation, player.getCurrentLocation());
    }

    @Test
    @DisplayName("Test setCurrentLocation with null throws exception")
    void testSetCurrentLocationNull() {
        assertThrows(NullPointerException.class, () -> {
            player.setCurrentLocation(null);
        });
    }

    @Test
    @DisplayName("Test addToInventory")
    void testAddToInventory() {
        player.addToInventory(testItem);
        assertEquals(1, player.getInventory().size());
        assertTrue(player.getInventory().contains(testItem));
    }

    @Test
    @DisplayName("Test addToInventory with null throws exception")
    void testAddToInventoryNull() {
        assertThrows(NullPointerException.class, () -> {
            player.addToInventory(null);
        });
    }

    @Test
    @DisplayName("Test addToInventory multiple items")
    void testAddToInventoryMultiple() {
        GameObject item2 = new TestGameObject("sword", "Iron Sword", "A heavy sword", true);
        GameObject item3 = new TestGameObject("potion", "Health Potion", "Restores health", true);
        
        player.addToInventory(testItem);
        player.addToInventory(item2);
        player.addToInventory(item3);
        
        assertEquals(3, player.getInventory().size());
    }

    @Test
    @DisplayName("Test hasInInventory")
    void testHasInInventory() {
        player.addToInventory(testItem);
        assertTrue(player.hasInInventory("Golden Key"));
        assertFalse(player.hasInInventory("Silver Key"));
    }

    @Test
    @DisplayName("Test hasInInventory is case-insensitive")
    void testHasInInventoryCaseInsensitive() {
        player.addToInventory(testItem);
        assertTrue(player.hasInInventory("golden key"));
        assertTrue(player.hasInInventory("GOLDEN KEY"));
        assertTrue(player.hasInInventory("GoLdEn KeY"));
    }

    @Test
    @DisplayName("Test getInventoryObject")
    void testGetInventoryObject() {
        player.addToInventory(testItem);
        GameObject found = player.getInventoryObject("Golden Key");
        assertEquals(testItem, found);
    }

    @Test
    @DisplayName("Test getInventoryObject returns null when not found")
    void testGetInventoryObjectNotFound() {
        assertNull(player.getInventoryObject("Nonexistent Item"));
    }

    @Test
    @DisplayName("Test getInventoryObject is case-insensitive")
    void testGetInventoryObjectCaseInsensitive() {
        player.addToInventory(testItem);
        assertNotNull(player.getInventoryObject("golden key"));
        assertNotNull(player.getInventoryObject("GOLDEN KEY"));
    }

    @Test
    @DisplayName("Test removeFromInventory")
    void testRemoveFromInventory() {
        player.addToInventory(testItem);
        assertTrue(player.removeFromInventory(testItem));
        assertEquals(0, player.getInventory().size());
    }

    @Test
    @DisplayName("Test removeFromInventory returns false for non-existent item")
    void testRemoveFromInventoryNotFound() {
        GameObject otherItem = new TestGameObject("other", "Other", "Another item", true);
        assertFalse(player.removeFromInventory(otherItem));
    }

    @Test
    @DisplayName("Test incrementTurn")
    void testIncrementTurn() {
        assertEquals(0, player.getTurnCount());
        player.incrementTurn();
        assertEquals(1, player.getTurnCount());
        player.incrementTurn();
        assertEquals(2, player.getTurnCount());
    }

    @Test
    @DisplayName("Test setName and getName")
    void testSetAndGetName() {
        player.setName("Hero");
        assertEquals("Hero", player.getName());
    }

    @Test
    @DisplayName("Test setName with null throws exception")
    void testSetNameNull() {
        assertThrows(NullPointerException.class, () -> {
            player.setName(null);
        });
    }

    @Test
    @DisplayName("Test reset")
    void testReset() {
        // Modify player state
        GameObject item = new TestGameObject("item", "Item", "An item", true);
        player.addToInventory(item);
        player.incrementTurn();
        player.incrementTurn();
        
        Location newLocation = createTestLocation("new", "New Room", "A different room");
        
        // Reset player
        player.reset(newLocation);
        
        // Verify reset state
        assertEquals(0, player.getTurnCount());
        assertTrue(player.getInventory().isEmpty());
        assertEquals(newLocation, player.getCurrentLocation());
    }

    @Test
    @DisplayName("Test reset with null location throws exception")
    void testResetNullLocation() {
        assertThrows(NullPointerException.class, () -> {
            player.reset(null);
        });
    }

    @Test
    @DisplayName("Test getInventory returns immutable copy")
    void testGetInventoryReturnsImmutableCopy() {
        player.addToInventory(testItem);
        var inventory = player.getInventory();
        
        assertThrows(UnsupportedOperationException.class, () -> {
            inventory.add(new TestGameObject("new", "New", "New item", true));
        });
    }

    // Helper methods
    private Location createTestLocation(String id, String name, String description) {
        return new Location(id, name, description, false, null, null, new HashMap<>());
    }

    /**
     * Concrete test implementation of GameObject
     */
    private static class TestGameObject extends GameObject {
        public TestGameObject(String id, String name, String description, boolean canBePicked) {
            super(id, name, description, canBePicked);
        }
    }
}
