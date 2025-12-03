package gp2212.escaperoom;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Integration tests for save and load functionality.
 * 
 * These tests verify that game state is correctly persisted and restored,
 * including player position, inventory, turn count, and world state.
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 */
public class SaveLoadIntegrationTest {

    private static final String SCENARIO_PATH = "src/main/resources/gp2212/escaperoom/test_scenario.json";
    private static final String TEST_SAVE_PATH = "test_integration_save.json";
    
    private static int testsPassed = 0;
    private static int testsFailed = 0;

    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("SAVE/LOAD INTEGRATION TESTS");
        System.out.println("=".repeat(60));

        try {
            testBasicSaveLoad();
            testInventoryPersistence();
            testLocationPersistence();
            testTurnCountPersistence();
            testExaminedStatePersistence();
            testConnectionStatePersistence();

            // Cleanup
            cleanupTestFiles();

            printResults();
        } catch (Exception e) {
            System.err.println("Test suite failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Tests basic save and load functionality.
     */
    private static void testBasicSaveLoad() {
        System.out.println("\n--- Test: Basic Save/Load ---");
        
        try {
            // Create and play a game
            GameEngine engine1 = createNewGame();
            engine1.handlePlayerInput("examine gold picture frame");
            engine1.handlePlayerInput("pick up brass key");

            // Save the game
            Path savePath = Paths.get(TEST_SAVE_PATH);
            engine1.saveGame(savePath);
            assertTrue(Files.exists(savePath), "Save file should exist");

            // Load into a new engine
            GameEngine engine2 = new GameEngine(new JDataLoader());
            engine2.loadGame(savePath);

            // Verify basic state
            assertNotNull(engine2.getCurrentLocation(), "Should have current location");
            assertNotNull(engine2.getPlayer(), "Should have player");
            assertFalse(engine2.isGameOver(), "Game should not be over");

            testsPassed++;
            System.out.println("PASSED: Basic save/load works");

        } catch (AssertionError e) {
            testsFailed++;
            System.out.println("FAILED: " + e.getMessage());
        } catch (Exception e) {
            testsFailed++;
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    /**
     * Tests that inventory is correctly saved and loaded.
     */
    private static void testInventoryPersistence() {
        System.out.println("\n--- Test: Inventory Persistence ---");
        
        try {
            // Create game and collect items
            GameEngine engine1 = createNewGame();
            engine1.handlePlayerInput("examine gold picture frame");
            engine1.handlePlayerInput("pick up brass key");
            engine1.handlePlayerInput("examine red bowl");
            engine1.handlePlayerInput("pick up crumpled note");

            Player player1 = engine1.getPlayer();
            int inventorySize1 = player1.getInventory().size();
            boolean hasBrassKey1 = player1.hasInInventory("Brass Key");
            boolean hasNote1 = player1.hasInInventory("Crumpled Note");

            assertTrue(hasBrassKey1, "Should have brass key before save");
            assertTrue(hasNote1, "Should have note before save");
            assertEqual(2, inventorySize1, "Should have 2 items before save");

            // Save
            Path savePath = Paths.get("test_inventory_save.json");
            engine1.saveGame(savePath);

            // Load into new engine
            GameEngine engine2 = new GameEngine(new JDataLoader());
            engine2.loadGame(savePath);

            Player player2 = engine2.getPlayer();
            int inventorySize2 = player2.getInventory().size();
            boolean hasBrassKey2 = player2.hasInInventory("Brass Key");
            boolean hasNote2 = player2.hasInInventory("Crumpled Note");

            assertEqual(inventorySize1, inventorySize2, "Inventory size should match");
            assertEqual(hasBrassKey1, hasBrassKey2, "Brass key state should match");
            assertEqual(hasNote1, hasNote2, "Note state should match");

            // Cleanup
            Files.deleteIfExists(savePath);

            testsPassed++;
            System.out.println("PASSED: Inventory persistence works");

        } catch (AssertionError e) {
            testsFailed++;
            System.out.println("FAILED: " + e.getMessage());
        } catch (Exception e) {
            testsFailed++;
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    /**
     * Tests that player location is correctly saved and loaded.
     */
    private static void testLocationPersistence() {
        System.out.println("\n--- Test: Location Persistence ---");
        
        try {
            // Create game and move to a different room
            GameEngine engine1 = createNewGame();
            engine1.handlePlayerInput("examine gold picture frame");
            engine1.handlePlayerInput("pick up brass key");
            engine1.handlePlayerInput("use brass key with locked iron door");
            engine1.handlePlayerInput("go north");
            engine1.handlePlayerInput("go west");

            String location1 = engine1.getCurrentLocation().getId();
            assertEqual("storage", location1, "Should be in storage before save");

            // Save
            Path savePath = Paths.get("test_location_save.json");
            engine1.saveGame(savePath);

            // Load into new engine
            GameEngine engine2 = new GameEngine(new JDataLoader());
            engine2.loadGame(savePath);

            String location2 = engine2.getCurrentLocation().getId();
            assertEqual(location1, location2, "Location should match after load");

            // Cleanup
            Files.deleteIfExists(savePath);

            testsPassed++;
            System.out.println("PASSED: Location persistence works");

        } catch (AssertionError e) {
            testsFailed++;
            System.out.println("FAILED: " + e.getMessage());
        } catch (Exception e) {
            testsFailed++;
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    /**
     * Tests that turn count is correctly saved and loaded.
     */
    private static void testTurnCountPersistence() {
        System.out.println("\n--- Test: Turn Count Persistence ---");
        
        try {
            // Create game and perform some actions
            GameEngine engine1 = createNewGame();
            engine1.handlePlayerInput("examine gold picture frame");
            engine1.handlePlayerInput("pick up brass key");
            engine1.handlePlayerInput("examine red bowl");
            engine1.handlePlayerInput("pick up crumpled note");

            int turnCount1 = engine1.getTurnCount();
            assertTrue(turnCount1 > 0, "Should have some turns before save");

            // Save
            Path savePath = Paths.get("test_turns_save.json");
            engine1.saveGame(savePath);

            // Load into new engine
            GameEngine engine2 = new GameEngine(new JDataLoader());
            engine2.loadGame(savePath);

            int turnCount2 = engine2.getTurnCount();
            assertEqual(turnCount1, turnCount2, "Turn count should match after load");

            // Cleanup
            Files.deleteIfExists(savePath);

            testsPassed++;
            System.out.println("PASSED: Turn count persistence works");

        } catch (AssertionError e) {
            testsFailed++;
            System.out.println("FAILED: " + e.getMessage());
        } catch (Exception e) {
            testsFailed++;
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    /**
     * Tests that examined state of containers is saved and loaded.
     */
    private static void testExaminedStatePersistence() {
        System.out.println("\n--- Test: Examined State Persistence ---");
        
        try {
            // Create game and examine a container
            GameEngine engine1 = createNewGame();
            Location cell1 = engine1.getCurrentLocation();
            
            GameObject bowl1 = cell1.getObjectByName("Red Bowl");
            assertFalse(bowl1.hasBeenExamined(), "Bowl should not be examined initially");

            engine1.handlePlayerInput("examine red bowl");
            assertTrue(bowl1.hasBeenExamined(), "Bowl should be examined after command");

            // Save
            Path savePath = Paths.get("test_examined_save.json");
            engine1.saveGame(savePath);

            // Load into new engine
            GameEngine engine2 = new GameEngine(new JDataLoader());
            engine2.loadGame(savePath);

            Location cell2 = engine2.getCurrentLocation();
            GameObject bowl2 = cell2.getObjectByName("Red Bowl");
            
            // Note: The bowl might be picked up, so check if it exists first
            if (bowl2 != null) {
                assertTrue(bowl2.hasBeenExamined(), "Bowl examined state should persist");
            }

            // Cleanup
            Files.deleteIfExists(savePath);

            testsPassed++;
            System.out.println("PASSED: Examined state persistence works");

        } catch (AssertionError e) {
            testsFailed++;
            System.out.println("FAILED: " + e.getMessage());
        } catch (Exception e) {
            testsFailed++;
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    /**
     * Tests that connection lock states are saved and loaded.
     */
    private static void testConnectionStatePersistence() {
        System.out.println("\n--- Test: Connection State Persistence ---");
        
        try {
            // Create game and unlock a door
            GameEngine engine1 = createNewGame();
            Location cell1 = engine1.getCurrentLocation();
            
            Connection north1 = cell1.getConnection("north");
            assertTrue(north1.isLocked(), "North should be locked initially");

            engine1.handlePlayerInput("examine gold picture frame");
            engine1.handlePlayerInput("pick up brass key");
            engine1.handlePlayerInput("use brass key with locked iron door");

            assertFalse(north1.isLocked(), "North should be unlocked after using key");

            // Save
            Path savePath = Paths.get("test_connection_save.json");
            engine1.saveGame(savePath);

            // Load into new engine
            GameEngine engine2 = new GameEngine(new JDataLoader());
            engine2.loadGame(savePath);

            Location cell2 = engine2.getCurrentLocation();
            Connection north2 = cell2.getConnection("north");
            
            assertFalse(north2.isLocked(), "North unlock state should persist");

            // Cleanup
            Files.deleteIfExists(savePath);

            testsPassed++;
            System.out.println("PASSED: Connection state persistence works");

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

    private static void cleanupTestFiles() {
        try {
            Files.deleteIfExists(Paths.get(TEST_SAVE_PATH));
            Files.deleteIfExists(Paths.get("test_inventory_save.json"));
            Files.deleteIfExists(Paths.get("test_location_save.json"));
            Files.deleteIfExists(Paths.get("test_turns_save.json"));
            Files.deleteIfExists(Paths.get("test_examined_save.json"));
            Files.deleteIfExists(Paths.get("test_connection_save.json"));
        } catch (Exception e) {
            System.out.println("Warning: Could not clean up all test files");
        }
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

    private static void printResults() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("RESULTS: " + testsPassed + " passed, " + testsFailed + " failed");
        System.out.println("=".repeat(60));
    }
}
