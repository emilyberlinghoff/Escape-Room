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
 * <p>GameEngine is the central hub of the game, managing all game state and
 * coordinating interactions between components. It provides a clean API for
 * the UI layer while remaining independent of any specific UI implementation.</p>
 * 
 * <h2>Responsibilities:</h2>
 * <ul>
 *   <li>Hold all game state (locations, objects, characters, player)</li>
 *   <li>Delegate loading/saving to {@link DataLoader}</li>
 *   <li>Enforce turn-based progression and win/lose conditions</li>
 *   <li>Parse and execute player commands</li>
 *   <li>Provide a clean API for the GUI layer ({@link GameUi})</li>
 * </ul>
 * 
 * <h2>Design Principles:</h2>
 * <ul>
 *   <li><strong>UI Independence:</strong> GameEngine knows nothing about JavaFX</li>
 *   <li><strong>Command Pattern:</strong> Actions are encapsulated as Command objects</li>
 *   <li><strong>Data-Driven:</strong> Game scenarios loaded from JSON files</li>
 * </ul>
 * 
 * <h2>Game Lifecycle:</h2>
 * <ol>
 *   <li>{@link #startNewGame(Path)} loads a scenario file</li>
 *   <li>Player input is processed via {@link #handlePlayerInput(String)}</li>
 *   <li>Commands are executed via {@link #executeCommand(Command)}</li>
 *   <li>Game state is saved/loaded via {@link #saveGame(Path)}/{@link #loadGame(Path)}</li>
 *   <li>Game ends when {@link #isGameOver()} returns true</li>
 * </ol>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see DataLoader
 * @see Command
 * @see GameUi
 */
public class GameEngine {

    /** Code required to exit Room 1 (legacy feature). */
    private static final String ROOM1_EXIT_CODE = "3142";
    
    /** ID of the first room (legacy feature). */
    private static final String ROOM1_ID = "dungeon_cell";
    
    /** ID of the second room (legacy feature). */
    private static final String ROOM2_ID = "corridor";

    /** Data loader for file operations. */
    private final JDataLoader dataLoader;

    // Core game state
    /** All locations in the current game. */
    private Map<String, Location> locations = new HashMap<>();
    
    /** All objects in the current game. */
    private Map<String, GameObject> objects = new HashMap<>();
    
    /** All characters in the current game. */
    private Map<String, Character> characters = new HashMap<>();
    
    /** The player entity. */
    private Player player;
    
    /** The location where the player currently is. */
    private Location currentLocation;
    
    /** ID of the starting location. */
    private String startingLocationId;

    // Rules
    /** Rules for object use interactions. */
    private List<UseRule> useRules = new ArrayList<>();
    
    /** Rules for giving items to characters. */
    private List<GiveRule> giveRules = new ArrayList<>();

    // Turn and end-game state
    /** Number of turns taken. */
    private int turnCount;
    
    /** Maximum turns before game over (0 = unlimited). */
    private int maxTurns = 100;
    
    /** Whether the game has ended. */
    private boolean gameOver;
    
    /** Message displayed at game end. */
    private String endingMessage;

    /**
     * Creates a new GameEngine with the specified data loader.
     * 
     * @param dataLoader component responsible for loading/saving game data
     * @throws NullPointerException if dataLoader is null
     */
    public GameEngine(JDataLoader dataLoader) {
        this.dataLoader = Objects.requireNonNull(dataLoader, "dataLoader must not be null");
    }

    // -------------------------------------------------------------------------
    // Game Lifecycle Methods
    // -------------------------------------------------------------------------

    /**
     * Starts a brand new game from a scenario file.
     * 
     * <p>Resets all internal state and loads the scenario data. The player
     * will start at the designated starting location with an empty inventory
     * (unless the scenario specifies starting items).</p>
     * 
     * @param scenarioFile path to the scenario file (JSON format)
     * @throws GameException if loading fails
     */
    public void startNewGame(Path scenarioFile) throws GameException {
        clearState();

        try {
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
     * Loads a saved game from a file.
     * 
     * <p>Restores all game state including player position, inventory,
     * turn count, and any modifications made to the game world.</p>
     * 
     * @param saveFile path to the save file
     * @throws GameException if loading fails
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
     * Saves the current game state to a file.
     * 
     * <p>Creates a complete snapshot of the game that can be restored
     * later with {@link #loadGame(Path)}.</p>
     * 
     * @param saveFile path to write the save file
     * @throws GameException if saving fails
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

    // -------------------------------------------------------------------------
    // Command Handling Methods
    // -------------------------------------------------------------------------

    /**
     * Executes a parsed command.
     * 
     * <p>This method:</p>
     * <ol>
     *   <li>Validates the game is not over</li>
     *   <li>Delegates to the command's execute method</li>
     *   <li>Increments turn count for turn-counting commands</li>
     *   <li>Checks global win/lose conditions</li>
     * </ol>
     * 
     * @param command a concrete Command implementation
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
     * Handles a numeric code entry (legacy puzzle mechanism).
     * 
     * @param code the code entered by the player
     * @return result of the code entry attempt
     */
    public CommandResult handleCodeEntry(String code) {
        if (currentLocation == null) {
            return CommandResult.ofMessage("You are nowhere. Start a new game first.");
        }

        String trimmed = code.trim();

        if (ROOM1_EXIT_CODE.equals(trimmed)) {
            Location destination = locations.get(ROOM2_ID);
            if (destination == null) {
                return CommandResult.ofMessage("You hear a click, but the door seems broken (scenario misconfigured).");
            }

            this.currentLocation = destination;
            return CommandResult.ofMessage(
                    "You hear a sharp click. A hidden panel slides open, revealing a passage. " +
                            "You step into the next room."
            );
        } else {
            return CommandResult.ofMessage("Nothing happens. Maybe that's not the right code.");
        }
    }

    /**
     * Parses and handles raw player input.
     * 
     * <p>This method serves as the main entry point for text-based commands.
     * It parses the input string and creates the appropriate Command object.</p>
     * 
     * <h3>Supported Commands:</h3>
     * <ul>
     *   <li>{@code go <direction>} - Move to another location</li>
     *   <li>{@code examine [target]} - Look at something</li>
     *   <li>{@code pick up <item>} / {@code take <item>} - Pick up an object</li>
     *   <li>{@code drop <item>} - Drop an object</li>
     *   <li>{@code use <item> [with <target>]} - Use an object</li>
     *   <li>{@code talk <character>} - Talk to someone</li>
     *   <li>{@code give <item> to <character>} - Give an item</li>
     * </ul>
     * 
     * @param rawInput the player's input string
     * @return result to display to the player
     */
    public CommandResult handlePlayerInput(String rawInput) {
        if (rawInput == null || rawInput.isBlank()) {
            return CommandResult.ofMessage("Enter a command.");
        }

        String input = rawInput.trim().toLowerCase();
        String[] parts = input.split("\\s+");

        // 4-digit code entered directly (e.g., "3142")
        if (input.matches("\\d{4}")) {
            return handleCodeEntry(input);
        }

        // GO / MOVEMENT
        if (parts[0].equals("go") && parts.length >= 2) {
            String direction = String.join(" ", java.util.Arrays.copyOfRange(parts, 1, parts.length));
            return executeCommand(new GoCommand(direction));
        }

        // Allow typing only "north", "south", etc. without "go"
        if (currentLocation.getConnection(parts[0]) != null) {
            return executeCommand(new GoCommand(parts[0]));
        }

        // EXAMINE (replaces look command)
        if (parts[0].equals("examine") || parts[0].equals("look")) {
            if (parts.length == 1) {
                if (currentLocation == null) {
                    return CommandResult.ofMessage("There is nothing to see here.");
                }
                return CommandResult.ofMessage(currentLocation.getCurrentDescription(), false);
            }

            String target = input.substring(parts[0].length()).trim();
            return executeCommand(new ExamineCommand(target));
        }

        // PICK UP - supports: "pick up cup" OR "take cup"
        if ((parts[0].equals("pick") && parts.length >= 2 && parts[1].equals("up"))
                || parts[0].equals("take")) {

            if (parts[0].equals("pick")) {
                if (parts.length < 3)
                    return CommandResult.ofMessage("Pick up what?");
                String item = String.join(" ", java.util.Arrays.copyOfRange(parts, 2, parts.length));
                return executeCommand(new PickUpCommand(item));
            } else {
                if (parts.length < 2)
                    return CommandResult.ofMessage("Take what?");
                String item = String.join(" ", java.util.Arrays.copyOfRange(parts, 1, parts.length));
                return executeCommand(new PickUpCommand(item));
            }
        }

        // DROP
        if (parts[0].equals("drop")) {
            if (parts.length < 2) return CommandResult.ofMessage("Drop what?");
            String item = input.substring("drop".length()).trim();
            return executeCommand(new DropCommand(item));
        }

        // USE
        if (parts[0].equals("use")) {
            if (parts.length < 2) return CommandResult.ofMessage("Use what?");

            String useTarget = rawInput.substring("use".length()).trim();
            if (useTarget.toLowerCase().contains(" with ")) {
                String[] useParts = useTarget.split("(?i) with ");
                if (useParts.length == 2) {
                    return executeCommand(new UseCommand(useParts[0].trim(), useParts[1].trim()));
                }
            }

            return executeCommand(new UseCommand(useTarget));
        }

        // TALK
        if (parts[0].equals("talk")) {
            if (parts.length < 2) return CommandResult.ofMessage("Talk to whom?");
            String who = input.substring("talk".length()).trim();
            return executeCommand(new TalkCommand(who));
        }

        // GIVE - Format: "give apple to bob"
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

        // ENTER CODE command ("enter 3142")
        if (parts[0].equals("enter") && parts.length >= 2) {
            String code = parts[1];
            return handleCodeEntry(code);
        }

        // Unknown command
        return CommandResult.ofMessage("I don't understand that command.");
    }

    /**
     * Checks global end conditions after each turn.
     */
    private void checkGlobalEndConditions() {
        // Turn limit
        if (maxTurns > 0 && turnCount >= maxTurns) {
            gameOver = true;
            endingMessage = "The day of your execution has arrived. Guards storm into the dungeon and drag you away to the gallows. Your escape attempt has failed.";
        }

        // Ending location win condition
        if (currentLocation != null && currentLocation.isEndingLocation()) {
            gameOver = true;
            if (currentLocation.getId().equals("death")) {
                endingMessage = "GAME OVER - You have died!";
            } else {
                endingMessage = "You escaped! Congratulations!";
            }
        }
    }

    /**
     * Triggers player death and ends the game.
     * 
     * @param deathMessage the message to display
     */
    public void triggerDeath(String deathMessage) {
        this.gameOver = true;
        this.endingMessage = deathMessage;

        Location deathLocation = locations.get("death");
        if (deathLocation != null) {
            this.currentLocation = deathLocation;
            if (player != null) {
                player.setCurrentLocation(deathLocation);
            }
        }
    }

    /**
     * Clears all game state for a new game.
     */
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

    // -------------------------------------------------------------------------
    // Movement and State Access Methods
    // -------------------------------------------------------------------------

    /**
     * Moves the player through a connection in the given direction.
     * 
     * @param direction the direction to move (e.g., "north")
     * @return result of the movement attempt
     * @deprecated Use {@link #executeCommand(Command)} with {@link GoCommand} instead
     */
    @Deprecated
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

    /**
     * Returns the player's current location.
     * 
     * @return the current Location
     */
    public Location getCurrentLocation() {
        return currentLocation;
    }

    /**
     * Sets the current location.
     * 
     * <p>Also checks for game ending conditions after the move.</p>
     * 
     * @param location the new location
     */
    public void setCurrentLocation(Location location) {
        this.currentLocation = location;
        if (player != null) {
            player.setCurrentLocation(location);
        }
        checkGlobalEndConditions();
    }

    /**
     * Returns the player entity.
     * 
     * @return the Player
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Returns the current turn count.
     * 
     * @return turns taken
     */
    public int getTurnCount() {
        return turnCount;
    }

    /**
     * Returns the maximum turn limit.
     * 
     * @return max turns (0 = unlimited)
     */
    public int getMaxTurns() {
        return maxTurns;
    }

    /**
     * Checks if the game has ended.
     * 
     * @return true if game is over
     */
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Returns the ending message.
     * 
     * @return ending message, or null if game not over
     */
    public String getEndingMessage() {
        return endingMessage;
    }

    /**
     * Returns all locations.
     * 
     * @return map of location ID to Location
     */
    public Map<String, Location> getLocations() {
        return locations;
    }

    /**
     * Returns all objects.
     * 
     * @return map of object ID to GameObject
     */
    public Map<String, GameObject> getObjects() {
        return objects;
    }

    /**
     * Returns all characters.
     * 
     * @return map of character ID to Character
     */
    public Map<String, Character> getCharacters() {
        return characters;
    }

    /**
     * Returns all UseRules.
     * 
     * @return list of UseRules
     */
    public List<UseRule> getUseRules() {
        return useRules;
    }

    /**
     * Returns all GiveRules.
     * 
     * @return list of GiveRules
     */
    public List<GiveRule> getGiveRules() {
        return giveRules;
    }

    /**
     * Ends the game with a message.
     * 
     * @param message the ending message to display
     */
    public void endGame(String message) {
        this.gameOver = true;
        this.endingMessage = message;
    }
}

/**
 * Exception class for game-level errors.
 * 
 * <p>Used to wrap exceptions that occur during game operations like
 * loading scenarios, saving games, or executing commands.</p>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 */
class GameException extends Exception {
    /**
     * Creates a GameException with a message.
     * 
     * @param message the error message
     */
    public GameException(String message) {
        super(message);
    }

    /**
     * Creates a GameException with a message and cause.
     * 
     * @param message the error message
     * @param cause   the underlying exception
     */
    public GameException(String message, Throwable cause) {
        super(message, cause);
    }
}

/**
 * Result container for command execution.
 * 
 * <p>CommandResult encapsulates the outcome of executing a command,
 * including the message to display and metadata about whether the
 * action counts as a turn.</p>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 */
class CommandResult {

    /** The message to display to the player. */
    private final String message;
    
    /** Whether this action counts as a turn. */
    private final boolean countsAsTurn;

    /**
     * Private constructor.
     * 
     * @param message      the result message
     * @param countsAsTurn whether this counts as a turn
     */
    private CommandResult(String message, boolean countsAsTurn) {
        this.message = message;
        this.countsAsTurn = countsAsTurn;
    }

    /**
     * Creates a CommandResult that counts as a turn.
     * 
     * @param message the result message
     * @return a new CommandResult
     */
    public static CommandResult ofMessage(String message) {
        return new CommandResult(message, true);
    }

    /**
     * Creates a CommandResult with specified turn-counting behavior.
     * 
     * @param message      the result message
     * @param countsAsTurn whether this counts as a turn
     * @return a new CommandResult
     */
    public static CommandResult ofMessage(String message, boolean countsAsTurn) {
        return new CommandResult(message, countsAsTurn);
    }

    /**
     * Returns the result message.
     * 
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns whether this action counts as a turn.
     * 
     * @return true if it counts as a turn
     */
    public boolean countsAsTurn() {
        return countsAsTurn;
    }
}