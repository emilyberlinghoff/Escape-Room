package EscapeRoom.src.main.java.gp2212.escaperoom;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Core game coordinator for the Escape Room engine.
 *
 * Responsibilities:
 *  - Hold all game state (locations, objects, characters, player).
 *  - Delegate loading/saving to DataLoader.
 *  - Enforce turn-based progression and global win/lose conditions.
 *  - Provide a clean API for the GUI layer (GameUI) to call.
 *
 * This class deliberately does NOT know about JavaFX.
 * The UI should talk to GameEngine, not the other way around.
 */
public class GameEngine {

    private final DataLoader dataLoader;

    // Core game state
    private Map<String, Location> locations = new HashMap<>();
    private Map<String, GameObject> objects = new HashMap<>();
    private Map<String, Character> characters = new HashMap<>();
    private Player player;
    private Location currentLocation;

    // Turn + end-game state
    private int turnCount;
    private int maxTurns = 100;   // TODO: make configurable from scenario file
    private boolean gameOver;
    private String endingMessage;

    /**
     * Create a new GameEngine.
     *
     * @param dataLoader component responsible for loading/saving game data
     */
    public GameEngine(DataLoader dataLoader) {
        this.dataLoader = Objects.requireNonNull(dataLoader, "dataLoader must not be null");
    }

    // ---------------------------------------------------------------------
    // Game lifecycle
    // ---------------------------------------------------------------------

    /**
     * Starts a brand new game from a scenario (JSON/XML) file.
     * Resets all internal state.
     *
     * @param scenarioFile path to the scenario file
     * @throws GameException if loading fails
     */
    public void startNewGame(Path scenarioFile) throws GameException {
        clearState();

        try {
            // TODO: define a proper DTO or data structure for what DataLoader returns.
            GameData data = dataLoader.loadScenario(scenarioFile);

            this.locations = data.getLocations();
            this.objects = data.getObjects();
            this.characters = data.getCharacters();
            this.player = data.getPlayer();

            // TODO: Decide how initial location is chosen (e.g., by ID from scenario).
            this.currentLocation = locations.get(data.getStartingLocationId());

            this.turnCount = 0;
            this.gameOver = false;
            this.endingMessage = null;

        } catch (Exception e) {
            throw new GameException("Failed to start new game from " + scenarioFile, e);
        }
    }

    /**
     * Loads a saved game from disk.
     */
    public void loadGame(Path saveFile) throws GameException {
        clearState();

        try {
            GameData data = dataLoader.loadSave(saveFile);

            this.locations = data.getLocations();
            this.objects = data.getObjects();
            this.characters = data.getCharacters();
            this.player = data.getPlayer();
            this.currentLocation = locations.get(data.getCurrentLocationId());

            this.turnCount = data.getTurnCount();
            this.maxTurns = data.getMaxTurns();
            this.gameOver = data.isGameOver();
            this.endingMessage = data.getEndingMessage();

        } catch (Exception e) {
            throw new GameException("Failed to load save file " + saveFile, e);
        }
    }

    /**
     * Saves the current game state to disk.
     */
    public void saveGame(Path saveFile) throws GameException {
        try {
            GameData snapshot = new GameData(
                    locations,
                    objects,
                    characters,
                    player,
                    currentLocation.getId(),
                    turnCount,
                    maxTurns,
                    gameOver,
                    endingMessage
            );

            dataLoader.save(snapshot, saveFile);
        } catch (Exception e) {
            throw new GameException("Failed to save game to " + saveFile, e);
        }
    }

    // ---------------------------------------------------------------------
    // Turn handling and commands
    // ---------------------------------------------------------------------

    /**
     * Execute a fully-parsed command (e.g., "use", "take", "move").
     * This method:
     *  - lets the Command mutate the model (player, objects, locations, etc.)
     *  - increments turn count
     *  - checks global win/lose conditions
     *
     * @param command a concrete Command (UseCommand, LookCommand, MoveCommand, etc.)
     * @return result object to be shown by the UI
     */
    public CommandResult executeCommand(Command command) {
        if (gameOver) {
            return CommandResult.ofMessage("The game is over. Please start a new game or load a save.");
        }

        Objects.requireNonNull(command, "command must not be null");

        CommandResult result = command.execute(this);

        // Only count turns for commands that actually advance the game
        if (result.countsAsTurn()) {
            turnCount++;
            checkGlobalEndConditions();
        }

        return result;
    }

