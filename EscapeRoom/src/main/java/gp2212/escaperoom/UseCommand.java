package gp2212.escaperoom;

import java.util.List;

/**
 * Command that allows the player to use objects, either alone or combined.
 * 
 * <p>The UseCommand is the primary puzzle-solving mechanism in the Escape Room.
 * It enables both single-object actions (like examining a picture frame) and
 * two-object combinations (like using a key on a door).</p>
 * 
 * <h2>Usage Patterns:</h2>
 * <pre>
 *     use key                    - Single object use
 *     use key with door          - Two object use
 *     use brass key with locked iron door  - Full names
 * </pre>
 * 
 * <h2>Rule Matching:</h2>
 * <p>Use actions are governed by {@link UseRule}s which can match by:</p>
 * <ul>
 *   <li>Exact object name or ID</li>
 *   <li>Object attributes (sharp, heavy, hot, etc.)</li>
 * </ul>
 * 
 * <h2>Special Effects:</h2>
 * <p>UseRules can trigger various effects:</p>
 * <ul>
 *   <li>Remove used objects</li>
 *   <li>Create new objects (unlocked door, broken case)</li>
 *   <li>Unlock connections between locations</li>
 *   <li>Remove characters (kill enemies)</li>
 *   <li>Trigger player death</li>
 * </ul>
 * 
 * <h2>Inventory Requirements:</h2>
 * <p>Pickable objects must be in the player's inventory to use them.
 * Fixed objects (like doors) can be used directly in the location.</p>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see Command
 * @see UseRule
 * @see GameObject
 */
public class UseCommand extends Command {

    /** The name or ID of the primary object to use. */
    private final String primaryObjectName;
    
    /** The name or ID of the secondary object (null for single-object use). */
    private final String secondaryObjectName;

    /**
     * Constructs a single-object use command.
     * 
     * @param primaryObjectName the object to use
     */
    public UseCommand(String primaryObjectName) {
        super("use");
        this.primaryObjectName = primaryObjectName;
        this.secondaryObjectName = null;
    }

    /**
     * Constructs a two-object use command.
     * 
     * @param primaryObjectName   the first object (tool/key)
     * @param secondaryObjectName the second object (target/lock)
     */
    public UseCommand(String primaryObjectName, String secondaryObjectName) {
        super("use");
        this.primaryObjectName = primaryObjectName;
        this.secondaryObjectName = secondaryObjectName;
    }

    /**
     * Legacy text-based interface for command execution.
     * 
     * @param engine the game engine
     * @param args   additional command arguments (unused)
     * @return the result message
     */
    @Override
    public String perform(GameEngine engine, String[] args) {
        CommandResult result = execute(engine);
        return result.getMessage();
    }

