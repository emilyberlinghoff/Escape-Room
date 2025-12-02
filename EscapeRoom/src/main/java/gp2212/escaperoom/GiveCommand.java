package gp2212.escaperoom;

import java.util.List;

/**
 * Command that allows the player to give an object from their inventory to a character.
 *
 * If the character wants the object (based on GiveRules), they may:
 *   - Say something in response
 *   - Give objects back to the player
 *   - End the game
 *
 * If the character doesn't want the object, it remains in the player's inventory.
 *
 * Usage:
 *   give apple to merchant
 *   give key to guard
 */
public class GiveCommand extends Command {

    private final String objectName;
    private final String characterName;

    public GiveCommand(String objectName, String characterName) {
        super("give");
        this.objectName = objectName;
        this.characterName = characterName;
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
            return CommandResult.ofMessage("You are nowhere. You cannot give anything to anyone.");
        }

        // Validate input
        if (objectName == null || objectName.isBlank()) {
            return CommandResult.ofMessage("Give what?");
        }

        if (characterName == null || characterName.isBlank()) {
            return CommandResult.ofMessage("Give to whom?");
        }

        // Find the object in inventory
        GameObject obj = player.getInventoryObject(objectName);
        
        // Try by ID if not found by name
        if (obj == null) {
            for (GameObject candidate : player.getInventory()) {
                if (candidate != null && objectName.equalsIgnoreCase(candidate.getId())) {
                    obj = candidate;
                    break;
                }
            }
        }

        if (obj == null) {
            return CommandResult.ofMessage("You don't have '" + objectName + "' in your inventory.");
        }

        // Find the character
        Character character = location.getCharacterByName(characterName);
        
        if (character == null) {
            return CommandResult.ofMessage("There is no one here by that name.");
        }

        // Check GiveRules to see if character wants this object
        List<GiveRule> rules = engine.getGiveRules();
        
        for (GiveRule rule : rules) {
            if (rule.getCharacterName().equalsIgnoreCase(character.getName()) && rule.matches(obj)) {
                return applyGiveRule(engine, player, rule, obj);
            }
        }

        // No matching rule found
        return CommandResult.ofMessage(character.getName() + " has no need for that.");
    }

    /**
     * Apply a GiveRule by removing the given object and potentially:
     *   - Giving reward objects to the player
     *   - Ending the game
     */
    private CommandResult applyGiveRule(GameEngine engine, Player player, GiveRule rule, GameObject obj) {
        // Remove the given object from inventory
        player.removeFromInventory(obj);

        // Add reward objects to inventory
        for (String rewardObjectId : rule.getRewardObjects()) {
            GameObject rewardObj = engine.getObjects().get(rewardObjectId);
            if (rewardObj != null) {
                player.addToInventory(rewardObj);
            }
        }

        // Check if this ends the game
        if (rule.endsGame()) {
            engine.endGame(rule.getResponseText());
        }

        return CommandResult.ofMessage(rule.getResponseText());
    }
}
