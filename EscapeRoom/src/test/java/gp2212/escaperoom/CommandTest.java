package gp2212.escaperoom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

/**
 * JUnit tests for Command subclasses
 */
class CommandTest {

    private GameEngine engine;
    private Location startRoom;
    private Location northRoom;
    private Player player;
    private GameObject key;
    private GameObject door;
    private Character guard;

    @BeforeEach
    void setUp() {
        // Create locations
        Map<String, Connection> startConnections = new HashMap<>();
        startConnections.put("north", new Connection("north", "north_room", false));
        
        List<GameObject> startObjects = new ArrayList<>();
        key = new TestGameObject("key", "Golden Key", "A shiny key", true);
        startObjects.add(key);
        
        List<Character> startCharacters = new ArrayList<>();
        guard = new Character("guard", "Guard", "A stern guard");
        guard.addDialogueLine("Hello!");
        guard.addDialogueLine("How can I help?");
        startCharacters.add(guard);
        
        startRoom = new Location("start", "Start Room", "The starting room", false, 
                                startCharacters, startObjects, startConnections);
        
        northRoom = new Location("north_room", "North Room", "A room to the north", false,
                               null, null, new HashMap<>());
        
        // Setup game engine
        engine = createMockEngine(startRoom, northRoom);
    }

    // ========== ExamineCommand Tests ==========
    