    /**
     * Executes the use command.
     * 
     * <p>Validates that objects exist and are accessible, then searches
     * for a matching UseRule to apply.</p>
     * 
     * @param engine the game engine providing access to game state
     * @return a CommandResult with the action outcome or error message
     */
    @Override
    public CommandResult execute(GameEngine engine) {
        Player player = engine.getPlayer();
        Location location = engine.getCurrentLocation();

        if (location == null) {
            return CommandResult.ofMessage("You are nowhere. You cannot use anything.");
        }

        // Validate input
        if (primaryObjectName == null || primaryObjectName.isBlank()) {
            return CommandResult.ofMessage("Use what?");
        }

        // Find the primary object
        GameObject primaryObj = findObject(primaryObjectName, player, location);

        // Check if object exists but is not in inventory (and is pickable)
        if (primaryObj == null) {
            GameObject roomObj = location.getObjectByName(primaryObjectName);
            if (roomObj == null) {
                // Try by ID
                for (GameObject candidate : location.getObjects()) {
                    if (candidate != null && primaryObjectName.equalsIgnoreCase(candidate.getId())) {
                        roomObj = candidate;
                        break;
                    }
                }
            }

            if (roomObj != null && roomObj.canBePickedUp()) {
                return CommandResult.ofMessage(
                        "You need to pick up the " + roomObj.getName() + " first before you can use it."
                );
            }
            return CommandResult.ofMessage("You don't have '" + primaryObjectName + "' and it's not here.");
        }

        // Additional check: If primary object is pickable and found, ensure it's in inventory
        if (primaryObj.canBePickedUp() && !player.getInventory().contains(primaryObj)) {
            return CommandResult.ofMessage(
                    "You need to pick up the " + primaryObj.getName() + " first before you can use it."
            );
        }

        // Determine if this is single or two-object use
        if (secondaryObjectName == null || secondaryObjectName.isBlank()) {
            // Single object use
            return handleSingleUse(engine, player, location, primaryObj);
        } else {
            // Two object use
            GameObject secondaryObj = findObject(secondaryObjectName, player, location);

            // If not found as object, check if it's a character
            if (secondaryObj == null) {
                Character character = location.getCharacterByName(secondaryObjectName);
                if (character != null) {
                    // Create a temporary GameObject to represent the character for UseRule matching
                    secondaryObj = new CharacterProxy(character);
                }
            }

            // Check if secondary object exists but is not in inventory
            if (secondaryObj == null) {
                GameObject roomObj = location.getObjectByName(secondaryObjectName);
                if (roomObj == null) {
                    // Try by ID
                    for (GameObject candidate : location.getObjects()) {
                        if (candidate != null && secondaryObjectName.equalsIgnoreCase(candidate.getId())) {
                            roomObj = candidate;
                            break;
                        }
                    }
                }

                if (roomObj != null && roomObj.canBePickedUp()) {
                    return CommandResult.ofMessage(
                            "You need to pick up the " + roomObj.getName() + " first before you can use it."
                    );
                }
                return CommandResult.ofMessage("You don't have '" + secondaryObjectName + "' and it's not here.");
            }

            // Additional check: If secondary object is pickable, ensure it's in inventory
            // Skip this check for CharacterProxy
            if (!(secondaryObj instanceof CharacterProxy) &&
                    secondaryObj.canBePickedUp() &&
                    !player.getInventory().contains(secondaryObj)) {
                return CommandResult.ofMessage(
                        "You need to pick up the " + secondaryObj.getName() + " first before you can use it."
                );
            }

            return handleTwoObjectUse(engine, player, location, primaryObj, secondaryObj);
        }
    }

    /**
     * Proxy class to allow characters to be targeted by UseRules.
     * 
     * <p>Creates a GameObject wrapper around a Character so that UseRules
     * can target characters (e.g., using a weapon on a guard).</p>
     */
    private static class CharacterProxy extends GameObject {
        /**
         * Creates a proxy for the given character.
         * 
         * @param character the character to wrap
         */
        public CharacterProxy(Character character) {
            super(character.getId(), character.getName(), character.getDescription(), false);
        }
    }

    /**
     * Handles single-object use by finding a matching UseRule.
     * 
     * @param engine   the game engine
     * @param player   the player
     * @param location the current location
     * @param obj      the object being used
     * @return the result of the use action
     */
    private CommandResult handleSingleUse(GameEngine engine, Player player, Location location, GameObject obj) {
        List<UseRule> rules = engine.getUseRules();

        for (UseRule rule : rules) {
            if (rule.matchesSingle(obj)) {
                return applyUseRule(engine, player, location, rule, obj, null);
            }
        }

        return CommandResult.ofMessage("You can't use the " + obj.getName() + " like that.");
    }

    /**
     * Handles two-object use by finding a matching UseRule.
     * 
     * @param engine   the game engine
     * @param player   the player
     * @param location the current location
     * @param first    the primary object
     * @param second   the secondary object
     * @return the result of the use action
     */
    private CommandResult handleTwoObjectUse(GameEngine engine, Player player, Location location,
                                             GameObject first, GameObject second) {
        List<UseRule> rules = engine.getUseRules();

        for (UseRule rule : rules) {
            if (rule.matchesPair(first, second)) {
                return applyUseRule(engine, player, location, rule, first, second);
            }
        }

        return CommandResult.ofMessage("You can't use the " + first.getName() + " with the " + second.getName() + ".");
    }

