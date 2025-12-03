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

    // Room 1 Ã¢â€ â€™ Room 2 code puzzle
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
    private String startingLocationId;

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
            this.useRules = new ArrayList<>(data.getUseRules());
            this.giveRules = new ArrayList<>(data.getGiveRules());

            this.startingLocationId = data.getStartingLocationId();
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
            this.startingLocationId = data.getStartingLocationId();
            this.currentLocation = locations.get(data.getCurrentLocationId());
            this.useRules = new ArrayList<>(data.getUseRules());
            this.giveRules = new ArrayList<>(data.getGiveRules());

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
                    startingLocationId,
                    currentLocation.getId(),
                    turnCount,
                    maxTurns,
                    gameOver,
                    endingMessage,
                    useRules,
                    giveRules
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
        if (rawInput == null || rawInput.isBlank()) {
            return CommandResult.ofMessage("Enter a command.");
        }

        String input = rawInput.trim().toLowerCase();
        String[] parts = input.split("\\s+");

        // ------------------------------------------------------------
        // 4-digit code entered directly (e.g., "3142")
        // ------------------------------------------------------------
        if (input.matches("\\d{4}")) {
            return handleCodeEntry(input);
        }

        // ------------------------------------------------------------
        // GO / MOVEMENT
        // ------------------------------------------------------------
        if (parts[0].equals("go") && parts.length >= 2) {
            String direction = String.join(" ", java.util.Arrays.copyOfRange(parts, 1, parts.length));
            return executeCommand(new GoCommand(direction));
        }

        // Allow typing only "north", "south", etc. without "go"
        if (currentLocation.getConnection(parts[0]) != null) {
            return executeCommand(new GoCommand(parts[0]));
        }

        // ------------------------------------------------------------
        // EXAMINE  (replaces your look command)
        // ------------------------------------------------------------
        if (parts[0].equals("examine") || parts[0].equals("look")) {
            if (parts.length == 1) {
                // examine room
                if (currentLocation == null) {
                    return CommandResult.ofMessage("There is nothing to see here.");
                }
                return CommandResult.ofMessage(currentLocation.getLongDescription(), false);
            }

            String target = input.substring(parts[0].length()).trim();
            return executeCommand(new ExamineCommand(target));
        }

        // ------------------------------------------------------------
        // PICK UP
        // supports: "pick up cup" OR "take cup"
        // ------------------------------------------------------------
        if ((parts[0].equals("pick") && parts.length >= 2 && parts[1].equals("up"))
                || parts[0].equals("take")) {

            if (parts[0].equals("pick")) {
                if (parts.length < 3)
                    return CommandResult.ofMessage("Pick up what?");
                String item = String.join(" ", java.util.Arrays.copyOfRange(parts, 2, parts.length));
                return executeCommand(new PickUpCommand(item));
            } else { // take
                if (parts.length < 2)
                    return CommandResult.ofMessage("Take what?");
                String item = String.join(" ", java.util.Arrays.copyOfRange(parts, 1, parts.length));
                return executeCommand(new PickUpCommand(item));
            }
        }

        // ------------------------------------------------------------
        // DROP
        // ------------------------------------------------------------
        if (parts[0].equals("drop")) {
            if (parts.length < 2) return CommandResult.ofMessage("Drop what?");
            String item = input.substring("drop".length()).trim();
            return executeCommand(new DropCommand(item));
        }

        // ------------------------------------------------------------
        // USE
        // ------------------------------------------------------------
        if (parts[0].equals("use")) {
            if (parts.length < 2) return CommandResult.ofMessage("Use what?");

            // Check if "with" is present for two-object use
            // Use rawInput to preserve case sensitivity for object names
            String useTarget = rawInput.substring("use".length()).trim();
            if (useTarget.toLowerCase().contains(" with ")) {
                String[] useParts = useTarget.split("(?i) with ");
                if (useParts.length == 2) {
                    return executeCommand(new UseCommand(useParts[0].trim(), useParts[1].trim()));
                }
            }

            // Single object use
            return executeCommand(new UseCommand(useTarget));
        }

        // ------------------------------------------------------------
        // TALK
        // ------------------------------------------------------------
        if (parts[0].equals("talk")) {
            if (parts.length < 2) return CommandResult.ofMessage("Talk to whom?");
            String who = input.substring("talk".length()).trim();
            return executeCommand(new TalkCommand(who));
        }

        // ------------------------------------------------------------
        // GIVE
        // Format: "give apple to bob"
        // ------------------------------------------------------------
        if (parts[0].equals("give")) {
            if (!input.contains(" to ")) {
                return CommandResult.ofMessage("Format: give <item> to <character>");
            }
            String[] pieces = input.substring("give".length()).trim().split(" to ");
            if (pieces.length != 2) {
                return CommandResult.ofMessage("Format: give <item> to <character>");
            }
            String item = pieces[0].trim();
            String target = pieces[1].trim();
            return executeCommand(new GiveCommand(item, target));
        }

        // ------------------------------------------------------------
        // ENTER CODE command ("enter 3142")
        // ------------------------------------------------------------
        if (parts[0].equals("enter") && parts.length >= 2) {
            String code = parts[1];
            return handleCodeEntry(code);
        }

        // ------------------------------------------------------------
        // Unknown command
        // ------------------------------------------------------------
        return CommandResult.ofMessage("I don't understand that command.");
    }

    private void checkGlobalEndConditions() {
        // 1. Turn limit
        if (maxTurns > 0 && turnCount >= maxTurns) {
            gameOver = true;
            endingMessage = "The day of your execution has arrived. Guards storm into the dungeon and drag you away to the gallows. Your escape attempt has failed.";
        }

        // 2. Ending location win condition
        if (currentLocation != null && currentLocation.isEndingLocation()) {
            gameOver = true;
            // Check if it's the death location
            if (currentLocation.getId().equals("death")) {
                endingMessage = "GAME OVER - You have died!";
            } else {
                endingMessage = "You escaped! Congratulations!";
            }
        }

        // 3. Other global conditions (e.g., health, failed puzzle) can go here.
        //    These might be signaled by Commands or by rules on the Player.
    }

    /**
     * Trigger player death and end the game.
     * This moves the player to the death location.
     */
    public void triggerDeath(String deathMessage) {
        this.gameOver = true;
        this.endingMessage = deathMessage;

        // Move player to death location if it exists
        Location deathLocation = locations.get("death");
        if (deathLocation != null) {
            this.currentLocation = deathLocation;
            if (player != null) {
                player.setCurrentLocation(deathLocation);
            }
        }
    }

    private void clearState() {
        locations.clear();
        objects.clear();
        characters.clear();
        useRules.clear();
        giveRules.clear();
        player = null;
        currentLocation = null;
        startingLocationId = null;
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

    public Location getCurrentLocation() {
        return currentLocation;
    }

    /**
     * Set the current location (used by GoCommand and other movement commands).
     */
    /**
     * Set the current location (used by GoCommand and other movement commands).
     * This also checks for game ending conditions.
     */
    public void setCurrentLocation(Location location) {
        this.currentLocation = location;
        if (player != null) {
            player.setCurrentLocation(location);
        }
        // Check if this location triggers game over
        checkGlobalEndConditions();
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
