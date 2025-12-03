package gp2212.escaperoom;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Data transfer object (DTO) for game state.
 * 
 * <p>GameData is an immutable container that holds all information needed
 * to represent a complete game state. It is used for:</p>
 * <ul>
 *   <li>Transferring data between {@link DataLoader} and {@link GameEngine}</li>
 *   <li>Creating snapshots for save/load operations</li>
 *   <li>Initializing new games from scenario files</li>
 * </ul>
 * 
 * <h2>Data Components:</h2>
 * <ul>
 *   <li><strong>Locations:</strong> All rooms in the game world</li>
 *   <li><strong>Objects:</strong> All interactive objects</li>
 *   <li><strong>Characters:</strong> All NPCs</li>
 *   <li><strong>Player:</strong> The player entity with inventory</li>
 *   <li><strong>Rules:</strong> UseRules and GiveRules for puzzles</li>
 *   <li><strong>State:</strong> Turn count, game over status, etc.</li>
 * </ul>
 * 
 * <h2>Immutability:</h2>
 * <p>GameData itself is immutable after construction. However, the contained
 * maps and objects may be mutable. This class is designed for data transfer,
 * not for active game state management.</p>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see DataLoader
 * @see GameEngine
 */
public class GameData {

    /** All locations in the game, keyed by ID. */
    private final Map<String, Location> locations;
    
    /** All objects in the game, keyed by ID. */
    private final Map<String, GameObject> objects;
    
    /** All characters in the game, keyed by ID. */
    private final Map<String, Character> characters;
    
    /** The player entity. */
    private final Player player;

    /** ID of the starting location (for scenario reference). */
    private final String startingLocationId;
    
    /** ID of the current location (may differ from starting). */
    private final String currentLocationId;

    /** Number of turns taken. */
    private final int turnCount;
    
    /** Maximum turns before game over. */
    private final int maxTurns;
    
    /** Whether the game has ended. */
    private final boolean gameOver;
    
    /** Message displayed at game end. */
    private final String endingMessage;

    /** Rules for object use interactions. */
    private final List<UseRule> useRules;
    
    /** Rules for giving items to characters. */
    private final List<GiveRule> giveRules;

    /**
     * Constructs GameData with minimal parameters (for save snapshots).
     * 
     * <p>This constructor is used by GameEngine when creating a save-game
     * snapshot. It sets startingLocationId equal to currentLocationId
     * and provides empty rule lists.</p>
     * 
     * @param locations         all game locations
     * @param objects           all game objects
     * @param characters        all game characters
     * @param player            the player entity
     * @param currentLocationId current player location
     * @param turnCount         turns taken
     * @param maxTurns          turn limit
     * @param gameOver          game end state
     * @param endingMessage     end game message
     */
    public GameData(Map<String, Location> locations,
                    Map<String, GameObject> objects,
                    Map<String, Character> characters,
                    Player player,
                    String currentLocationId,
                    int turnCount,
                    int maxTurns,
                    boolean gameOver,
                    String endingMessage) {

        this(locations, objects, characters, player,
                currentLocationId, // treat current as starting
                currentLocationId,
                turnCount, maxTurns, gameOver, endingMessage,
                List.of(), List.of());
    }

    /**
     * Full constructor with all game data components.
     * 
     * <p>This constructor is used by DataLoader implementations when
     * loading scenarios or save files.</p>
     * 
     * @param locations          all game locations
     * @param objects            all game objects
     * @param characters         all game characters
     * @param player             the player entity
     * @param startingLocationId scenario starting location
     * @param currentLocationId  current player location
     * @param turnCount          turns taken
     * @param maxTurns           turn limit
     * @param gameOver           game end state
     * @param endingMessage      end game message
     * @param useRules           rules for object use
     * @param giveRules          rules for giving items
     */
    public GameData(Map<String, Location> locations,
                    Map<String, GameObject> objects,
                    Map<String, Character> characters,
                    Player player,
                    String startingLocationId,
                    String currentLocationId,
                    int turnCount,
                    int maxTurns,
                    boolean gameOver,
                    String endingMessage,
                    List<UseRule> useRules,
                    List<GiveRule> giveRules) {

        this.locations = Objects.requireNonNull(locations);
        this.objects = Objects.requireNonNull(objects);
        this.characters = Objects.requireNonNull(characters);
        this.player = Objects.requireNonNull(player);
        this.startingLocationId = startingLocationId;
        this.currentLocationId = currentLocationId;
        this.turnCount = turnCount;
        this.maxTurns = maxTurns;
        this.gameOver = gameOver;
        this.endingMessage = endingMessage;
        this.useRules = useRules != null ? List.copyOf(useRules) : List.of();
        this.giveRules = giveRules != null ? List.copyOf(giveRules) : List.of();
    }

    /**
     * Returns all locations in the game.
     * 
     * @return map of location ID to Location
     */
    public Map<String, Location> getLocations() { 
        return locations; 
    }
    
    /**
     * Returns all objects in the game.
     * 
     * @return map of object ID to GameObject
     */
    public Map<String, GameObject> getObjects() { 
        return objects; 
    }
    
    /**
     * Returns all characters in the game.
     * 
     * @return map of character ID to Character
     */
    public Map<String, Character> getCharacters() { 
        return characters; 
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
     * Returns the starting location ID.
     * 
     * @return starting location ID
     */
    public String getStartingLocationId() { 
        return startingLocationId; 
    }
    
    /**
     * Returns the current location ID.
     * 
     * @return current location ID
     */
    public String getCurrentLocationId() { 
        return currentLocationId; 
    }

    /**
     * Returns the number of turns taken.
     * 
     * @return turn count
     */
    public int getTurnCount() { 
        return turnCount; 
    }
    
    /**
     * Returns the maximum turn limit.
     * 
     * @return max turns
     */
    public int getMaxTurns() { 
        return maxTurns; 
    }
    
    /**
     * Returns whether the game has ended.
     * 
     * @return true if game is over
     */
    public boolean isGameOver() { 
        return gameOver; 
    }
    
    /**
     * Returns the ending message (null if game not over).
     * 
     * @return ending message
     */
    public String getEndingMessage() { 
        return endingMessage; 
    }
    
    /**
     * Returns an immutable list of UseRules.
     * 
     * @return use rules
     */
    public List<UseRule> getUseRules() { 
        return useRules; 
    }
    
    /**
     * Returns an immutable list of GiveRules.
     * 
     * @return give rules
     */
    public List<GiveRule> getGiveRules() { 
        return giveRules; 
    }
}