    /**
     * Applies a UseRule, handling object transformation and special effects.
     * 
     * <p>This method handles:</p>
     * <ul>
     *   <li>Removing used objects from inventory/location</li>
     *   <li>Creating resulting objects</li>
     *   <li>Unlocking connections</li>
     *   <li>Removing characters</li>
     *   <li>Triggering death</li>
     * </ul>
     * 
     * @param engine   the game engine
     * @param player   the player
     * @param location the current location
     * @param rule     the matching UseRule
     * @param first    the primary object
     * @param second   the secondary object (may be null)
     * @return the result message from the rule
     */
    private CommandResult applyUseRule(GameEngine engine, Player player, Location location,
                                       UseRule rule, GameObject first, GameObject second) {

        boolean firstInInventory = player.getInventory().contains(first);
        boolean secondInInventory = (second != null) && player.getInventory().contains(second);

        // Determine where to place resulting objects
        boolean placeInLocation = (!firstInInventory) || (second != null && !secondInInventory);

        // Remove used objects
        if (firstInInventory) {
            player.removeFromInventory(first);
        } else {
            location.removeObject(first);
        }

        if (second != null) {
            if (secondInInventory) {
                player.removeFromInventory(second);
            } else {
                location.removeObject(second);
            }
        }

        // Create resulting objects
        for (String resultObjectId : rule.getResultingObjects()) {
            GameObject resultObj = engine.getObjects().get(resultObjectId);

            if (resultObj != null) {
                if (placeInLocation) {
                    location.addObject(resultObj);
                } else {
                    player.addToInventory(resultObj);
                }
            }
        }

        // Special handling: If unlocking a door, unlock the corresponding connection
        if (second != null && second.getId().toLowerCase().contains("door")) {
            // Try to find and unlock connections in this location
            for (Connection conn : location.getConnections().values()) {
                if (conn.isLocked()) {
                    conn.unlock();
                }
            }
        }

        // Special handling: Check for death trigger
        if (rule.isDeathTrigger()) {
            engine.triggerDeath(rule.getResultText());
        }

        // Special handling: Check for character removal
        if (rule.getRemovesCharacter() != null) {
            String characterId = rule.getRemovesCharacter();

            // Search for character by ID (not by name!)
            Character characterToRemove = null;
            for (Character character : location.getCharacters()) {
                if (character != null && characterId.equalsIgnoreCase(character.getId())) {
                    characterToRemove = character;
                    break;
                }
            }

            if (characterToRemove != null) {
                location.removeCharacter(characterToRemove);
            }
        }

        return CommandResult.ofMessage(rule.getResultText());
    }

    /**
     * Finds an object by name in inventory or location.
     * 
     * <p>Pickable objects must be in inventory to be usable.
     * Non-pickable objects can be used directly in the location.</p>
     * 
     * @param name     the object name or ID
     * @param player   the player
     * @param location the current location
     * @return the found object, or null if not found
     */
    private GameObject findObject(String name, Player player, Location location) {
        // Check inventory by name
        GameObject obj = player.getInventoryObject(name);
        if (obj != null) return obj;

        // Check inventory by ID
        for (GameObject candidate : player.getInventory()) {
            if (candidate != null && name.equalsIgnoreCase(candidate.getId())) {
                return candidate;
            }
        }

        // Check location by name - but ONLY if object cannot be picked up
        obj = location.getObjectByName(name);
        if (obj != null) {
            if (obj.canBePickedUp()) {
                // Object is pickable but not in inventory - must pick it up first!
                return null;
            }
            return obj;
        }

        // Check location by ID - but ONLY if object cannot be picked up
        for (GameObject candidate : location.getObjects()) {
            if (candidate != null && name.equalsIgnoreCase(candidate.getId())) {
                if (candidate.canBePickedUp()) {
                    // Object is pickable but not in inventory - must pick it up first!
                    return null;
                }
                return candidate;
            }
        }

        return null;
    }
}
