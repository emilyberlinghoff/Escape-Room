package gp2212.escaperoom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

/**
 * JUnit tests for Location class
 */
class LocationTest {

    private Location location;
    private GameObject testObject;
    private Character testCharacter;
    private Map<String, Connection> connections;

    @BeforeEach
    void setUp() {
        testObject = new TestGameObject("key", "Golden Key", "A shiny key", true);
        testCharacter = new Character("guard", "Guard", "A stern guard");
        
        List<GameObject> objects = new ArrayList<>();
        objects.add(testObject);
        
        List<Character> characters = new ArrayList<>();
        characters.add(testCharacter);
        
        connections = new HashMap<>();
        connections.put("north", new Connection("north", "room2", false));
        connections.put("south", new Connection("south", "room0", true));
        
        location = new Location(
            "room1",
            "Test Room",
            "A simple test room",
            false,
            characters,
            objects,
            connections
        );
    }

    @Test
    @DisplayName("Test Location constructor")
    void testConstructor() {
        assertEquals("room1", location.getId());
        assertEquals("Test Room", location.getName());
        assertEquals("A simple test room", location.getLongDescription());
        assertFalse(location.isEndingLocation());
    }

    @Test
    @DisplayName("Test Location with ending location flag")
    void testEndingLocation() {
        Location endLocation = new Location(
            "end",
            "Exit",
            "Freedom!",
            true,
            null,
            null,
            null
        );
        assertTrue(endLocation.isEndingLocation());
    }

    @Test
    @DisplayName("Test getObjects returns immutable list")
    void testGetObjectsImmutable() {
        List<GameObject> objects = location.getObjects();
        assertThrows(UnsupportedOperationException.class, () -> {
            objects.add(new TestGameObject("new", "New", "New item", true));
        });
    }

    @Test
    @DisplayName("Test getCharacters returns immutable list")
    void testGetCharactersImmutable() {
        List<Character> characters = location.getCharacters();
        assertThrows(UnsupportedOperationException.class, () -> {
            characters.add(new Character("new", "New", "New character"));
        });
    }

    @Test
    @DisplayName("Test getObjectByName")
    void testGetObjectByName() {
        GameObject found = location.getObjectByName("Golden Key");
        assertEquals(testObject, found);
    }

    @Test
    @DisplayName("Test getObjectByName case-insensitive")
    void testGetObjectByNameCaseInsensitive() {
        assertNotNull(location.getObjectByName("golden key"));
        assertNotNull(location.getObjectByName("GOLDEN KEY"));
    }

    @Test
    @DisplayName("Test getObjectByName returns null when not found")
    void testGetObjectByNameNotFound() {
        assertNull(location.getObjectByName("Nonexistent"));
    }

    @Test
    @DisplayName("Test getCharacterByName")
    void testGetCharacterByName() {
        Character found = location.getCharacterByName("Guard");
        assertEquals(testCharacter, found);
    }

    @Test
    @DisplayName("Test getCharacterByName case-insensitive")
    void testGetCharacterByNameCaseInsensitive() {
        assertNotNull(location.getCharacterByName("guard"));
        assertNotNull(location.getCharacterByName("GUARD"));
    }

    @Test
    @DisplayName("Test getCharacterByName returns null when not found")
    void testGetCharacterByNameNotFound() {
        assertNull(location.getCharacterByName("Nonexistent"));
    }

    @Test
    @DisplayName("Test addObject")
    void testAddObject() {
        GameObject newObject = new TestGameObject("sword", "Sword", "A sharp sword", true);
        location.addObject(newObject);
        
        assertEquals(2, location.getObjects().size());
        assertNotNull(location.getObjectByName("Sword"));
    }

    @Test
    @DisplayName("Test addObject with null does nothing")
    void testAddObjectNull() {
        int originalSize = location.getObjects().size();
        location.addObject(null);
        assertEquals(originalSize, location.getObjects().size());
    }

    @Test
    @DisplayName("Test removeObjectByName")
    void testRemoveObjectByName() {
        assertTrue(location.removeObjectByName("Golden Key"));
        assertEquals(0, location.getObjects().size());
        assertNull(location.getObjectByName("Golden Key"));
    }

    @Test
    @DisplayName("Test removeObjectByName case-insensitive")
    void testRemoveObjectByNameCaseInsensitive() {
        assertTrue(location.removeObjectByName("golden key"));
        assertEquals(0, location.getObjects().size());
    }

