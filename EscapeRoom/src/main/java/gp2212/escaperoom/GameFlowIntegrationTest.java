package gp2212.escaperoom;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Integration tests for multi-command game flow sequences.
 * 
 * These tests verify that multiple commands work together correctly,
 * simulating actual player gameplay through the escape room.
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 */
public class GameFlowIntegrationTest {

    private static final String SCENARIO_PATH = "src/main/resources/gp2212/escaperoom/test_scenario.json";
    
    private static int testsPassed = 0;
    private static int testsFailed = 0;

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("GAME FLOW INTEGRATION TESTS");
        System.out.println("=".repeat(60));

        try {
            testExamineAndPickUpFlow();
            testUseKeyOnDoorFlow();
            testMovementSequence();
            testInventoryManagement();
            testContainerDiscovery();
            testTalkingToCharacters();

            printResults();
        } catch (Exception e) {
            System.err.println("Test suite failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Tests the examine -> discover -> pick up flow.
     * 
     * Scenario: Player examines picture frame, discovers brass key, picks it up.
     */
    private static void testExamineAndPickUpFlow() {
        System.out.println("\n--- Test: Examine and Pick Up Flow ---");
        
        try {
            GameEngine engine = createNewGame();
            Player player = engine.getPlayer();
            Location startRoom = engine.getCurrentLocation();

            // Verify we start in the cell
            assertEqual("cell", startRoom.getId(), "Should start in cell");

            // Examine the picture frame (should reveal brass key)
            CommandResult examineResult = engine.handlePlayerInput("examine gold picture frame");
            assertTrue(examineResult.getMessage().contains("brass key"), 
                "Examining frame should reveal brass key");

            // Brass key should now be in the room
            GameObject brassKey = startRoom.getObjectByName("Brass Key");
            assertNotNull(brassKey, "Brass key should be in room after examining frame");

            // Pick up the brass key
            CommandResult pickupResult = engine.handlePlayerInput("pick up brass key");
            assertTrue(pickupResult.getMessage().toLowerCase().contains("pick up"), 
                "Should confirm picking up key");

            // Verify key is in inventory
            assertTrue(player.hasInInventory("Brass Key"), 
                "Brass key should be in inventory");

            // Verify key is no longer in room
            assertNull(startRoom.getObjectByName("Brass Key"), 
                "Brass key should no longer be in room");

            testsPassed++;
            System.out.println("PASSED: Examine and pick up flow works correctly");

        } catch (AssertionError e) {
            testsFailed++;
            System.out.println("FAILED: " + e.getMessage());
        } catch (Exception e) {
            testsFailed++;
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    /**
     * Tests using a key to unlock a door and move through it.
     * 
     * Scenario: Player uses brass key on locked door, door unlocks, player moves north.
     */
    private static void testUseKeyOnDoorFlow() {
        System.out.println("\n--- Test: Use Key on Door Flow ---");
        
        try {
            GameEngine engine = createNewGame();
            Player player = engine.getPlayer();
            Location cell = engine.getCurrentLocation();

            // Get the brass key into inventory
            engine.handlePlayerInput("examine gold picture frame");
            engine.handlePlayerInput("pick up brass key");

            // Verify door is initially locked
            Connection northConnection = cell.getConnection("north");
            assertTrue(northConnection.isLocked(), "North connection should be locked initially");

            // Try to go north before unlocking (should fail)
            CommandResult blockedResult = engine.handlePlayerInput("go north");
            assertTrue(blockedResult.getMessage().toLowerCase().contains("locked"), 
                "Should not be able to go north while locked");

            // Use brass key on locked door
            CommandResult useResult = engine.handlePlayerInput("use brass key with locked iron door");
            assertTrue(useResult.getMessage().toLowerCase().contains("click") || 
                       useResult.getMessage().toLowerCase().contains("unlock") ||
                       useResult.getMessage().toLowerCase().contains("open"), 
                "Using key should unlock the door");

            // Verify door is now unlocked
            assertFalse(northConnection.isLocked(), "North connection should be unlocked");

            // Now go north
            CommandResult moveResult = engine.handlePlayerInput("go north");
            assertEqual("corridor", engine.getCurrentLocation().getId(), 
                "Should be in corridor after moving north");

            testsPassed++;
            System.out.println("PASSED: Use key on door flow works correctly");

        } catch (AssertionError e) {
            testsFailed++;
            System.out.println("FAILED: " + e.getMessage());
        } catch (Exception e) {
            testsFailed++;
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    /**
     * Tests movement between multiple locations.
     * 
     * Scenario: Player moves through cell -> corridor -> storage -> back.
     */
    private static void testMovementSequence() {
        System.out.println("\n--- Test: Movement Sequence ---");
        
        try {
            GameEngine engine = createNewGame();
            
            // Unlock and move to corridor
            engine.handlePlayerInput("examine gold picture frame");
            engine.handlePlayerInput("pick up brass key");
            engine.handlePlayerInput("use brass key with locked iron door");
            engine.handlePlayerInput("go north");

            assertEqual("corridor", engine.getCurrentLocation().getId(), "Should be in corridor");

            // Move west to storage
            engine.handlePlayerInput("go west");
            assertEqual("storage", engine.getCurrentLocation().getId(), "Should be in storage");

            // Move back east to corridor
            engine.handlePlayerInput("go east");
            assertEqual("corridor", engine.getCurrentLocation().getId(), "Should be back in corridor");

            // Move south to cell
            engine.handlePlayerInput("go south");
            assertEqual("cell", engine.getCurrentLocation().getId(), "Should be back in cell");

            testsPassed++;
            System.out.println("PASSED: Movement sequence works correctly");

        } catch (AssertionError e) {
            testsFailed++;
            System.out.println("FAILED: " + e.getMessage());
        } catch (Exception e) {
            testsFailed++;
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    /**
     * Tests picking up, dropping, and moving items between locations.
     */
    private static void testInventoryManagement() {
        System.out.println("\n--- Test: Inventory Management ---");
        
        try {
            GameEngine engine = createNewGame();
            Player player = engine.getPlayer();

            // Get brass key
            engine.handlePlayerInput("examine gold picture frame");
            engine.handlePlayerInput("pick up brass key");
            
            // Also get the note from the bowl
            engine.handlePlayerInput("examine red bowl");
            engine.handlePlayerInput("pick up crumpled note");

            // Verify both items in inventory
            assertTrue(player.hasInInventory("Brass Key"), "Should have brass key");
            assertTrue(player.hasInInventory("Crumpled Note"), "Should have crumpled note");
            assertEqual(2, player.getInventory().size(), "Should have 2 items");

            // Drop the note
            engine.handlePlayerInput("drop crumpled note");
            assertFalse(player.hasInInventory("Crumpled Note"), "Should not have note after dropping");
            assertEqual(1, player.getInventory().size(), "Should have 1 item after dropping");

            // Note should be back in the room
            Location cell = engine.getCurrentLocation();
            assertNotNull(cell.getObjectByName("Crumpled Note"), "Note should be in room");

            // Pick it back up
            engine.handlePlayerInput("pick up crumpled note");
            assertTrue(player.hasInInventory("Crumpled Note"), "Should have note again");

            testsPassed++;
            System.out.println("PASSED: Inventory management works correctly");

        } catch (AssertionError e) {
            testsFailed++;
            System.out.println("FAILED: " + e.getMessage());
        } catch (Exception e) {
            testsFailed++;
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    /**
     * Tests that examining containers reveals hidden objects.
     */
    private static void testContainerDiscovery() {
        System.out.println("\n--- Test: Container Discovery ---");
        
        try {
            GameEngine engine = createNewGame();
            Location cell = engine.getCurrentLocation();

            // Red bowl contains hidden note - verify note is NOT directly accessible
            GameObject bowl = cell.getObjectByName("Red Bowl");
            assertNotNull(bowl, "Bowl should exist");
            assertTrue(bowl.isContainer(), "Bowl should be a container");
            assertFalse(bowl.hasBeenExamined(), "Bowl should not be examined yet");

            // Note should not be in room yet
            assertNull(cell.getObjectByName("Crumpled Note"), "Note should not be visible yet");

            // Examine the bowl
            CommandResult result = engine.handlePlayerInput("examine red bowl");
            
            // Bowl should now be marked as examined
            assertTrue(bowl.hasBeenExamined(), "Bowl should be marked as examined");

            // Note should now be in the room
            assertNotNull(cell.getObjectByName("Crumpled Note"), "Note should be visible after examining bowl");

            // Examining again should NOT reveal more items
            int objectCountBefore = cell.getObjects().size();
            engine.handlePlayerInput("examine red bowl");
            int objectCountAfter = cell.getObjects().size();
            assertEqual(objectCountBefore, objectCountAfter, "Re-examining should not add more objects");

            testsPassed++;
            System.out.println("PASSED: Container discovery works correctly");

        } catch (AssertionError e) {
            testsFailed++;
            System.out.println("FAILED: " + e.getMessage());
        } catch (Exception e) {
            testsFailed++;
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    /**
     * Tests talking to NPCs and dialogue progression.
     */
    private static void testTalkingToCharacters() {
        System.out.println("\n--- Test: Talking to Characters ---");
        
        try {
            GameEngine engine = createNewGame();
            Location cell = engine.getCurrentLocation();

            // Verify old prisoner is in the cell
            Character prisoner = cell.getCharacterByName("Old Prisoner");
            assertNotNull(prisoner, "Old prisoner should be in cell");

            // Talk to prisoner - should get first dialogue
            CommandResult talk1 = engine.handlePlayerInput("talk old prisoner");
            assertTrue(talk1.getMessage().contains("says"), "Should show prisoner speaking");

            // Talk again - should get second dialogue
            CommandResult talk2 = engine.handlePlayerInput("talk old prisoner");
            assertTrue(talk2.getMessage().contains("says"), "Should show prisoner speaking again");
            
            // Dialogues should be different (progressing through lines)
            assertFalse(talk1.getMessage().equals(talk2.getMessage()), 
                "Dialogue should progress to next line");

            testsPassed++;
            System.out.println("PASSED: Character dialogue works correctly");

        } catch (AssertionError e) {
            testsFailed++;
            System.out.println("FAILED: " + e.getMessage());
        } catch (Exception e) {
            testsFailed++;
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    // ==================== Helper Methods ====================

    private static GameEngine createNewGame() throws Exception {
        GameEngine engine = new GameEngine(new JDataLoader());
        engine.startNewGame(Paths.get(SCENARIO_PATH));
        return engine;
    }

    private static void assertEqual(Object expected, Object actual, String message) {
        if (expected == null && actual == null) return;
        if (expected == null || !expected.equals(actual)) {
            throw new AssertionError(message + " (expected: " + expected + ", actual: " + actual + ")");
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertNotNull(Object obj, String message) {
        if (obj == null) {
            throw new AssertionError(message);
        }
    }

    private static void assertNull(Object obj, String message) {
        if (obj != null) {
            throw new AssertionError(message);
        }
    }

    private static void printResults() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("RESULTS: " + testsPassed + " passed, " + testsFailed + " failed");
        System.out.println("=".repeat(60));
    }
}
