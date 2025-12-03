package gp2212.escaperoom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * JUnit tests for GameData and JDataLoader classes
 */
class GameDataAndLoaderTest {

    private JDataLoader loader;
    private Path testScenarioPath;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        loader = new JDataLoader();
        testScenarioPath = Paths.get("src/main/resources/gp2212/escaperoom/test_scenario.json");
    }

    // ========== GameData Tests ==========
    
    @Test
    @DisplayName("Test GameData constructor")
    void testGameDataConstructor() {
        Map<String, Location> locations = new HashMap<>();
        Map<String, GameObject> objects = new HashMap<>();
        Map<String, Character> characters = new HashMap<>();
        
        Location startLoc = createTestLocation("start", "Start", "Start room");
        locations.put("start", startLoc);
        
        Player player = new Player(startLoc);
        List<UseRule> useRules = new ArrayList<>();
        List<GiveRule> giveRules = new ArrayList<>();
        
        GameData data = new GameData(
            locations, objects, characters, player,
            "start", "start",
            0, 100, false, null,
            useRules, giveRules
        );
        
        assertNotNull(data);
        assertEquals(locations, data.getLocations());
        assertEquals(objects, data.getObjects());
        assertEquals(characters, data.getCharacters());
        assertEquals(player, data.getPlayer());
        assertEquals("start", data.getStartingLocationId());
        assertEquals("start", data.getCurrentLocationId());
        assertEquals(0, data.getTurnCount());
        assertEquals(100, data.getMaxTurns());
        assertFalse(data.isGameOver());
        assertNull(data.getEndingMessage());
    }

    @Test
    @DisplayName("Test GameData constructor with null locations throws exception")
    void testGameDataConstructorNullLocations() {
        assertThrows(NullPointerException.class, () -> {
            new GameData(null, new HashMap<>(), new HashMap<>(), 
                        new Player(createTestLocation("s", "S", "S")),
                        "s", "s", 0, 100, false, null, 
                        new ArrayList<>(), new ArrayList<>());
        });
    }

    @Test
    @DisplayName("Test GameData getters return correct values")
    void testGameDataGetters() {
        Map<String, Location> locations = new HashMap<>();
        Map<String, GameObject> objects = new HashMap<>();
        Map<String, Character> characters = new HashMap<>();
        
        Location loc = createTestLocation("test", "Test", "Test location");
        locations.put("test", loc);
        
        GameObject obj = new TestGameObject("obj1", "Object 1", "An object", true);
        objects.put("obj1", obj);
        
        Character character = new Character("char1", "Character 1", "A character");
        characters.put("char1", character);
        
        Player player = new Player(loc);
        
        UseRule useRule = new UseRule("obj1", "Used it", Arrays.asList());
        List<UseRule> useRules = Arrays.asList(useRule);
        
        GiveRule giveRule = new GiveRule("char1", "obj1", "Thanks!", Arrays.asList(), false);
        List<GiveRule> giveRules = Arrays.asList(giveRule);
        
        GameData data = new GameData(
            locations, objects, characters, player,
            "test", "test", 5, 50, true, "Game Over!",
            useRules, giveRules
        );
        
        assertEquals(1, data.getLocations().size());
        assertEquals(1, data.getObjects().size());
        assertEquals(1, data.getCharacters().size());
        assertEquals(5, data.getTurnCount());
        assertEquals(50, data.getMaxTurns());
        assertTrue(data.isGameOver());
        assertEquals("Game Over!", data.getEndingMessage());
        assertEquals(1, data.getUseRules().size());
        assertEquals(1, data.getGiveRules().size());
    }

    // ========== JDataLoader Tests ==========
    
    @Test
    @DisplayName("Test JDataLoader constructor")
    void testJDataLoaderConstructor() {
        assertNotNull(loader);
    }

    @Test
    @DisplayName("Test loadScenario loads test scenario successfully")
    void testLoadScenario() throws Exception {
        if (!Files.exists(testScenarioPath)) {
            // Skip test if scenario file doesn't exist
            return;
        }
        
        GameData data = loader.loadScenario(testScenarioPath);
        
        assertNotNull(data);
        assertNotNull(data.getLocations());
        assertNotNull(data.getObjects());
        assertNotNull(data.getCharacters());
        assertNotNull(data.getPlayer());
        assertNotNull(data.getStartingLocationId());
        assertFalse(data.isGameOver());
        assertEquals(0, data.getTurnCount());
    }

    @Test
    @DisplayName("Test loadScenario with non-existent file throws exception")
    void testLoadScenarioNonExistentFile() {
        Path nonExistent = Paths.get("nonexistent.json");
        assertThrows(Exception.class, () -> {
            loader.loadScenario(nonExistent);
        });
    }

    @Test
    @DisplayName("Test loadScenario loads correct number of elements")
    void testLoadScenarioCorrectCounts() throws Exception {
        if (!Files.exists(testScenarioPath)) {
            return;
        }
        
        GameData data = loader.loadScenario(testScenarioPath);
        
        assertTrue(data.getLocations().size() > 0);
        assertTrue(data.getObjects().size() > 0);
        assertTrue(data.getCharacters().size() > 0);
    }

    @Test
    @DisplayName("Test save and load cycle preserves data")
    void testSaveAndLoadCycle() throws Exception {
        if (!Files.exists(testScenarioPath)) {
            return;
        }
        
        // Load original data
        GameData originalData = loader.loadScenario(testScenarioPath);
        
        // Save to temp file
        Path saveFile = tempDir.resolve("test_save.json");
        loader.save(originalData, saveFile);
        
        // Verify save file was created
        assertTrue(Files.exists(saveFile));
        
        // Load the saved data
        GameData loadedData = loader.loadSave(saveFile);
        
        // Verify data integrity
        assertEquals(originalData.getLocations().size(), loadedData.getLocations().size());
        assertEquals(originalData.getObjects().size(), loadedData.getObjects().size());
        assertEquals(originalData.getCharacters().size(), loadedData.getCharacters().size());
        assertEquals(originalData.getStartingLocationId(), loadedData.getStartingLocationId());
        assertEquals(originalData.getCurrentLocationId(), loadedData.getCurrentLocationId());
        assertEquals(originalData.getTurnCount(), loadedData.getTurnCount());
        assertEquals(originalData.getMaxTurns(), loadedData.getMaxTurns());
        assertEquals(originalData.isGameOver(), loadedData.isGameOver());
    }

    @Test
    @DisplayName("Test save creates valid JSON file")
    void testSaveCreatesValidFile() throws Exception {
        // Create minimal game data
        Map<String, Location> locations = new HashMap<>();
        Location loc = createTestLocation("test", "Test", "Test room");
        locations.put("test", loc);
        
        Player player = new Player(loc);
        
        GameData data = new GameData(
            locations, new HashMap<>(), new HashMap<>(), player,
            "test", "test", 0, 100, false, null,
            new ArrayList<>(), new ArrayList<>()
        );
        
        // Save to temp file
        Path saveFile = tempDir.resolve("minimal_save.json");
        loader.save(data, saveFile);
        
        // Verify file exists and is not empty
        assertTrue(Files.exists(saveFile));
        assertTrue(Files.size(saveFile) > 0);
        
        // Verify it's valid JSON by loading it back
        GameData loaded = loader.loadSave(saveFile);
        assertNotNull(loaded);
    }

    @Test
    @DisplayName("Test loadScenario correctly parses objects")
    void testLoadScenarioObjects() throws Exception {
        if (!Files.exists(testScenarioPath)) {
            return;
        }
        
        GameData data = loader.loadScenario(testScenarioPath);
        
        // Verify objects have correct properties
        assertFalse(data.getObjects().isEmpty());
        
        for (GameObject obj : data.getObjects().values()) {
            assertNotNull(obj.getId());
            assertNotNull(obj.getName());
            assertNotNull(obj.getDescription());
            assertNotNull(obj.getAttributes());
        }
    }

    @Test
    @DisplayName("Test loadScenario correctly parses characters")
    void testLoadScenarioCharacters() throws Exception {
        if (!Files.exists(testScenarioPath)) {
            return;
        }
        
        GameData data = loader.loadScenario(testScenarioPath);
        
        assertFalse(data.getCharacters().isEmpty());
        
        for (Character character : data.getCharacters().values()) {
            assertNotNull(character.getId());
            assertNotNull(character.getName());
            assertNotNull(character.getDescription());
        }
    }

    @Test
    @DisplayName("Test loadScenario correctly parses locations")
    void testLoadScenarioLocations() throws Exception {
        if (!Files.exists(testScenarioPath)) {
            return;
        }
        
        GameData data = loader.loadScenario(testScenarioPath);
        
        assertFalse(data.getLocations().isEmpty());
        
        for (Location location : data.getLocations().values()) {
            assertNotNull(location.getId());
            assertNotNull(location.getName());
            assertNotNull(location.getLongDescription());
            assertNotNull(location.getObjects());
            assertNotNull(location.getCharacters());
            assertNotNull(location.getConnections());
        }
    }

    @Test
    @DisplayName("Test loadScenario correctly parses UseRules")
    void testLoadScenarioUseRules() throws Exception {
        if (!Files.exists(testScenarioPath)) {
            return;
        }
        
        GameData data = loader.loadScenario(testScenarioPath);
        
        assertFalse(data.getUseRules().isEmpty());
        
        for (UseRule rule : data.getUseRules()) {
            assertNotNull(rule.getResultText());
            assertNotNull(rule.getResultingObjects());
        }
    }

    @Test
    @DisplayName("Test loadScenario correctly parses GiveRules")
    void testLoadScenarioGiveRules() throws Exception {
        if (!Files.exists(testScenarioPath)) {
            return;
        }
        
        GameData data = loader.loadScenario(testScenarioPath);
        
        assertFalse(data.getGiveRules().isEmpty());
        
        for (GiveRule rule : data.getGiveRules()) {
            assertNotNull(rule.getCharacterName());
            assertNotNull(rule.getResponseText());
            assertNotNull(rule.getRewardObjects());
        }
    }

    @Test
    @DisplayName("Test save preserves player inventory")
    void testSavePreservesInventory() throws Exception {
        if (!Files.exists(testScenarioPath)) {
            return;
        }
        
        // Load data and add items to inventory
        GameData data = loader.loadScenario(testScenarioPath);
        
        // Add an object to player inventory
        if (!data.getObjects().isEmpty()) {
            GameObject firstObj = data.getObjects().values().iterator().next();
            if (firstObj.canBePickedUp()) {
                data.getPlayer().addToInventory(firstObj);
            }
        }
        
        // Save and reload
        Path saveFile = tempDir.resolve("inventory_test.json");
        loader.save(data, saveFile);
        GameData loaded = loader.loadSave(saveFile);
        
        // Inventory should be preserved
        assertEquals(data.getPlayer().getInventory().size(), 
                    loaded.getPlayer().getInventory().size());
    }

    @Test
    @DisplayName("Test loadSave with non-existent file throws exception")
    void testLoadSaveNonExistentFile() {
        Path nonExistent = tempDir.resolve("nonexistent.json");
        assertThrows(Exception.class, () -> {
            loader.loadSave(nonExistent);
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
