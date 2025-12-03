package gp2212.escaperoom;

import java.util.Collections;
import java.util.List;

/**
 * Represents a rule defining how objects behave when used.
 * 
 * <p>UseRules are the core puzzle mechanism of the Escape Room engine.
 * They define what happens when a player uses one object, or uses one
 * object with another. Rules can match by exact object name/ID or by
 * object attributes.</p>
 * 
 * <h2>Rule Components:</h2>
 * <ul>
 *   <li><strong>Primary Object/Attribute:</strong> The first object requirement</li>
 *   <li><strong>Secondary Object/Attribute:</strong> The second object requirement (optional)</li>
 *   <li><strong>Result Text:</strong> Message shown when the rule triggers</li>
 *   <li><strong>Resulting Objects:</strong> New objects created by this action</li>
 *   <li><strong>Special Effects:</strong> Character removal, death triggers</li>
 * </ul>
 * 
 * <h2>Matching Types:</h2>
 * <ul>
 *   <li><strong>By Name:</strong> Exact match on object name or ID</li>
 *   <li><strong>By Attribute:</strong> Match any object with a specific attribute</li>
 * </ul>
 * 
 * <h2>Example Rules:</h2>
 * <pre>
 *     // Using a key on a door (by name)
 *     primaryObject: "brass_key"
 *     secondaryObject: "locked_door"
 *     resultText: "The door unlocks!"
 *     resultingObjects: ["open_door"]
 *     
 *     // Using any sharp object on vines (by attribute)
 *     primaryAttribute: "sharp"
 *     secondaryObject: "thick_vines"
 *     resultText: "You cut through the vines."
 *     resultingObjects: ["cut_rope"]
 * </pre>
 * 
 * <h2>Data vs Logic Separation:</h2>
 * <p>UseRule only stores rule data and matching logic. The actual game
 * state modifications (removing objects, creating new ones) are performed
 * by {@link UseCommand} and {@link GameEngine}.</p>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see UseCommand
 * @see GameObject
 */
public class UseRule {

    /** Name of the first required object, if matched by object name. */
    private final String primaryObjectName;

    /** Attribute of the first required object, if matched by attribute. */
    private final String primaryAttribute;

    /** Name of the second object, or null if the rule is single-object use. */
    private final String secondaryObjectName;

    /** Attribute of the second object, or null if not attribute-based. */
    private final String secondaryAttribute;

    /** Text shown to the player when this rule triggers. */
    private final String resultText;

    /** List of newly created objects after applying the use rule. */
    private final List<String> resultingObjects;

    /** ID of character to remove when this rule triggers (optional). */
    private final String removesCharacter;

    /** Whether this rule triggers player death. */
    private final boolean deathTrigger;

    /**
     * Constructs a rule involving a primary object only, matched by object name.
     * 
     * @param primaryObjectName the required object name
     * @param resultText        the description shown when the action succeeds
     * @param resultingObjects  objects produced by this use action
     */
    public UseRule(String primaryObjectName, String resultText, List<String> resultingObjects) {
        this.primaryObjectName = primaryObjectName;
        this.primaryAttribute = null;
        this.secondaryObjectName = null;
        this.secondaryAttribute = null;
        this.resultText = resultText;
        this.resultingObjects = resultingObjects == null ? Collections.emptyList() : List.copyOf(resultingObjects);
        this.removesCharacter = null;
        this.deathTrigger = false;
    }

    /**
     * Constructs a rule involving a primary object only, matched by attribute.
     * 
     * @param primaryAttribute  the required attribute
     * @param resultText        the description shown when the action succeeds
     * @param resultingObjects  objects produced by this use action
     * @param attributeRuleFlag dummy flag to distinguish this constructor
     */
    public UseRule(String primaryAttribute, String resultText, List<String> resultingObjects, 
                   boolean attributeRuleFlag) {
        this.primaryObjectName = null;
        this.primaryAttribute = primaryAttribute;
        this.secondaryObjectName = null;
        this.secondaryAttribute = null;
        this.resultText = resultText;
        this.resultingObjects = resultingObjects == null ? Collections.emptyList() : List.copyOf(resultingObjects);
        this.removesCharacter = null;
        this.deathTrigger = false;
    }

    /**
     * Constructs a rule involving two objects, both matched by name.
     * 
     * @param primaryObjectName   first required object name
     * @param secondaryObjectName second required object name
     * @param resultText          text shown upon successful use
     * @param resultingObjects    list of objects created after use
     */
    public UseRule(String primaryObjectName, String secondaryObjectName, 
                   String resultText, List<String> resultingObjects) {
        this.primaryObjectName = primaryObjectName;
        this.primaryAttribute = null;
        this.secondaryObjectName = secondaryObjectName;
        this.secondaryAttribute = null;
        this.resultText = resultText;
        this.resultingObjects = resultingObjects == null ? Collections.emptyList() : List.copyOf(resultingObjects);
        this.removesCharacter = null;
        this.deathTrigger = false;
    }

    /**
     * Constructs a rule involving a primary attribute and a secondary object name.
     * 
     * @param primaryAttribute    required attribute on the first object
     * @param secondaryObjectName required second object name
     * @param resultText          descriptive text
     * @param resultingObjects    new objects created
     * @param attributeRuleFlag   dummy flag to distinguish constructor
     */
    public UseRule(String primaryAttribute, String secondaryObjectName, 
                   String resultText, List<String> resultingObjects, int attributeRuleFlag) {
        this.primaryObjectName = null;
        this.primaryAttribute = primaryAttribute;
        this.secondaryObjectName = secondaryObjectName;
        this.secondaryAttribute = null;
        this.resultText = resultText;
        this.resultingObjects = resultingObjects == null ? Collections.emptyList() : List.copyOf(resultingObjects);
        this.removesCharacter = null;
        this.deathTrigger = false;
    }