    @Test
    @DisplayName("Test ExamineCommand on object in location")
    void testExamineObjectInLocation() {
        ExamineCommand cmd = new ExamineCommand("Golden Key");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("A shiny key"));
    }

    @Test
    @DisplayName("Test ExamineCommand on object in inventory")
    void testExamineObjectInInventory() {
        engine.getPlayer().addToInventory(key);
        engine.getCurrentLocation().removeObject(key);
        
        ExamineCommand cmd = new ExamineCommand("Golden Key");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("A shiny key"));
    }

    @Test
    @DisplayName("Test ExamineCommand on character")
    void testExamineCharacter() {
        ExamineCommand cmd = new ExamineCommand("Guard");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("A stern guard"));
    }

    @Test
    @DisplayName("Test ExamineCommand on non-existent object")
    void testExamineNonExistent() {
        ExamineCommand cmd = new ExamineCommand("Nonexistent");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("don't see that"));
    }

    @Test
    @DisplayName("Test ExamineCommand with no target examines room")
    void testExamineNoTarget() {
        ExamineCommand cmd = new ExamineCommand("");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("Start Room") || 
                  result.getMessage().contains("starting room"));
    }

    @Test
    @DisplayName("Test ExamineCommand reveals contained objects")
    void testExamineRevealsContainedObjects() {
        GameObject hiddenItem = new TestGameObject("hidden", "Hidden Item", "A hidden item", true);
        GameObject container = new TestGameObject("box", "Box", "A mysterious box", false);
        container.addContainedObject(hiddenItem);
        
        engine.getCurrentLocation().addObject(container);
        
        ExamineCommand cmd = new ExamineCommand("Box");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("discover"));
        assertNotNull(engine.getCurrentLocation().getObjectByName("Hidden Item"));
    }

    // ========== PickUpCommand Tests ==========
    
    @Test
    @DisplayName("Test PickUpCommand successful pickup")
    void testPickUpSuccess() {
        PickUpCommand cmd = new PickUpCommand("Golden Key");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("pick up"));
        assertTrue(engine.getPlayer().hasInInventory("Golden Key"));
        assertNull(engine.getCurrentLocation().getObjectByName("Golden Key"));
    }

    @Test
    @DisplayName("Test PickUpCommand on non-pickable object")
    void testPickUpNonPickable() {
        GameObject wall = new TestGameObject("wall", "Stone Wall", "A solid wall", false);
        engine.getCurrentLocation().addObject(wall);
        
        PickUpCommand cmd = new PickUpCommand("Stone Wall");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("cannot pick up"));
    }

    @Test
    @DisplayName("Test PickUpCommand on non-existent object")
    void testPickUpNonExistent() {
        PickUpCommand cmd = new PickUpCommand("Nonexistent");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("no") || result.getMessage().contains("not"));
    }

    @Test
    @DisplayName("Test PickUpCommand with empty name")
    void testPickUpEmpty() {
        PickUpCommand cmd = new PickUpCommand("");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("Pick up what"));
    }

    // ========== DropCommand Tests ==========
    
    @Test
    @DisplayName("Test DropCommand successful drop")
    void testDropSuccess() {
        engine.getPlayer().addToInventory(key);
        
        DropCommand cmd = new DropCommand("Golden Key");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("drop"));
        assertFalse(engine.getPlayer().hasInInventory("Golden Key"));
        assertNotNull(engine.getCurrentLocation().getObjectByName("Golden Key"));
    }

    @Test
    @DisplayName("Test DropCommand on object not in inventory")
    void testDropNotInInventory() {
        DropCommand cmd = new DropCommand("Golden Key");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("not carrying"));
    }

    @Test
    @DisplayName("Test DropCommand with empty name")
    void testDropEmpty() {
        DropCommand cmd = new DropCommand("");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("Drop what"));
    }

    // ========== GoCommand Tests ==========
    
    @Test
    @DisplayName("Test GoCommand successful movement")
    void testGoSuccess() {
        GoCommand cmd = new GoCommand("north");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("North Room") || 
                  result.getMessage().contains("move"));
        assertEquals("north_room", engine.getCurrentLocation().getId());
    }

    @Test
    @DisplayName("Test GoCommand on invalid direction")
    void testGoInvalidDirection() {
        GoCommand cmd = new GoCommand("east");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("can't go that way"));
    }

    @Test
    @DisplayName("Test GoCommand on locked connection")
    void testGoLockedConnection() {
        engine.getCurrentLocation().getConnection("north").lock();
        
        GoCommand cmd = new GoCommand("north");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("locked"));
    }

    @Test
    @DisplayName("Test GoCommand with empty direction")
    void testGoEmpty() {
        GoCommand cmd = new GoCommand("");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("Go where"));
    }

    // ========== TalkCommand Tests ==========
    
    @Test
    @DisplayName("Test TalkCommand with character")
    void testTalkWithCharacter() {
        TalkCommand cmd = new TalkCommand("Guard");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("Hello!"));
    }

    @Test
    @DisplayName("Test TalkCommand progresses dialogue")
    void testTalkProgressesDialogue() {
        TalkCommand cmd1 = new TalkCommand("Guard");
        CommandResult result1 = cmd1.execute(engine);
        assertTrue(result1.getMessage().contains("Hello!"));
        
        TalkCommand cmd2 = new TalkCommand("Guard");
        CommandResult result2 = cmd2.execute(engine);
        assertTrue(result2.getMessage().contains("How can I help"));
    }

    @Test
    @DisplayName("Test TalkCommand when dialogue exhausted")
    void testTalkDialogueExhausted() {
        new TalkCommand("Guard").execute(engine);
        new TalkCommand("Guard").execute(engine);
        
        TalkCommand cmd = new TalkCommand("Guard");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("nothing more to say"));
    }

    @Test
    @DisplayName("Test TalkCommand with non-existent character")
    void testTalkNonExistent() {
        TalkCommand cmd = new TalkCommand("Wizard");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("don't see anyone"));
    }

    @Test
    @DisplayName("Test TalkCommand with empty name")
    void testTalkEmpty() {
        TalkCommand cmd = new TalkCommand("");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("Talk to whom"));
    }

    // ========== UseCommand Tests ==========
    
    @Test
    @DisplayName("Test UseCommand single object")
    void testUseSingleObject() {
        GameObject item = new TestGameObject("special", "Special Item", "A special item", true);
        engine.getPlayer().addToInventory(item);
        
        UseRule rule = new UseRule("special", "You use the item successfully", Arrays.asList());
        engine.getUseRules().add(rule);
        
        UseCommand cmd = new UseCommand("Special Item");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("successfully"));
    }

    @Test
    @DisplayName("Test UseCommand two objects")
    void testUseTwoObjects() {
        GameObject key = new TestGameObject("key", "Key", "A key", true);
        GameObject door = new TestGameObject("door", "Door", "A door", false);
        
        engine.getPlayer().addToInventory(key);
        engine.getCurrentLocation().addObject(door);
        
        UseRule rule = new UseRule("key", "door", "The door opens!", Arrays.asList());
        engine.getUseRules().add(rule);
        
        UseCommand cmd = new UseCommand("Key", "Door");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("opens"));
    }

    @Test
    @DisplayName("Test UseCommand with empty name")
    void testUseEmpty() {
        UseCommand cmd = new UseCommand("");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("Use what"));
    }

    // ========== GiveCommand Tests ==========
    
    @Test
    @DisplayName("Test GiveCommand successful give")
    void testGiveSuccess() {
        GameObject coin = new TestGameObject("coin", "Gold Coin", "A gold coin", true);
        engine.getPlayer().addToInventory(coin);
        
        GiveRule rule = new GiveRule("Guard", "coin", "Thank you!", Arrays.asList(), false);
        engine.getGiveRules().add(rule);
        
        GiveCommand cmd = new GiveCommand("Gold Coin", "Guard");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("Thank you"));
        assertFalse(engine.getPlayer().hasInInventory("Gold Coin"));
    }

    @Test
    @DisplayName("Test GiveCommand with item not in inventory")
    void testGiveNotInInventory() {
        GiveCommand cmd = new GiveCommand("Gold Coin", "Guard");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("don't have"));
    }

    @Test
    @DisplayName("Test GiveCommand with non-existent character")
    void testGiveNonExistentCharacter() {
        GameObject coin = new TestGameObject("coin", "Gold Coin", "A coin", true);
        engine.getPlayer().addToInventory(coin);
        
        GiveCommand cmd = new GiveCommand("Gold Coin", "Wizard");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("no one") || result.getMessage().contains("not here"));
    }

    @Test
    @DisplayName("Test GiveCommand with empty object name")
    void testGiveEmptyObject() {
        GiveCommand cmd = new GiveCommand("", "Guard");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("Give what"));
    }

    @Test
    @DisplayName("Test GiveCommand with empty character name")
    void testGiveEmptyCharacter() {
        GiveCommand cmd = new GiveCommand("Gold Coin", "");
        CommandResult result = cmd.execute(engine);
        
        assertTrue(result.getMessage().contains("Give to whom"));
    }

    // Helper methods
    
    private GameEngine createMockEngine(Location start, Location north) {
        Map<String, Location> locations = new HashMap<>();
        locations.put(start.getId(), start);
        locations.put(north.getId(), north);
        
        Map<String, GameObject> objects = new HashMap<>();
        objects.put(key.getId(), key);
        
        Map<String, Character> characters = new HashMap<>();
        characters.put(guard.getId(), guard);
        
        player = new Player(start);
        
        GameData data = new GameData(
            locations, objects, characters, player,
            start.getId(), start.getId(),
            0, 100, false, null,
            new ArrayList<>(), new ArrayList<>()
        );
        
        GameEngine mockEngine = new GameEngine(new JDataLoader());
        
        // Use reflection or create a test-friendly GameEngine
        // For now, we'll return a basic setup
        try {
            var locationsField = GameEngine.class.getDeclaredField("locations");
            locationsField.setAccessible(true);
            locationsField.set(mockEngine, locations);
            
            var objectsField = GameEngine.class.getDeclaredField("objects");
            objectsField.setAccessible(true);
            objectsField.set(mockEngine, objects);
            
            var charactersField = GameEngine.class.getDeclaredField("characters");
            charactersField.setAccessible(true);
            charactersField.set(mockEngine, characters);
            
            var playerField = GameEngine.class.getDeclaredField("player");
            playerField.setAccessible(true);
            playerField.set(mockEngine, player);
            
            var currentLocationField = GameEngine.class.getDeclaredField("currentLocation");
            currentLocationField.setAccessible(true);
            currentLocationField.set(mockEngine, start);
            
            var useRulesField = GameEngine.class.getDeclaredField("useRules");
            useRulesField.setAccessible(true);
            useRulesField.set(mockEngine, new ArrayList<UseRule>());
            
            var giveRulesField = GameEngine.class.getDeclaredField("giveRules");
            giveRulesField.setAccessible(true);
            giveRulesField.set(mockEngine, new ArrayList<GiveRule>());
        } catch (Exception e) {
            fail("Failed to setup mock engine: " + e.getMessage());
        }
        
        return mockEngine;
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
