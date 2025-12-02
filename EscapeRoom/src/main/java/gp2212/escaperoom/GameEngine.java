package gp2212.escaperoom;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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

    // Room 1 â†’ Room 2 code puzzle
    private static final String ROOM1_EXIT_CODE = "3142";
    private static final String ROOM1_ID = "dungeon_cell";
    private static final String ROOM2_ID = "corridor";

    private final JDataLoader dataLoader;

    // Core game state
    private Map<String, Location> locations = new HashMap<>();
    private Map<String, GameObject> objects = new HashMap<>();
    private Map<String, Character> characters = new HashMap<>();
    private Player player;
    private Location currentLocation;

    // Rules
    private List<UseRule> useRules = new ArrayList<>();
    private List<GiveRule> giveRules = new ArrayList<>();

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
    public GameEngine(JDataLoader dataLoader) {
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
            this.useRules = data.getUseRules();
            this.giveRules = data.getGiveRules();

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
            this.useRules = data.getUseRules();
            this.giveRules = data.getGiveRules();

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

    public CommandResult handleCodeEntry(String code) {
        if (currentLocation == null) {
            return CommandResult.ofMessage("You are nowhere. Start a new game first.");
        }

        String trimmed = code.trim();

        // (Optional) Only allow this puzzle in the first room:
        // if (!ROOM1_ID.equals(currentLocation.getId())) {
        //     return CommandResult.ofMessage("There is nothing here that reacts to a code.");
        // }

        if (ROOM1_EXIT_CODE.equals(trimmed)) {
            Location destination = locations.get(ROOM2_ID);
            if (destination == null) {
                return CommandResult.ofMessage("You hear a click, but the door seems broken (scenario misconfigured).");
            }

            this.currentLocation = destination;
            // we can count this as a turn if you want; for now, we don't:
            return CommandResult.ofMessage(
                    "You hear a sharp click. A hidden panel slides open, revealing a passage. " +
                            "You step into the next room."
            );
        } else {
            return CommandResult.ofMessage("Nothing happens. Maybe that's not the right code.");
        }
    }

    /**
     * Convenience method if you later want to parse raw player input here
     * instead of in the UI.
     *
     * For now it's just a stub to show where that logic would live.
     */
    public CommandResult handlePlayerInput(String rawInput) {
        if (rawInput == null) {
            return CommandResult.ofMessage("Enter a command.");
        }

        String trimmed = rawInput.trim();
        if (trimmed.isEmpty()) {
            return CommandResult.ofMessage("Enter a command.");
        }

        String[] parts = trimmed.toLowerCase().split("\\s+");
        String verb = parts[0];

        // PICK UP: "pick up bowl"
        if (parts.length >= 2 && parts[0].equals("pick") && parts[1].equals("up")) {
            if (parts.length >= 3) {
                // join the rest as the object name ("bowl", "red bowl", etc.)
                String objectName = String.join(" ", java.util.Arrays.copyOfRange(parts, 2, parts.length));
                return executeCommand(new PickUpCommand(objectName));
            } else {
                return CommandResult.ofMessage("Pick up what?");
            }
        }

        // TAKE as alias: "take bowl"
        if (verb.equals("take")) {
            if (parts.length >= 2) {
                String objectName = String.join(" ", java.util.Arrays.copyOfRange(parts, 1, parts.length));
                return executeCommand(new PickUpCommand(objectName));
            } else {
                return CommandResult.ofMessage("Take what?");
            }
        }

        // LOOK
        if (verb.equals("look")) {
            Location loc = getCurrentLocation();
            if (loc == null) {
                return CommandResult.ofMessage("There is nothing to see here.");
            }
            return CommandResult.ofMessage(loc.getLongDescription(), false);
        }

        // ENTER CODE: "enter 3142"
        if (verb.equals("enter") && parts.length == 2) {
            return handleCodeEntry(parts[1]);
        }

        // ENTER JUST THE NUMBERS: "3142"
        if (trimmed.matches("\\d{4}")) {
            return handleCodeEntry(trimmed);
        }

        // ------------------------------------------------------------
        // USE
        // supports:
        //   - use bowl
        //   - use bowl spider
        //   - use bowl on spider
        //   - use bowl with spider
        // ------------------------------------------------------------
        if (verb.equals("use")) {
            if (parts.length < 2) {
                return CommandResult.ofMessage("Use what?");
            }

            // Everything after the word "use" from the ORIGINAL input
            String rest = rawInput.substring("use".length()).trim();  // e.g. "bowl spider", "bowl on spider"

            String primary;
            String secondary = null;

            String lowerRest = rest.toLowerCase();

            // Look for " with " or " on " as separators
            int withIdx = lowerRest.indexOf(" with ");
            int onIdx   = lowerRest.indexOf(" on ");

            int sepIdx = -1;
            int sepLen = 0;

            if (withIdx >= 0) {
                sepIdx = withIdx;
                sepLen = " with ".length();
            } else if (onIdx >= 0) {
                sepIdx = onIdx;
                sepLen = " on ".length();
            }

            if (sepIdx >= 0) {
                // Formats like:
                //   "bowl with spider"
                //   "bowl on spider"
                primary   = rest.substring(0, sepIdx).trim();
                secondary = rest.substring(sepIdx + sepLen).trim();
            } else {
                // No "with"/"on"
                // Handle:
                //   "bowl spider"  -> primary="bowl", secondary="spider"
                //   "bowl"         -> primary="bowl", secondary=null
                String[] restParts = rest.split("\\s+", 2);
                primary = restParts[0].trim();
                if (restParts.length == 2) {
                    secondary = restParts[1].trim();
                }
            }

            if (primary.isEmpty()) {
                return CommandResult.ofMessage("Use what?");
            }

            // Decide single vs two-object use
            if (secondary == null || secondary.isEmpty()) {
                // Single-object use, e.g. "use torch"
                return executeCommand(new UseCommand(primary));
            } else {
                // Two-object use, e.g. "use bowl spider" or "use bowl on spider"
                return executeCommand(new UseCommand(primary, secondary));
            }
        }

        return CommandResult.ofMessage("I don't understand that command.");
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
        useRules.clear();
        giveRules.clear();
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

        return CommandResult.ofMessage("You move to " + destination.getName() + ".\n\n" + destination.getCurrentDescription());
    }

    private GameObject resolveObjectByToken(String token) {
        if (token == null || token.isEmpty()) return null;

        String t = token.toLowerCase();

        // 1) look in current location
        if (currentLocation != null) {
            for (GameObject obj : currentLocation.getObjects()) {
                if (matchesToken(obj, t)) {
                    return obj;
                }
            }
        }

        // 2) look in player inventory
        if (player != null) {
            for (GameObject obj : player.getInventory()) {
                if (matchesToken(obj, t)) {
                    return obj;
                }
            }
        }

        return null;
    }

    private boolean matchesToken(GameObject obj, String tokenLower) {
        String idLower = obj.getId().toLowerCase();
        String nameLower = obj.getName().toLowerCase();

        // "spider" matches id="giant_spider" or name="Giant Spider"
        return idLower.contains(tokenLower) || nameLower.contains(tokenLower);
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

    public List<UseRule> getUseRules() {
        return useRules;
    }

    public List<GiveRule> getGiveRules() {
        return giveRules;
    }

    /**
     * Programmatically end the game with a message.
     * Used by GiveCommand when a give action ends the game.
     */
    public void endGame(String message) {
        this.gameOver = true;
        this.endingMessage = message;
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