    @Test
    @DisplayName("Test removeObjectByName returns false when not found")
    void testRemoveObjectByNameNotFound() {
        assertFalse(location.removeObjectByName("Nonexistent"));
    }

    @Test
    @DisplayName("Test removeObject")
    void testRemoveObject() {
        assertTrue(location.removeObject(testObject));
        assertEquals(0, location.getObjects().size());
    }

    @Test
    @DisplayName("Test removeObject with null returns false")
    void testRemoveObjectNull() {
        assertFalse(location.removeObject(null));
    }

    @Test
    @DisplayName("Test removeObject with non-existent object returns false")
    void testRemoveObjectNotFound() {
        GameObject other = new TestGameObject("other", "Other", "Another item", true);
        assertFalse(location.removeObject(other));
    }

    @Test
    @DisplayName("Test removeCharacter")
    void testRemoveCharacter() {
        assertTrue(location.removeCharacter(testCharacter));
        assertEquals(0, location.getCharacters().size());
    }

    @Test
    @DisplayName("Test removeCharacter with null returns false")
    void testRemoveCharacterNull() {
        assertFalse(location.removeCharacter(null));
    }

    @Test
    @DisplayName("Test removeCharacter with non-existent character returns false")
    void testRemoveCharacterNotFound() {
        Character other = new Character("other", "Other", "Another character");
        assertFalse(location.removeCharacter(other));
    }

    @Test
    @DisplayName("Test getConnection")
    void testGetConnection() {
        Connection north = location.getConnection("north");
        assertNotNull(north);
        assertEquals("north", north.getDirection());
        assertEquals("room2", north.getTargetLocationId());
    }

    @Test
    @DisplayName("Test getConnection case-insensitive")
    void testGetConnectionCaseInsensitive() {
        assertNotNull(location.getConnection("NORTH"));
        assertNotNull(location.getConnection("North"));
    }

    @Test
    @DisplayName("Test getConnection returns null for non-existent direction")
    void testGetConnectionNotFound() {
        assertNull(location.getConnection("east"));
    }

    @Test
    @DisplayName("Test getConnections returns immutable map")
    void testGetConnectionsImmutable() {
        Map<String, Connection> conns = location.getConnections();
        assertThrows(UnsupportedOperationException.class, () -> {
            conns.put("east", new Connection("east", "room3", false));
        });
    }

    @Test
    @DisplayName("Test getCurrentDescription includes objects")
    void testGetCurrentDescriptionWithObjects() {
        String description = location.getCurrentDescription();
        assertTrue(description.contains("A simple test room"));
        assertTrue(description.contains("Golden Key"));
        assertTrue(description.contains("You can see:"));
    }

    @Test
    @DisplayName("Test getCurrentDescription includes characters")
    void testGetCurrentDescriptionWithCharacters() {
        String description = location.getCurrentDescription();
        assertTrue(description.contains("Guard"));
        assertTrue(description.contains("Also here:"));
    }

    @Test
    @DisplayName("Test getCurrentDescription includes exits")
    void testGetCurrentDescriptionWithExits() {
        String description = location.getCurrentDescription();
        assertTrue(description.contains("Exits:"));
        assertTrue(description.contains("north"));
        assertTrue(description.contains("south"));
    }

    @Test
    @DisplayName("Test getCurrentDescription with empty location")
    void testGetCurrentDescriptionEmpty() {
        Location emptyLocation = new Location(
            "empty",
            "Empty Room",
            "An empty room",
            false,
            null,
            null,
            null
        );
        
        String description = emptyLocation.getCurrentDescription();
        assertEquals("An empty room", description);
        assertFalse(description.contains("You can see:"));
        assertFalse(description.contains("Also here:"));
        assertFalse(description.contains("Exits:"));
    }

    @Test
    @DisplayName("Test setImagePath and getImagePath")
    void testSetAndGetImagePath() {
        assertNull(location.getImagePath());
        
        location.setImagePath("images/room1.png");
        assertEquals("images/room1.png", location.getImagePath());
    }

    @Test
    @DisplayName("Test Location with null collections")
    void testLocationWithNullCollections() {
        Location nullLocation = new Location(
            "null",
            "Null Room",
            "A room with null collections",
            false,
            null,
            null,
            null
        );
        
        assertTrue(nullLocation.getObjects().isEmpty());
        assertTrue(nullLocation.getCharacters().isEmpty());
        assertTrue(nullLocation.getConnections().isEmpty());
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
