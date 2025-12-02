package gp2212.escaperoom;

import java.util.List;

/**
 * Command that allows the player to use an object, either on its own or with another object.
 *
 * The Use command is highly versatile and serves as the primary puzzle-solving mechanism.
 * It allows for object substitution based on UseRules defined in the game data.
 *
 * Usage patterns:
 *   - use key (single object use)
 *   - use key with door (two object use)
 *
 * When a use action succeeds:
 *   - The used object(s) are removed from inventory or location
 *   - New resulting objects are added to inventory or location
 *   - Descriptive text is displayed to the player
 */
public class UseCommand extends Command {

    private final String primaryObjectName;
    private final String secondaryObjectName;  // null if single-object use

    /**
     * Construct a single-object use command.
     */
    public UseCommand(String primaryObjectName) {
        super("use");
        this.primaryObjectName = primaryObjectName;
        this.secondaryObjectName = null;
    }

    /**
     * Construct a two-object use command.
     */
    public UseCommand(String primaryObjectName, String secondaryObjectName) {
        super("use");
        this.primaryObjectName = primaryObjectName;
        this.secondaryObjectName = secondaryObjectName;
    }

    @Override
    public String perform(GameEngine engine, String[] args) {
        CommandResult result = execute(engine);
        return result.getMessage();
    }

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
     * This creates a GameObject wrapper around a Character.
     */
    private static class CharacterProxy extends GameObject {
        public CharacterProxy(Character character) {
            super(character.getId(), character.getName(), character.getDescription(), false);
        }
    }

    /**
     * Handle single-object use by finding a matching UseRule.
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
     * Handle two-object use by finding a matching UseRule.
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
     * Apply a UseRule by removing used objects and creating resulting objects.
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

        // Special handling: Check for death trigger in result text
        if (rule.getResultText().toLowerCase().contains("you have died")) {
            engine.triggerDeath(rule.getResultText());
        }

        // Special handling: Check for character removal
        // If we're attacking a character (second object is a character name)
        if (second != null) {
            // Check if we created a "dead_" version of something
            for (String resultObjectId : rule.getResultingObjects()) {
                if (resultObjectId.startsWith("dead_")) {
                    // Extract character name from dead_guard -> guard -> dungeon_guard
                    String characterId = "dungeon_" + resultObjectId.substring(5);
                    Character character = location.getCharacterByName(characterId);
                    if (character == null) {
                        // Try without dungeon_ prefix
                        character = location.getCharacterByName(resultObjectId.substring(5));
                    }
                    if (character != null) {
                        location.removeCharacter(character);
                    }
                }
            }
        }

        return CommandResult.ofMessage(rule.getResultText());
    }

    /**
     * Find an object by name in the player's inventory or current location.
     * Also checks by ID if name lookup fails.
     *
     * IMPORTANT: Pickable objects MUST be in inventory to use them.
     * Non-pickable objects can be used directly in the location.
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
