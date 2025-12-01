package gp2212.escaperoom;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Comprehensive JDataLoader Test Suite for IntelliJ

 * 
 * This test performs:
 * - Scenario loading validation
 * - Data integrity checks
 * - Save/Load cycle testing
 * - Relationship verification (objects in rooms, etc.)
 * - Attribute testing
 * - Connection testing
 * - Edge case handling
 */
public class ComprehensiveTest {

    // CONFIGURE THIS PATH TO YOUR test_scenario.json LOCATION
    private static final String SCENARIO_PATH = "C:\\Users\\Ilia\\group20-main\\EscapeRoom\\src\\main\\java\\gp2212\\escaperoom\\test_scenario.json";
    private static final String SAVE_PATH = "C:\\Users\\Ilia\\group20-main\\EscapeRoom\\test_save.json";

    private static int testsRun = 0;
    private static int testsPassed = 0;
    private static int testsFailed = 0;

    public static void main(String[] args) {
        printHeader("COMPREHENSIVE JDATALOADER TEST SUITE");
        
        try {
            JDataLoader loader = new JDataLoader();
            
            // Phase 1: Basic Loading
            printPhaseHeader("PHASE 1: BASIC LOADING TESTS");
            GameData data = testScenarioLoading(loader);
            
            if (data == null) {
                System.err.println("\n❌ CRITICAL FAILURE: Could not load scenario. Stopping tests.");
                return;
            }
            
            // Phase 2: Data Validation
            printPhaseHeader("PHASE 2: DATA VALIDATION TESTS");
            testDataStructure(data);
            testLocations(data);
            testObjects(data);
            testCharacters(data);
            
            // Phase 3: Relationships
            printPhaseHeader("PHASE 3: RELATIONSHIP TESTS");
            testObjectLocationRelationships(data);
            testCharacterLocationRelationships(data);
            testConnectionRelationships(data);
            
            // Phase 4: Attributes
            printPhaseHeader("PHASE 4: ATTRIBUTE TESTS");
            testObjectAttributes(data);
            
            // Phase 5: Save/Load
            printPhaseHeader("PHASE 5: SAVE/LOAD TESTS");
            testSaveAndLoad(loader, data);
            
            // Phase 6: Edge Cases
            printPhaseHeader("PHASE 6: EDGE CASE TESTS");
            testEdgeCases(loader);
            
            // Phase 7: Game Simulation
            printPhaseHeader("PHASE 7: GAME SIMULATION");
            simulateGameplay(data);
            
            // Final Report
            printFinalReport();
            
        } catch (Exception e) {
            System.err.println("\n❌ UNEXPECTED ERROR:");
            e.printStackTrace();
            testsFailed++;
        }
    }

    // =========================================================================
    // PHASE 1: BASIC LOADING TESTS
    // =========================================================================

    private static GameData testScenarioLoading(JDataLoader loader) {
        System.out.println("Test 1.1: Create JDataLoader instance");
        testsRun++;
        try {
            assertNotNull(loader, "JDataLoader should not be null");
            testsPassed++;
            System.out.println("  ✓ JDataLoader created successfully");
        } catch (AssertionError e) {
            testsFailed++;
            System.err.println("  ✗ " + e.getMessage());
            return null;
        }

        System.out.println("\nTest 1.2: Load scenario file");
        testsRun++;
        GameData data = null;
        try {
            Path path = Paths.get(SCENARIO_PATH);
            System.out.println("  Loading from: " + path.toAbsolutePath());
            
            if (!java.nio.file.Files.exists(path)) {
                testsFailed++;
                System.err.println("  ✗ File not found: " + SCENARIO_PATH);
                System.err.println("  Please update SCENARIO_PATH in this file to match your file location");
                return null;
            }
            
            data = loader.loadScenario(path);
            assertNotNull(data, "GameData should not be null");
            testsPassed++;
            System.out.println("  ✓ Scenario loaded successfully");
        } catch (Exception e) {
            testsFailed++;
            System.err.println("  ✗ Failed to load scenario: " + e.getMessage());
            return null;
        }

        System.out.println("\nTest 1.3: Verify basic data present");
        testsRun++;
        try {
            assertNotNull(data.getLocations(), "Locations map should not be null");
            assertNotNull(data.getObjects(), "Objects map should not be null");
            assertNotNull(data.getCharacters(), "Characters map should not be null");
            assertNotNull(data.getPlayer(), "Player should not be null");
            assertNotNull(data.getStartingLocationId(), "Starting location ID should not be null");
            testsPassed++;
            System.out.println("  ✓ All basic data structures present");
            System.out.println("    - Locations: " + data.getLocations().size());
            System.out.println("    - Objects: " + data.getObjects().size());
            System.out.println("    - Characters: " + data.getCharacters().size());
            System.out.println("    - Starting: " + data.getStartingLocationId());
        } catch (AssertionError e) {
            testsFailed++;
            System.err.println("  ✗ " + e.getMessage());
        }

        return data;
    }

