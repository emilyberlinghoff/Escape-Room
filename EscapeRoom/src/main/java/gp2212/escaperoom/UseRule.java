package gp2212.escaperoom;

import java.util.Collections;
import java.util.List;

/**
 * Represents a rule defining how an object behaves when used.
 *
 * A use rule defines:
 * - The primary object or attribute being used
 * - The secondary object or attribute being used with it (may be null)
 * - The descriptive text displayed when the use action succeeds
 * - The list of resulting objects created by this action
 *
 * According to the project specification:
 * - The use command can involve one object or two objects
 * - Either object may be matched by name or by attribute
 * - When a use rule is triggered, the used objects are removed from the
 *   inventory or location, and the resulting objects are added either to
 *   the location or the inventory depending on where the original objects were
 *
 * UseRule only stores rule data and matching logic. The GameEngine is
 * responsible for performing the actual item removal and creation.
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
     * @param resultText the description shown when the action succeeds
     * @param resultingObjects objects produced by this use action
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
     * @param primaryAttribute the required attribute
     * @param resultText the description shown when the action succeeds
     * @param resultingObjects objects produced by this use action
     * @param attributeRuleFlag dummy flag so the constructor is distinguishable
     */
    public UseRule(String primaryAttribute, String resultText, List<String> resultingObjects, boolean attributeRuleFlag) {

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
     * @param primaryObjectName first required object name
     * @param secondaryObjectName second required object name
     * @param resultText text shown upon successful use
     * @param resultingObjects list of objects created after use
     */
    public UseRule(String primaryObjectName, String secondaryObjectName, String resultText, List<String> resultingObjects) {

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
     * @param primaryAttribute required attribute on the first object
     * @param secondaryObjectName required second object name
     * @param resultText descriptive text
     * @param resultingObjects new objects created
     * @param attributeRuleFlag dummy flag to distinguish constructor
     */
    public UseRule(String primaryAttribute, String secondaryObjectName, String resultText, List<String> resultingObjects, int attributeRuleFlag) {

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
     * @param primaryAttribute required attribute on the first object
     * @param secondaryAttribute required attribute on the second object
     * @param resultText descriptive text
     * @param resultingObjects new objects created
     * @param attributeRuleFlag1 dummy flag to distinguish constructor
     */
    public UseRule(String primaryAttribute, String secondaryAttribute, String resultText, List<String> resultingObjects, boolean attributeRuleFlag1, boolean attributeRuleFlag2) {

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
     * @param primaryObjectName first required object name (or null)
     * @param primaryAttribute first required attribute (or null)
     * @param secondaryObjectName second required object name (or null)
     * @param secondaryAttribute second required attribute (or null)
     * @param resultText text shown upon successful use
     * @param resultingObjects list of objects created after use
     * @param removesCharacter ID of character to remove (or null)
     * @param deathTrigger whether this rule kills the player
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

    /** Returns the required primary object name, or null if attribute-based. */
    public String getPrimaryObjectName() {
        return primaryObjectName;
    }

    /** Returns the required primary attribute, or null if name-based. */
    public String getPrimaryAttribute() {
        return primaryAttribute;
    }

    /** Returns the required secondary object name, or null if single-object or attribute-based. */
    public String getSecondaryObjectName() {
        return secondaryObjectName;
    }

    /** Returns the required secondary attribute, or null if name-based. */
    public String getSecondaryAttribute() {
        return secondaryAttribute;
    }

    /** Returns the text describing what happens when the rule triggers. */
    public String getResultText() {
        return resultText;
    }

    /** Returns an immutable list of object names produced by this rule. */
    public List<String> getResultingObjects() {
        return resultingObjects;
    }

    /** Returns the ID of the character to remove, or null if none. */
    public String getRemovesCharacter() {
        return removesCharacter;
    }

    /** Returns true if this rule triggers player death. */
    public boolean isDeathTrigger() {
        return deathTrigger;
    }

    /**
     * Determines whether this rule matches a single-object use.
     * This matches only when secondary requirements are null.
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
     * @param first the first object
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