    /**
     * Constructs a rule where both primary and secondary requirements are
     * based on attributes instead of names.
     * 
     * @param primaryAttribute   required attribute on the first object
     * @param secondaryAttribute required attribute on the second object
     * @param resultText         descriptive text
     * @param resultingObjects   new objects created
     * @param attributeRuleFlag1 dummy flag to distinguish constructor
     * @param attributeRuleFlag2 dummy flag to distinguish constructor
     */
    public UseRule(String primaryAttribute, String secondaryAttribute, 
                   String resultText, List<String> resultingObjects, 
                   boolean attributeRuleFlag1, boolean attributeRuleFlag2) {
        this.primaryObjectName = null;
        this.primaryAttribute = primaryAttribute;
        this.secondaryObjectName = null;
        this.secondaryAttribute = secondaryAttribute;
        this.resultText = resultText;
        this.resultingObjects = resultingObjects == null ? Collections.emptyList() : List.copyOf(resultingObjects);
        this.removesCharacter = null;
        this.deathTrigger = false;
    }

    /**
     * Full constructor with all optional fields for use by JDataLoader.
     * 
     * @param primaryObjectName   first required object name (or null)
     * @param primaryAttribute    first required attribute (or null)
     * @param secondaryObjectName second required object name (or null)
     * @param secondaryAttribute  second required attribute (or null)
     * @param resultText          text shown upon successful use
     * @param resultingObjects    list of objects created after use
     * @param removesCharacter    ID of character to remove (or null)
     * @param deathTrigger        whether this rule kills the player
     */
    public UseRule(String primaryObjectName, String primaryAttribute,
                   String secondaryObjectName, String secondaryAttribute,
                   String resultText, List<String> resultingObjects,
                   String removesCharacter, boolean deathTrigger) {
        this.primaryObjectName = primaryObjectName;
        this.primaryAttribute = primaryAttribute;
        this.secondaryObjectName = secondaryObjectName;
        this.secondaryAttribute = secondaryAttribute;
        this.resultText = resultText;
        this.resultingObjects = resultingObjects == null ? Collections.emptyList() : List.copyOf(resultingObjects);
        this.removesCharacter = removesCharacter;
        this.deathTrigger = deathTrigger;
    }

    /**
     * Returns the required primary object name.
     * 
     * @return the primary object name, or null if attribute-based
     */
    public String getPrimaryObjectName() {
        return primaryObjectName;
    }

    /**
     * Returns the required primary attribute.
     * 
     * @return the primary attribute, or null if name-based
     */
    public String getPrimaryAttribute() {
        return primaryAttribute;
    }

    /**
     * Returns the required secondary object name.
     * 
     * @return the secondary object name, or null if single-object or attribute-based
     */
    public String getSecondaryObjectName() {
        return secondaryObjectName;
    }

    /**
     * Returns the required secondary attribute.
     * 
     * @return the secondary attribute, or null if name-based
     */
    public String getSecondaryAttribute() {
        return secondaryAttribute;
    }

    /**
     * Returns the text describing what happens when the rule triggers.
     * 
     * @return the result text
     */
    public String getResultText() {
        return resultText;
    }

    /**
     * Returns an immutable list of object IDs produced by this rule.
     * 
     * @return list of resulting object IDs
     */
    public List<String> getResultingObjects() {
        return resultingObjects;
    }

    /**
     * Returns the ID of the character to remove when this rule triggers.
     * 
     * @return character ID to remove, or null if none
     */
    public String getRemovesCharacter() {
        return removesCharacter;
    }

    /**
     * Returns whether this rule triggers player death.
     * 
     * @return true if this rule kills the player
     */
    public boolean isDeathTrigger() {
        return deathTrigger;
    }

    /**
     * Determines whether this rule matches a single-object use.
     * 
     * <p>This matches only when secondary requirements are null.</p>
     * 
     * @param obj the object the player is attempting to use
     * @return true if this rule applies
     */
    public boolean matchesSingle(GameObject obj) {
        if (secondaryObjectName != null || secondaryAttribute != null) {
            return false;
        }
        if (obj == null) {
            return false;
        }
        if (primaryObjectName != null) {
            // Check both ID and name (case-insensitive)
            return primaryObjectName.equalsIgnoreCase(obj.getName())
                    || primaryObjectName.equalsIgnoreCase(obj.getId());
        }
        if (primaryAttribute != null) {
            return obj.getAttributes().containsKey(primaryAttribute);
        }
        return false;
    }

    /**
     * Determines whether this rule matches a two-object use.
     * 
     * @param first  the first object
     * @param second the second object
     * @return true if both objects satisfy the rule
     */
    public boolean matchesPair(GameObject first, GameObject second) {
        if (first == null || second == null) {
            return false;
        }

        boolean primaryMatches = false;
        boolean secondaryMatches = false;

        if (primaryObjectName != null) {
            // Check both ID and name (case-insensitive)
            primaryMatches = primaryObjectName.equalsIgnoreCase(first.getName())
                    || primaryObjectName.equalsIgnoreCase(first.getId());
        } else if (primaryAttribute != null) {
            primaryMatches = first.getAttributes().containsKey(primaryAttribute);
        }

        if (secondaryObjectName != null) {
            // Check both ID and name (case-insensitive)
            secondaryMatches = secondaryObjectName.equalsIgnoreCase(second.getName())
                    || secondaryObjectName.equalsIgnoreCase(second.getId());
        } else if (secondaryAttribute != null) {
            secondaryMatches = second.getAttributes().containsKey(secondaryAttribute);
        }

        return primaryMatches && secondaryMatches;
    }
}
