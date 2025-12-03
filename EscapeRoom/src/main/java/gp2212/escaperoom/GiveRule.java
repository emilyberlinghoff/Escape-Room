package gp2212.escaperoom;

import java.util.Collections;
import java.util.List;

/**
 * Represents a rule describing how a character reacts when given an object.
 * 
 * <p>GiveRules define the rewards and responses when the player successfully
 * gives items to NPCs. Each rule specifies what the character wants and
 * what they give in return.</p>
 * 
 * <h2>Rule Components:</h2>
 * <ul>
 *   <li><strong>Character Name:</strong> Which NPC this rule applies to</li>
 *   <li><strong>Required Object/Attribute:</strong> What the character wants</li>
 *   <li><strong>Response Text:</strong> What the character says</li>
 *   <li><strong>Reward Objects:</strong> Items given to the player</li>
 *   <li><strong>Ends Game:</strong> Whether this exchange ends the game</li>
 * </ul>
 * 
 * <h2>Matching Types:</h2>
 * <ul>
 *   <li><strong>By Name:</strong> Character wants a specific object</li>
 *   <li><strong>By Attribute:</strong> Character wants any object with an attribute</li>
 * </ul>
 * 
 * <h2>Example Rules:</h2>
 * <pre>
 *     // Guard wants valuable items
 *     characterName: "Dungeon Guard"
 *     requiredAttribute: "valuable"
 *     responseText: "Here's the exit key!"
 *     rewardObjects: ["exit_key"]
 *     
 *     // Old Prisoner wants metal for forging
 *     characterName: "Old Prisoner"
 *     requiredAttribute: "metal"
 *     responseText: "I'll forge this into a weapon."
 *     rewardObjects: ["concealed_weapon"]
 * </pre>
 * 
 * <h2>Execution Flow:</h2>
 * <ol>
 *   <li>Player uses Give command</li>
 *   <li>{@link GiveCommand} checks all GiveRules for the character</li>
 *   <li>First matching rule is applied</li>
 *   <li>Given object is removed, rewards are added</li>
 *   <li>Game may end if rule specifies</li>
 * </ol>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see GiveCommand
 * @see Character
 */
public class GiveRule {

    /** The name of the character this rule applies to. */
    private final String characterName;

    /** The exact name of the required object, if this rule is object-based. */
    private final String requiredObjectName;

    /** The required object attribute, if this rule is attribute-based. */
    private final String requiredAttribute;

    /** The descriptive text shown when the rule is triggered. */
    private final String responseText;

    /** A list of object IDs awarded to the player when the rule triggers. */
    private final List<String> rewardObjects;

    /** True if giving this item to the character ends the game. */
    private final boolean endsGame;

    /**
     * Creates a give rule that requires an exact object name.
     * 
     * @param characterName      the name of the receiving character
     * @param requiredObjectName the exact object name required
     * @param responseText       the message shown when the rule triggers
     * @param rewardObjects      objects awarded to the player
     * @param endsGame           true if this action ends the game
     */
    public GiveRule(String characterName, String requiredObjectName, 
                    String responseText, List<String> rewardObjects, boolean endsGame) {
        this.characterName = characterName;
        this.requiredObjectName = requiredObjectName;
        this.requiredAttribute = null;
        this.responseText = responseText;
        this.rewardObjects = rewardObjects == null ? Collections.emptyList() : List.copyOf(rewardObjects);
        this.endsGame = endsGame;
    }

    /**
     * Creates a give rule that requires an attribute instead of an object name.
     * 
     * @param characterName     the name of the receiving character
     * @param requiredAttribute an attribute the object must possess
     * @param responseText      the message shown when the rule triggers
     * @param rewardObjects     objects awarded to the player
     * @param endsGame          true if this action ends the game
     * @param attributeRuleFlag dummy flag to differentiate the constructor
     */
    public GiveRule(String characterName, String requiredAttribute, 
                    String responseText, List<String> rewardObjects, 
                    boolean endsGame, boolean attributeRuleFlag) {
        this.characterName = characterName;
        this.requiredObjectName = null;
        this.requiredAttribute = requiredAttribute;
        this.responseText = responseText;
        this.rewardObjects = rewardObjects == null ? Collections.emptyList() : List.copyOf(rewardObjects);
        this.endsGame = endsGame;
    }

    /**
     * Returns the name of the character this rule applies to.
     * 
     * @return the character name
     */
    public String getCharacterName() {
        return characterName;
    }

    /**
     * Returns the required object name.
     * 
     * @return the required object name, or null if the rule is attribute-based
     */
    public String getRequiredObjectName() {
        return requiredObjectName;
    }

    /**
     * Returns the required attribute.
     * 
     * @return the required attribute, or null if the rule is object-based
     */
    public String getRequiredAttribute() {
        return requiredAttribute;
    }

    /**
     * Returns the text message shown when the rule triggers.
     * 
     * @return the response text
     */
    public String getResponseText() {
        return responseText;
    }

    /**
     * Returns an immutable list of object IDs awarded to the player.
     * 
     * @return list of reward object IDs
     */
    public List<String> getRewardObjects() {
        return rewardObjects;
    }

    /**
     * Returns whether this give action ends the game.
     * 
     * @return true if the game ends after this exchange
     */
    public boolean endsGame() {
        return endsGame;
    }

    /**
     * Determines whether this rule matches the given object.
     * 
     * <p>The rule matches if:</p>
     * <ul>
     *   <li>The object's name equals requiredObjectName, or</li>
     *   <li>The object's ID equals requiredObjectName, or</li>
     *   <li>The object has the requiredAttribute</li>
     * </ul>
     * 
     * @param obj the object the player is giving
     * @return true if this rule applies
     */
    public boolean matches(GameObject obj) {
        if (obj == null) {
            return false;
        }

        if (requiredObjectName != null) {
            // Check both ID and name (case-insensitive)
            return requiredObjectName.equalsIgnoreCase(obj.getName())
                    || requiredObjectName.equalsIgnoreCase(obj.getId());
        }

        if (requiredAttribute != null) {
            return obj.getAttributes().containsKey(requiredAttribute);
        }

        return false;
    }
}
