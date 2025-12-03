package gp2212.escaperoom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * JUnit tests for GameObject class
 */
class GameObjectTest {

    private GameObject testObject;
    private GameObject container;

    @BeforeEach
    void setUp() {
        testObject = new TestGameObject("key1", "Golden Key", "A shiny golden key", true);
        container = new TestGameObject("chest", "Wooden Chest", "A large wooden chest", false);
    }

    @Test
    @DisplayName("Test GameObject constructor initializes fields correctly")
    void testConstructor() {
        assertEquals("key1", testObject.getId());
        assertEquals("Golden Key", testObject.getName());
        assertEquals("A shiny golden key", testObject.getDescription());
        assertTrue(testObject.canBePickedUp());
    }

    @Test
    @DisplayName("Test constructor throws exception for null id")
    void testConstructorNullId() {
        assertThrows(NullPointerException.class, () -> {
            new TestGameObject(null, "Name", "Description", true);
        });
    }

    @Test
    @DisplayName("Test constructor throws exception for null name")
    void testConstructorNullName() {
        assertThrows(NullPointerException.class, () -> {
            new TestGameObject("id", null, "Description", true);
        });
    }

    @Test
    @DisplayName("Test constructor throws exception for null description")
    void testConstructorNullDescription() {
        assertThrows(NullPointerException.class, () -> {
            new TestGameObject("id", "Name", null, true);
        });
    }

    @Test
    @DisplayName("Test setName and getName")
    void testSetAndGetName() {
        testObject.setName("Silver Key");
        assertEquals("Silver Key", testObject.getName());
    }

    @Test
    @DisplayName("Test setName with null throws exception")
    void testSetNameNull() {
        assertThrows(NullPointerException.class, () -> {
            testObject.setName(null);
        });
    }

    @Test
    @DisplayName("Test setDescription and getDescription")
    void testSetAndGetDescription() {
        testObject.setDescription("A tarnished key");
        assertEquals("A tarnished key", testObject.getDescription());
    }

    @Test
    @DisplayName("Test setDescription with null throws exception")
    void testSetDescriptionNull() {
        assertThrows(NullPointerException.class, () -> {
            testObject.setDescription(null);
        });
    }

    @Test
    @DisplayName("Test setAttribute")
    void testSetAttribute() {
        testObject.setAttribute("sharp", true);
        assertTrue(testObject.hasAttribute("sharp"));
        
        testObject.setAttribute("heavy", false);
        assertFalse(testObject.hasAttribute("heavy"));
    }

    @Test
    @DisplayName("Test hasAttribute is case-insensitive")
    void testHasAttributeCaseInsensitive() {
        testObject.setAttribute("SHARP", true);
        assertTrue(testObject.hasAttribute("sharp"));
        assertTrue(testObject.hasAttribute("Sharp"));
        assertTrue(testObject.hasAttribute("SHARP"));
    }

    @Test
    @DisplayName("Test hasAttribute returns false for non-existent attribute")
    void testHasAttributeNonExistent() {
        assertFalse(testObject.hasAttribute("nonexistent"));
    }

    @Test
    @DisplayName("Test getAttributes returns all attributes")
    void testGetAttributes() {
        testObject.setAttribute("sharp", true);
        testObject.setAttribute("metal", true);
        testObject.setAttribute("heavy", false);
        
        var attributes = testObject.getAttributes();
        assertEquals(3, attributes.size());
        assertTrue(attributes.containsKey("sharp"));
        assertTrue(attributes.containsKey("metal"));
        assertTrue(attributes.containsKey("heavy"));
    }

    @Test
    @DisplayName("Test container functionality - addContainedObject")
    void testAddContainedObject() {
        GameObject coin = new TestGameObject("coin", "Gold Coin", "A shiny coin", true);
        container.addContainedObject(coin);
        
        assertTrue(container.isContainer());
        assertEquals(1, container.getContainedObjects().size());
    }

    @Test
    @DisplayName("Test addContainedObject with null does nothing")
    void testAddContainedObjectNull() {
        container.addContainedObject(null);
        assertFalse(container.isContainer());
    }

    @Test
    @DisplayName("Test getContainedObjects returns copy")
    void testGetContainedObjects() {
        GameObject coin = new TestGameObject("coin", "Gold Coin", "A shiny coin", true);
        container.addContainedObject(coin);
        
        List<GameObject> contained = container.getContainedObjects();
        assertEquals(1, contained.size());
        assertEquals(coin, contained.get(0));
    }

    @Test
    @DisplayName("Test removeAllContainedObjects")
    void testRemoveAllContainedObjects() {
        GameObject coin1 = new TestGameObject("coin1", "Gold Coin", "A shiny coin", true);
        GameObject coin2 = new TestGameObject("coin2", "Silver Coin", "A silver coin", true);
        
        container.addContainedObject(coin1);
        container.addContainedObject(coin2);
        
        List<GameObject> removed = container.removeAllContainedObjects();
        
        assertEquals(2, removed.size());
        assertEquals(0, container.getContainedObjects().size());
        assertFalse(container.isContainer());
    }

    @Test
    @DisplayName("Test hasBeenExamined and markAsExamined")
    void testExaminedState() {
        assertFalse(container.hasBeenExamined());
        
        container.markAsExamined();
        
        assertTrue(container.hasBeenExamined());
    }

    @Test
    @DisplayName("Test isContainer returns true when object contains items")
    void testIsContainer() {
        assertFalse(container.isContainer());
        
        GameObject item = new TestGameObject("item", "Item", "An item", true);
        container.addContainedObject(item);
        
        assertTrue(container.isContainer());
    }

    @Test
    @DisplayName("Test toString returns formatted string")
    void testToString() {
        String result = testObject.toString();
        assertTrue(result.contains("Golden Key"));
        assertTrue(result.contains("key1"));
        assertTrue(result.contains("A shiny golden key"));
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
