package gp2212.escaperoom;

import java.util.List;

/**
 * Command that allows the player to give items to characters.
 * 
 * <p>The GiveCommand transfers objects from the player's inventory to
 * NPCs. If the character wants the object (based on {@link GiveRule}s),
 * they may respond with dialogue, give rewards, or trigger game events.</p>
 * 
 * <h2>Usage Examples:</h2>
 * <pre>
 *     give gold coin to guard
 *     give spell book to wizard
 *     give rusty knife to old prisoner
 * </pre>
 * 
 * <h2>Give Rules:</h2>
 * <p>Each character may have associated {@link GiveRule}s that define:</p>
 * <ul>
 *   <li>What objects they want (by name or attribute)</li>
 *   <li>Their response dialogue when receiving the item</li>
 *   <li>Reward objects given back to the player</li>
 *   <li>Whether the exchange ends the game</li>
 * </ul>
 * 
 * <h2>Examples from the Game:</h2>
 * <ul>
 *   <li>Guard wants valuable items → gives exit key</li>
 *   <li>Wizard wants knowledge items → gives silver key</li>
 *   <li>Old Prisoner wants metal items → forges a weapon</li>
 * </ul>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see Command
 * @see GiveRule
 * @see Character
 */
public class GiveCommand extends Command {

    /** The name or ID of the object to give. */
    private final String objectName;
    
    /** The name of the character to give the object to. */
    private final String characterName;

    /**
     * Creates a new GiveCommand.
     * 
     * @param objectName    the name or ID of the object to give
     * @param characterName the name of the receiving character
     */
    public GiveCommand(String objectName, String characterName) {
        super("give");
        this.objectName = objectName;
        this.characterName = characterName;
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
     * Executes the give command.
     * 
     * <p>Validates that the object is in inventory and the character is
     * present, then checks GiveRules to determine if the character wants
     * the object and what rewards to give.</p>
     * 
     * @param engine the game engine providing access to game state
     * @return a CommandResult with the character's response or an error message
     */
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
     * Applies a matching GiveRule, handling item transfer and rewards.
     * 
     * <p>This method:</p>
     * <ol>
     *   <li>Removes the given object from the player's inventory</li>
     *   <li>Adds any reward objects to the player's inventory</li>
     *   <li>Ends the game if the rule specifies</li>
     * </ol>
     * 
     * @param engine the game engine
     * @param player the player giving the item
     * @param rule   the matching GiveRule
     * @param obj    the object being given
     * @return a CommandResult with the character's response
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
