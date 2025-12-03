package gp2212.escaperoom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * JUnit tests for GameEngine class
 */
class GameEngineTest {

    private GameEngine engine;
    private JDataLoader dataLoader;
    private Path testScenarioPath;

    @BeforeEach
    void setUp() {
        dataLoader = new JDataLoader();
        engine = new GameEngine(dataLoader);
        
        // Adjust this path to match your test scenario location
        testScenarioPath = Paths.get("src/main/resources/gp2212/escaperoom/test_scenario.json");
    }

    @Test
    @DisplayName("Test GameEngine constructor")
    void testConstructor() {
        assertNotNull(engine);
    }

    @Test
    @DisplayName("Test GameEngine constructor with null DataLoader throws exception")
    void testConstructorNullDataLoader() {
        assertThrows(NullPointerException.class, () -> {
            new GameEngine(null);
        });
    }

    @Test
    @DisplayName("Test startNewGame loads scenario successfully")
    void testStartNewGame() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        assertNotNull(engine.getCurrentLocation());
        assertNotNull(engine.getPlayer());
        assertFalse(engine.isGameOver());
        assertEquals(0, engine.getTurnCount());
    }

    @Test
    @DisplayName("Test startNewGame with non-existent file throws exception")
    void testStartNewGameInvalidFile() {
        Path invalidPath = Paths.get("nonexistent.json");
        assertThrows(GameException.class, () -> {
            engine.startNewGame(invalidPath);
        });
    }

    @Test
    @DisplayName("Test getCurrentLocation returns correct location")
    void testGetCurrentLocation() throws Exception {
        engine.startNewGame(testScenarioPath);
        Location current = engine.getCurrentLocation();
        
        assertNotNull(current);
        assertEquals("cell", current.getId());
    }

    @Test
    @DisplayName("Test getPlayer returns player object")
    void testGetPlayer() throws Exception {
        engine.startNewGame(testScenarioPath);
        Player player = engine.getPlayer();
        
        assertNotNull(player);
        assertEquals(engine.getCurrentLocation(), player.getCurrentLocation());
    }

    @Test
    @DisplayName("Test isGameOver initially false")
    void testIsGameOverInitially() throws Exception {
        engine.startNewGame(testScenarioPath);
        assertFalse(engine.isGameOver());
    }

    @Test
    @DisplayName("Test getTurnCount initially zero")
    void testGetTurnCountInitially() throws Exception {
        engine.startNewGame(testScenarioPath);
        assertEquals(0, engine.getTurnCount());
    }

    @Test
    @DisplayName("Test executeCommand increments turn count")
    void testExecuteCommandIncrementsTurnCount() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        Command cmd = new ExamineCommand("table");
        engine.executeCommand(cmd);
        
        assertEquals(1, engine.getTurnCount());
    }

    @Test
    @DisplayName("Test executeCommand when game is over")
    void testExecuteCommandWhenGameOver() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        // Manually set game over
        java.lang.reflect.Field gameOverField = GameEngine.class.getDeclaredField("gameOver");
        gameOverField.setAccessible(true);
        gameOverField.set(engine, true);
        
        Command cmd = new ExamineCommand("table");
        CommandResult result = engine.executeCommand(cmd);
        
        assertTrue(result.getMessage().contains("game is over"));
    }

    @Test
    @DisplayName("Test movePlayer to valid location")
    void testMovePlayerValid() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        // First unlock and move through the door
        GameObject key = engine.getCurrentLocation().getObjectByName("Brass Key");
        if (key != null) {
            // Pick up key, use it on door, then try to move
            engine.getPlayer().addToInventory(key);
            engine.getCurrentLocation().removeObject(key);
            
            // Unlock the connection
            Connection northConn = engine.getCurrentLocation().getConnection("north");
            if (northConn != null) {
                northConn.unlock();
                
                CommandResult result = engine.movePlayer("north");
                assertEquals("corridor", engine.getCurrentLocation().getId());
            }
        }
    }

    @Test
    @DisplayName("Test movePlayer to invalid direction")
    void testMovePlayerInvalid() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        CommandResult result = engine.movePlayer("invalid");
        assertTrue(result.getMessage().contains("can't go that way"));
    }

    @Test
    @DisplayName("Test movePlayer to locked connection")
    void testMovePlayerLocked() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        CommandResult result = engine.movePlayer("north");
        assertTrue(result.getMessage().contains("locked"));
    }

    @Test
    @DisplayName("Test triggerDeath ends game")
    void testTriggerDeath() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        engine.triggerDeath("You have died!");
        
        assertTrue(engine.isGameOver());
        assertEquals("You have died!", engine.getEndingMessage());
    }

    @Test
    @DisplayName("Test endGame sets game over")
    void testEndGame() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        engine.endGame("Victory!");
        
        assertTrue(engine.isGameOver());
        assertEquals("Victory!", engine.getEndingMessage());
    }

    @Test
    @DisplayName("Test handleCodeEntry with correct code")
    void testHandleCodeEntryCorrect() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        // The test scenario uses code "3142" for Room 1
        CommandResult result = engine.handleCodeEntry("3142");
        
        // Should move to next room or unlock something
        assertNotNull(result);
        assertNotNull(result.getMessage());
    }

    @Test
    @DisplayName("Test handleCodeEntry with incorrect code")
    void testHandleCodeEntryIncorrect() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        CommandResult result = engine.handleCodeEntry("0000");
        
        assertTrue(result.getMessage().contains("Nothing happens") || 
                  result.getMessage().contains("not the right"));
    }

    @Test
    @DisplayName("Test handlePlayerInput with examine command")
    void testHandlePlayerInputExamine() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        CommandResult result = engine.handlePlayerInput("examine table");
        
        assertNotNull(result);
        assertNotNull(result.getMessage());
    }

    @Test
    @DisplayName("Test handlePlayerInput with go command")
    void testHandlePlayerInputGo() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        CommandResult result = engine.handlePlayerInput("go north");
        
        assertNotNull(result);
        assertTrue(result.getMessage().contains("locked") || 
                  result.getMessage().contains("move"));
    }

    @Test
    @DisplayName("Test handlePlayerInput with pick up command")
    void testHandlePlayerInputPickUp() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        CommandResult result = engine.handlePlayerInput("pick up table");
        
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test handlePlayerInput with use command")
    void testHandlePlayerInputUse() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        CommandResult result = engine.handlePlayerInput("use key");
        
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test handlePlayerInput with talk command")
    void testHandlePlayerInputTalk() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        CommandResult result = engine.handlePlayerInput("talk old prisoner");
        
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test handlePlayerInput with give command")
    void testHandlePlayerInputGive() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        CommandResult result = engine.handlePlayerInput("give coin to guard");
        
        assertNotNull(result);
    }

    @Test
    @DisplayName("Test handlePlayerInput with invalid command")
    void testHandlePlayerInputInvalid() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        CommandResult result = engine.handlePlayerInput("jump");
        
        assertTrue(result.getMessage().contains("don't understand"));
    }

    @Test
    @DisplayName("Test handlePlayerInput with empty input")
    void testHandlePlayerInputEmpty() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        CommandResult result = engine.handlePlayerInput("");
        
        assertTrue(result.getMessage().contains("Enter a command"));
    }

    @Test
    @DisplayName("Test getLocations returns map")
    void testGetLocations() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        Map<String, Location> locations = engine.getLocations();
        assertNotNull(locations);
        assertFalse(locations.isEmpty());
    }

    @Test
    @DisplayName("Test getObjects returns map")
    void testGetObjects() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        Map<String, GameObject> objects = engine.getObjects();
        assertNotNull(objects);
        assertFalse(objects.isEmpty());
    }

    @Test
    @DisplayName("Test getCharacters returns map")
    void testGetCharacters() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        Map<String, Character> characters = engine.getCharacters();
        assertNotNull(characters);
        assertFalse(characters.isEmpty());
    }

    @Test
    @DisplayName("Test getUseRules returns list")
    void testGetUseRules() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        List<UseRule> useRules = engine.getUseRules();
        assertNotNull(useRules);
        assertFalse(useRules.isEmpty());
    }

    @Test
    @DisplayName("Test getGiveRules returns list")
    void testGetGiveRules() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        List<GiveRule> giveRules = engine.getGiveRules();
        assertNotNull(giveRules);
        assertFalse(giveRules.isEmpty());
    }

    @Test
    @DisplayName("Test setCurrentLocation updates location")
    void testSetCurrentLocation() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        Location newLocation = engine.getLocations().get("corridor");
        if (newLocation != null) {
            engine.setCurrentLocation(newLocation);
            assertEquals(newLocation, engine.getCurrentLocation());
            assertEquals(newLocation, engine.getPlayer().getCurrentLocation());
        }
    }

    @Test
    @DisplayName("Test game over when reaching ending location")
    void testGameOverAtEndingLocation() throws Exception {
        engine.startNewGame(testScenarioPath);
        
        // Get an ending location
        Location endingLoc = null;
        for (Location loc : engine.getLocations().values()) {
            if (loc.isEndingLocation()) {
                endingLoc = loc;
                break;
            }
        }
        
        if (endingLoc != null) {
            engine.setCurrentLocation(endingLoc);
            
            // Execute a command to trigger end game check
            Command cmd = new ExamineCommand("");
            engine.executeCommand(cmd);
            
            assertTrue(engine.isGameOver());
        }
    }
}
