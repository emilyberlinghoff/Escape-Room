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
        if (primaryObj == null) {
            return CommandResult.ofMessage("You don't have '" + primaryObjectName + "' and it's not here.");
        }

        // Determine if this is single or two-object use
        if (secondaryObjectName == null || secondaryObjectName.isBlank()) {
            // Single object use
            return handleSingleUse(engine, player, location, primaryObj);
        } else {
            // Two object use
            GameObject secondaryObj = findObject(secondaryObjectName, player, location);
            if (secondaryObj == null) {
                return CommandResult.ofMessage("You don't have '" + secondaryObjectName + "' and it's not here.");
            }
            return handleTwoObjectUse(engine, player, location, primaryObj, secondaryObj);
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

        return CommandResult.ofMessage(rule.getResultText());
    }

    /**
     * Find an object by name in the player's inventory or current location.
     * Also checks by ID if name lookup fails.
     */
    private GameObject findObject(String name, Player player, Location location) {
        // Check inventory by name
        GameObject obj = player.getInventoryObject(name);
        if (obj != null) return obj;

        // Check location by name
        obj = location.getObjectByName(name);
        if (obj != null) return obj;

        // Check inventory by ID
        for (GameObject candidate : player.getInventory()) {
            if (candidate != null && name.equalsIgnoreCase(candidate.getId())) {
                return candidate;
            }
        }

        // Check location by ID
        for (GameObject candidate : location.getObjects()) {
            if (candidate != null && name.equalsIgnoreCase(candidate.getId())) {
                return candidate;
            }
        }

        return null;
    }
}