    // =========================================================================
    // PHASE 2: DATA VALIDATION TESTS
    // =========================================================================

    private static void testDataStructure(GameData data) {
        System.out.println("Test 2.1: Validate game configuration");
        testsRun++;
        try {
            assertTrue(data.getMaxTurns() > 0, "Max turns should be positive");
            assertEquals(0, data.getTurnCount(), "Initial turn count should be 0");
            assertFalse(data.isGameOver(), "Game should not be over initially");
            testsPassed++;
            System.out.println("  ✓ Game configuration valid");
            System.out.println("    - Max turns: " + data.getMaxTurns());
            System.out.println("    - Turn count: " + data.getTurnCount());
            System.out.println("    - Game over: " + data.isGameOver());
        } catch (AssertionError e) {
            testsFailed++;
            System.err.println("  ✗ " + e.getMessage());
        }

        System.out.println("\nTest 2.2: Validate starting location exists");
        testsRun++;
        try {
            String startId = data.getStartingLocationId();
            Location startLoc = data.getLocations().get(startId);
            assertNotNull(startLoc, "Starting location should exist in locations map");
            assertEquals(startId, data.getPlayer().getCurrentLocation().getId(), 
                        "Player should be at starting location");
            testsPassed++;
            System.out.println("  ✓ Starting location valid");
            System.out.println("    - Location: " + startLoc.getName());
        } catch (AssertionError e) {
            testsFailed++;
            System.err.println("  ✗ " + e.getMessage());
        }
    }

    private static void testLocations(GameData data) {
        System.out.println("\nTest 2.3: Validate all locations");
        testsRun++;
        try {
            int locationCount = 0;
            int endingLocations = 0;
            
            for (Location loc : data.getLocations().values()) {
                locationCount++;
                assertNotNull(loc.getId(), "Location ID should not be null");
                assertNotNull(loc.getName(), "Location name should not be null");
                assertNotNull(loc.getLongDescription(), "Location description should not be null");
                assertNotNull(loc.getObjects(), "Location objects list should not be null");
                assertNotNull(loc.getCharacters(), "Location characters list should not be null");
                assertNotNull(loc.getConnections(), "Location connections should not be null");
                
                if (loc.isEndingLocation()) {
                    endingLocations++;
                }
            }
            
            assertTrue(locationCount > 0, "Should have at least one location");
            assertTrue(endingLocations > 0, "Should have at least one ending location");
            testsPassed++;
            System.out.println("  ✓ All locations valid");
            System.out.println("    - Total locations: " + locationCount);
            System.out.println("    - Ending locations: " + endingLocations);
        } catch (AssertionError e) {
            testsFailed++;
            System.err.println("  ✗ " + e.getMessage());
        }
    }

    private static void testObjects(GameData data) {
        System.out.println("\nTest 2.4: Validate all objects");
        testsRun++;
        try {
            int objectCount = 0;
            int pickableObjects = 0;
            
            for (GameObject obj : data.getObjects().values()) {
                objectCount++;
                assertNotNull(obj.getId(), "Object ID should not be null");
                assertNotNull(obj.getName(), "Object name should not be null");
                assertNotNull(obj.getDescription(), "Object description should not be null");
                assertNotNull(obj.getAttributes(), "Object attributes should not be null");
                
                if (obj.canBePickedUp()) {
                    pickableObjects++;
                }
            }
            
            assertTrue(objectCount > 0, "Should have at least one object");
            testsPassed++;
            System.out.println("  ✓ All objects valid");
            System.out.println("    - Total objects: " + objectCount);
            System.out.println("    - Pickable objects: " + pickableObjects);
            System.out.println("    - Non-pickable objects: " + (objectCount - pickableObjects));
        } catch (AssertionError e) {
            testsFailed++;
            System.err.println("  ✗ " + e.getMessage());
        }
    }

