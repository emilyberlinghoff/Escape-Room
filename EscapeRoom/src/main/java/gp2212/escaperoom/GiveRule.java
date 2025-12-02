package gp2212.escaperoom;

import java.util.Collections;
import java.util.List;

/**
 * Represents a rule describing how a character reacts when the player gives
 * an object to them.
 *
 * A give rule defines the following:
 * - The character receiving the object
 * - The required object name or required attribute
 * - A text response shown to the player
 * - A list of objects awarded to the player
 * - A flag indicating whether the game should end
 *
 * A give rule is triggered when:
 *
 * 1. The player uses the Give command
 * 2. The player selects a character in the current location
 * 3. The player selects an item in their inventory
 * 4. The game engine checks the character's give rules
 * 5. If the object name matches the rule or the object has the required attribute,
 *    this rule applies
 *
 * A matching rule causes:
 * - The given object to be removed from the player's inventory
 * - The reward objects to be added to the player's inventory
 * - The response text to be displayed
 * - The game to end if endsGame is true
 *
 * GiveRule itself does not modify the game state. It only provides data and
 * matching logic. The GameEngine performs the actual updates.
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

    /** A list of object names awarded to the player when the rule triggers. */
    private final List<String> rewardObjects;

    /** True if giving this item to the character ends the game. */
    private final boolean endsGame;

    /**
     * Creates a give rule that requires an exact object name.
     *
     * @param characterName the name of the receiving character
     * @param requiredObjectName the exact object name required
     * @param responseText the message shown when the rule triggers
     * @param rewardObjects objects awarded to the player
     * @param endsGame true if this action ends the game
     */
    public GiveRule(String characterName, String requiredObjectName, String responseText, List<String> rewardObjects, boolean endsGame) {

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
     * @param characterName the name of the receiving character
     * @param requiredAttribute an attribute the object must possess
     * @param responseText the message shown when the rule triggers
     * @param rewardObjects objects awarded to the player
     * @param endsGame true if this action ends the game
     * @param attributeRuleFlag dummy flag to differentiate the constructor
     */
    public GiveRule(String characterName, String requiredAttribute, String responseText, List<String> rewardObjects, boolean endsGame, boolean attributeRuleFlag) {

        this.characterName = characterName;
        this.requiredObjectName = null;
        this.requiredAttribute = requiredAttribute;
        this.responseText = responseText;
        this.rewardObjects = rewardObjects == null ? Collections.emptyList() : List.copyOf(rewardObjects);
        this.endsGame = endsGame;
    }

    /** Returns the name of the character this rule applies to. */
    public String getCharacterName() {
        return characterName;
    }

    /** Returns the required object name, or null if the rule is attribute-based. */
    public String getRequiredObjectName() {
        return requiredObjectName;
    }

    /** Returns the required attribute, or null if the rule is object-based. */
    public String getRequiredAttribute() {
        return requiredAttribute;
    }

    /** Returns the text message shown when the rule triggers. */
    public String getResponseText() {
        return responseText;
    }

    /** Returns an immutable list of object names awarded to the player. */
    public List<String> getRewardObjects() {
        return rewardObjects;
    }

    /** Returns true if this give action ends the game. */
    public boolean endsGame() {
        return endsGame;
    }

    /**
     * Determines whether this rule matches the given object.
     * The rule matches if:
     * - The object's name equals requiredObjectName, or
     * - The object's ID equals requiredObjectName, or
     * - The object contains requiredAttribute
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
