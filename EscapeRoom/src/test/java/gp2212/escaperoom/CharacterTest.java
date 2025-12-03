package gp2212.escaperoom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit tests for Character class
 */
class CharacterTest {

    private Character testCharacter;

    @BeforeEach
    void setUp() {
        testCharacter = new Character("guard", "Prison Guard", "A stern looking guard");
    }

    @Test
    @DisplayName("Test Character constructor")
    void testConstructor() {
        assertEquals("guard", testCharacter.getId());
        assertEquals("Prison Guard", testCharacter.getName());
        assertEquals("A stern looking guard", testCharacter.getDescription());
        assertFalse(testCharacter.canBePickedUp()); // Characters can't be picked up
    }

    @Test
    @DisplayName("Test addDialogueLine")
    void testAddDialogueLine() {
        testCharacter.addDialogueLine("Hello there!");
        testCharacter.addDialogueLine("How can I help?");
        
        assertEquals("Hello there!", testCharacter.getNextDialogueLine());
        assertEquals("How can I help?", testCharacter.getNextDialogueLine());
    }

    @Test
    @DisplayName("Test addDialogueLine with null throws exception")
    void testAddDialogueLineNull() {
        assertThrows(NullPointerException.class, () -> {
            testCharacter.addDialogueLine(null);
        });
    }

    @Test
    @DisplayName("Test getNextDialogueLine returns null when no more lines")
    void testGetNextDialogueLineEmpty() {
        assertNull(testCharacter.getNextDialogueLine());
    }

    @Test
    @DisplayName("Test getNextDialogueLine progresses through dialogue")
    void testGetNextDialogueLineProgression() {
        testCharacter.addDialogueLine("Line 1");
        testCharacter.addDialogueLine("Line 2");
        testCharacter.addDialogueLine("Line 3");
        
        assertEquals("Line 1", testCharacter.getNextDialogueLine());
        assertEquals("Line 2", testCharacter.getNextDialogueLine());
        assertEquals("Line 3", testCharacter.getNextDialogueLine());
        assertNull(testCharacter.getNextDialogueLine());
    }

    @Test
    @DisplayName("Test resetDialogue")
    void testResetDialogue() {
        testCharacter.addDialogueLine("Line 1");
        testCharacter.addDialogueLine("Line 2");
        
        assertEquals("Line 1", testCharacter.getNextDialogueLine());
        assertEquals("Line 2", testCharacter.getNextDialogueLine());
        
        testCharacter.resetDialogue();
        
        assertEquals("Line 1", testCharacter.getNextDialogueLine());
        assertEquals("Line 2", testCharacter.getNextDialogueLine());
    }

    @Test
    @DisplayName("Test character inherits from GameObject")
    void testInheritance() {
        assertTrue(testCharacter instanceof GameObject);
    }

    @Test
    @DisplayName("Test character has no attributes by default")
    void testNoAttributesByDefault() {
        assertTrue(testCharacter.getAttributes().isEmpty());
    }

    @Test
    @DisplayName("Test multiple dialogue cycles with reset")
    void testMultipleDialogueCycles() {
        testCharacter.addDialogueLine("Greeting");
        testCharacter.addDialogueLine("Question");
        testCharacter.addDialogueLine("Farewell");
        
        // First cycle
        testCharacter.getNextDialogueLine();
        testCharacter.getNextDialogueLine();
        testCharacter.getNextDialogueLine();
        assertNull(testCharacter.getNextDialogueLine());
        
        // Reset and second cycle
        testCharacter.resetDialogue();
        assertEquals("Greeting", testCharacter.getNextDialogueLine());
        assertEquals("Question", testCharacter.getNextDialogueLine());
        assertEquals("Farewell", testCharacter.getNextDialogueLine());
        assertNull(testCharacter.getNextDialogueLine());
    }
}