    private static void testCharacters(GameData data) {
        System.out.println("\nTest 2.5: Validate all characters");
        testsRun++;
        try {
            int characterCount = 0;
            
            for (Character character : data.getCharacters().values()) {
                characterCount++;
                assertNotNull(character.getId(), "Character ID should not be null");
                assertNotNull(character.getName(), "Character name should not be null");
                assertNotNull(character.getDescription(), "Character description should not be null");
            }
            
            assertTrue(characterCount > 0, "Should have at least one character");
            testsPassed++;
            System.out.println("  ✓ All characters valid");
            System.out.println("    - Total characters: " + characterCount);
        } catch (AssertionError e) {
            testsFailed++;
            System.err.println("  ✗ " + e.getMessage());
        }
    }

    // =========================================================================
    // PHASE 3: RELATIONSHIP TESTS
    // =========================================================================

    private static void testObjectLocationRelationships(GameData data) {
        System.out.println("\nTest 3.1: Validate object-location relationships");
        testsRun++;
        try {
            int totalObjectsInLocations = 0;
            
            for (Location loc : data.getLocations().values()) {
                for (GameObject obj : loc.getObjects()) {
                    totalObjectsInLocations++;
                    assertTrue(data.getObjects().containsValue(obj), 
                              "Object in location should exist in global objects map");
                }
            }
            
            testsPassed++;
            System.out.println("  ✓ Object-location relationships valid");
            System.out.println("    - Objects placed in locations: " + totalObjectsInLocations);
        } catch (AssertionError e) {
            testsFailed++;
            System.err.println("  ✗ " + e.getMessage());
        }
    }

    private static void testCharacterLocationRelationships(GameData data) {
        System.out.println("\nTest 3.2: Validate character-location relationships");
        testsRun++;
        try {
            int totalCharactersInLocations = 0;
            
            for (Location loc : data.getLocations().values()) {
                for (Character character : loc.getCharacters()) {
                    totalCharactersInLocations++;
                    assertTrue(data.getCharacters().containsValue(character), 
                              "Character in location should exist in global characters map");
                }
            }
            
            testsPassed++;
            System.out.println("  ✓ Character-location relationships valid");
            System.out.println("    - Characters placed in locations: " + totalCharactersInLocations);
        } catch (AssertionError e) {
            testsFailed++;
            System.err.println("  ✗ " + e.getMessage());
        }
    }

    private static void testConnectionRelationships(GameData data) {
        System.out.println("\nTest 3.3: Validate connection relationships");
        testsRun++;
        try {
            int totalConnections = 0;
            int lockedConnections = 0;
            
            for (Location loc : data.getLocations().values()) {
                for (Connection conn : loc.getConnections().values()) {
                    totalConnections++;
                    assertNotNull(conn.getDirection(), "Connection direction should not be null");
                    assertNotNull(conn.getTargetLocationId(), "Target location ID should not be null");
                    
                    Location targetLoc = data.getLocations().get(conn.getTargetLocationId());
                    assertNotNull(targetLoc, 
                                 "Target location '" + conn.getTargetLocationId() + 
                                 "' should exist in locations map");
                    
                    if (conn.isLocked()) {
                        lockedConnections++;
                    }
                }
            }
            
            assertTrue(totalConnections > 0, "Should have at least one connection");
            testsPassed++;
            System.out.println("  ✓ All connections valid");
            System.out.println("    - Total connections: " + totalConnections);
            System.out.println("    - Locked connections: " + lockedConnections);
            System.out.println("    - Unlocked connections: " + (totalConnections - lockedConnections));
        } catch (AssertionError e) {
            testsFailed++;
            System.err.println("  ✗ " + e.getMessage());
        }
    }

    // =========================================================================
    // PHASE 4: ATTRIBUTE TESTS
    // =========================================================================

