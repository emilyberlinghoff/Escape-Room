package gp2212.escaperoom;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Simple DTO used by GameEngine + DataLoader to represent the whole game state.
 * This is intentionally minimal so things compile.
 */
public class GameData {

    private final Map<String, Location> locations;
    private final Map<String, GameObject> objects;
    private final Map<String, Character> characters;
    private final Player player;

    private final String startingLocationId;
    private final String currentLocationId;

    private final int turnCount;
    private final int maxTurns;
    private final boolean gameOver;
    private final String endingMessage;

    private final List<UseRule> useRules;
    private final List<GiveRule> giveRules;

    /** Constructor used by GameEngine when taking a save-game snapshot. */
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
                currentLocationId, // treat current as starting for now
                currentLocationId,
                turnCount, maxTurns, gameOver, endingMessage,
                List.of(), List.of());
    }

    /** Full constructor (use this from a real DataLoader later). */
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

    public Map<String, Location> getLocations() { return locations; }
    public Map<String, GameObject> getObjects() { return objects; }
    public Map<String, Character> getCharacters() { return characters; }
    public Player getPlayer() { return player; }

    public String getStartingLocationId() { return startingLocationId; }
    public String getCurrentLocationId() { return currentLocationId; }

    public int getTurnCount() { return turnCount; }
    public int getMaxTurns() { return maxTurns; }
    public boolean isGameOver() { return gameOver; }
    public String getEndingMessage() { return endingMessage; }
    public List<UseRule> getUseRules() { return useRules; }
    public List<GiveRule> getGiveRules() { return giveRules; }
}