    /**
     * Convenience method if you later want to parse raw player input here
     * instead of in the UI.
     *
     * For now it's just a stub to show where that logic would live.
     */
    public CommandResult handlePlayerInput(String rawInput) {
        // TODO: inject/use a CommandParser here to turn rawInput into a Command
        return CommandResult.ofMessage("Command parsing not implemented yet.");
    }

    private void checkGlobalEndConditions() {
        // 1. Turn limit
        if (maxTurns > 0 && turnCount >= maxTurns) {
            gameOver = true;
            endingMessage = "You ran out of time. The room claims another victim.";
        }

        // 2. Ending location win condition
        if (currentLocation != null && currentLocation.isEndingLocation()) {
            gameOver = true;
            endingMessage = "You escaped! Congratulations!";
        }

        // 3. Other global conditions (e.g., health, failed puzzle) can go here.
        //    These might be signaled by Commands or by rules on the Player.
    }

    private void clearState() {
        locations.clear();
        objects.clear();
        characters.clear();
        player = null;
        currentLocation = null;
        turnCount = 0;
        maxTurns = 100;
        gameOver = false;
        endingMessage = null;
    }

    // ---------------------------------------------------------------------
    // Movement + basic getters for the UI
    // ---------------------------------------------------------------------

    /**
     * Move the player through a Connection in the given direction
     * (e.g., "north", "south", "door", etc.)
     */
    public CommandResult movePlayer(String direction) {
        if (currentLocation == null) {
            return CommandResult.ofMessage("You are nowhere. The world hasn't been initialized correctly.");
        }

        Connection connection = currentLocation.getConnection(direction);
        if (connection == null) {
            return CommandResult.ofMessage("You can't go that way.");
        }

        if (connection.isLocked()) {
            return CommandResult.ofMessage("The path is locked. You must solve a puzzle or use an item.");
        }

        Location destination = locations.get(connection.getTargetLocationId());
        if (destination == null) {
            return CommandResult.ofMessage("That path leads to nowhere. (Broken scenario data)");
        }

        this.currentLocation = destination;
        turnCount++;
        checkGlobalEndConditions();

        return CommandResult.ofMessage("You move to " + destination.getName());
    }

    public Location getCurrentLocation() {
        return currentLocation;
    }

    public Player getPlayer() {
        return player;
    }

    public int getTurnCount() {
        return turnCount;
    }

    public int getMaxTurns() {
        return maxTurns;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public String getEndingMessage() {
        return endingMessage;
    }

    public Map<String, Location> getLocations() {
        return locations;
    }

    public Map<String, GameObject> getObjects() {
        return objects;
    }

    public Map<String, Character> getCharacters() {
        return characters;
    }
}

/**
 * Simple checked exception wrapper for any game-level errors.
 */
class GameException extends Exception {
    public GameException(String message) {
        super(message);
    }

    public GameException(String message, Throwable cause) {
        super(message, cause);
    }
}

/**
 * Minimal placeholder for command results so that GameEngine compiles.
 * You can later expand this with:
 *  - list of messages
 *  - UI hints
 *  - flags (refresh inventory, refresh room view, show cutscene, etc.)
 */
class CommandResult {

    private final String message;
    private final boolean countsAsTurn;

    private CommandResult(String message, boolean countsAsTurn) {
        this.message = message;
        this.countsAsTurn = countsAsTurn;
    }

    public static CommandResult ofMessage(String message) {
        return new CommandResult(message, true);
    }

    public static CommandResult ofMessage(String message, boolean countsAsTurn) {
        return new CommandResult(message, countsAsTurn);
    }

    public String getMessage() {
        return message;
    }

    public boolean countsAsTurn() {
        return countsAsTurn;
    }
}