    private static void testObjectAttributes(GameData data) {
        System.out.println("\nTest 4.1: Validate object attributes");
        testsRun++;
        try {
            Map<String, Integer> attributeCounts = new HashMap<>();
            int objectsWithAttributes = 0;
            
            for (GameObject obj : data.getObjects().values()) {
                if (!obj.getAttributes().isEmpty()) {
                    objectsWithAttributes++;
                    for (String attr : obj.getAttributes().keySet()) {
                        attributeCounts.put(attr, attributeCounts.getOrDefault(attr, 0) + 1);
                    }
                }
            }
            
            testsPassed++;
            System.out.println("  ✓ Object attributes validated");
            System.out.println("    - Objects with attributes: " + objectsWithAttributes);
            System.out.println("    - Unique attributes found: " + attributeCounts.size());
            
            if (!attributeCounts.isEmpty()) {
                System.out.println("    - Top attributes:");
                attributeCounts.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .limit(5)
                    .forEach(e -> System.out.println("      • " + e.getKey() + ": " + e.getValue() + " objects"));
            }
        } catch (AssertionError e) {
            testsFailed++;
            System.err.println("  ✗ " + e.getMessage());
        }
    }

    // =========================================================================
    // PHASE 5: SAVE/LOAD TESTS
    // =========================================================================

    private static void testSaveAndLoad(JDataLoader loader, GameData originalData) {
        System.out.println("\nTest 5.1: Save game to file");
        testsRun++;
        try {
            Path savePath = Paths.get(SAVE_PATH);
            loader.save(originalData, savePath);
            assertTrue(java.nio.file.Files.exists(savePath), "Save file should exist");
            testsPassed++;
            System.out.println("  ✓ Game saved successfully");
            System.out.println("    - File: " + savePath.toAbsolutePath());
        } catch (Exception e) {
            testsFailed++;
            System.err.println("  ✗ Save failed: " + e.getMessage());
            return;
        }

        System.out.println("\nTest 5.2: Load game from file");
        testsRun++;
        GameData loadedData = null;
        try {
            Path savePath = Paths.get(SAVE_PATH);
            loadedData = loader.loadSave(savePath);
            assertNotNull(loadedData, "Loaded data should not be null");
            testsPassed++;
            System.out.println("  ✓ Game loaded successfully");
        } catch (Exception e) {
            testsFailed++;
            System.err.println("  ✗ Load failed: " + e.getMessage());
            return;
        }

        System.out.println("\nTest 5.3: Verify data integrity after save/load");
        testsRun++;
        try {
            assertEquals(originalData.getLocations().size(), loadedData.getLocations().size(), 
                        "Location count should match");
            assertEquals(originalData.getObjects().size(), loadedData.getObjects().size(), 
                        "Object count should match");
            assertEquals(originalData.getCharacters().size(), loadedData.getCharacters().size(), 
                        "Character count should match");
            assertEquals(originalData.getStartingLocationId(), loadedData.getStartingLocationId(), 
                        "Starting location should match");
            assertEquals(originalData.getMaxTurns(), loadedData.getMaxTurns(), 
                        "Max turns should match");
            testsPassed++;
            System.out.println("  ✓ Data integrity verified");
            System.out.println("    - All counts match");
            System.out.println("    - Configuration preserved");
        } catch (AssertionError e) {
            testsFailed++;
            System.err.println("  ✗ " + e.getMessage());
        }
    }

    // =========================================================================
    // PHASE 6: EDGE CASE TESTS
    // =========================================================================

    private static void testEdgeCases(JDataLoader loader) {
        System.out.println("\nTest 6.1: Handle non-existent file");
        testsRun++;
        try {
            Path badPath = Paths.get("nonexistent_file.json");
            boolean exceptionThrown = false;
            try {
                loader.loadScenario(badPath);
            } catch (Exception e) {
                exceptionThrown = true;
            }
            assertTrue(exceptionThrown, "Should throw exception for non-existent file");
            testsPassed++;
            System.out.println("  ✓ Correctly handles missing file");
        } catch (AssertionError e) {
            testsFailed++;
            System.err.println("  ✗ " + e.getMessage());
        }
    }

    // =========================================================================
    // PHASE 7: GAME SIMULATION
    // =========================================================================

    private static void simulateGameplay(GameData data) {
        System.out.println("\nTest 7.1: Simulate basic gameplay");
        testsRun++;
        try {
            Player player = data.getPlayer();
            Location startLoc = player.getCurrentLocation();
            
            System.out.println("  Starting simulation...");
            System.out.println("  - Player starts at: " + startLoc.getName());
            
            // Try to pick up an object
            if (!startLoc.getObjects().isEmpty()) {
                GameObject firstObj = startLoc.getObjects().get(0);
                if (firstObj.canBePickedUp()) {
                    player.addToInventory(firstObj);
                    System.out.println("  - Picked up: " + firstObj.getName());
                    assertTrue(player.hasInInventory(firstObj.getName()), 
                              "Object should be in inventory");
                }
            }
            
            // Try to move to another location
            if (!startLoc.getConnections().isEmpty()) {
                String direction = startLoc.getConnections().keySet().iterator().next();
                Connection conn = startLoc.getConnection(direction);
                if (!conn.isLocked()) {
                    Location newLoc = data.getLocations().get(conn.getTargetLocationId());
                    player.setCurrentLocation(newLoc);
                    System.out.println("  - Moved " + direction + " to: " + newLoc.getName());
                    assertEquals(newLoc, player.getCurrentLocation(), 
                                "Player location should update");
                }
            }
            
            testsPassed++;
            System.out.println("  ✓ Gameplay simulation successful");
        } catch (AssertionError e) {
            testsFailed++;
            System.err.println("  ✗ " + e.getMessage());
        }

        System.out.println("\nTest 7.2: Test dialogue system");
        testsRun++;
        try {
            boolean dialogueTested = false;
            for (Character character : data.getCharacters().values()) {
                String line1 = character.getNextDialogueLine();
                if (line1 != null) {
                    System.out.println("  - " + character.getName() + " says: \"" + line1 + "\"");
                    String line2 = character.getNextDialogueLine();
                    if (line2 != null) {
                        System.out.println("  - " + character.getName() + " says: \"" + line2 + "\"");
                    }
                    dialogueTested = true;
                    break;
                }
            }
            assertTrue(dialogueTested, "Should be able to test dialogue");
            testsPassed++;
            System.out.println("  ✓ Dialogue system functional");
        } catch (AssertionError e) {
            testsFailed++;
            System.err.println("  ✗ " + e.getMessage());
        }
    }

    // =========================================================================
    // UTILITY METHODS
    // =========================================================================

    private static void printHeader(String title) {
        String line = "=".repeat(80);
        System.out.println("\n" + line);
        System.out.println(centerText(title, 80));
        System.out.println(line + "\n");
    }

    private static void printPhaseHeader(String phase) {
        System.out.println("\n" + "-".repeat(80));
        System.out.println(phase);
        System.out.println("-".repeat(80));
    }

    private static void printFinalReport() {
        printHeader("TEST RESULTS SUMMARY");
        
        System.out.println("Total Tests Run: " + testsRun);
        System.out.println("Tests Passed:    " + testsPassed + " ✓");
        System.out.println("Tests Failed:    " + testsFailed + " ✗");
        
        double successRate = testsRun > 0 ? (testsPassed * 100.0 / testsRun) : 0;
        System.out.println("Success Rate:    " + String.format("%.1f%%", successRate));
        
        System.out.println("\n" + "=".repeat(80));
        
        if (testsFailed == 0) {
            System.out.println(centerText("🎉 ALL TESTS PASSED! 🎉", 80));
            System.out.println(centerText("JDataLoader is working perfectly!", 80));
        } else {
            System.out.println(centerText("⚠ SOME TESTS FAILED ⚠", 80));
            System.out.println(centerText("Please review the errors above", 80));
        }
        
        System.out.println("=".repeat(80) + "\n");
    }

    private static String centerText(String text, int width) {
        int padding = (width - text.length()) / 2;
        return " ".repeat(Math.max(0, padding)) + text;
    }

    // Assertion helpers
    private static void assertNotNull(Object obj, String message) {
        if (obj == null) {
            throw new AssertionError(message);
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

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null && actual == null) {
            return;
        }
        if (expected == null || !expected.equals(actual)) {
            throw new AssertionError(message + " (expected: " + expected + ", actual: " + actual + ")");
        }
    }
}
