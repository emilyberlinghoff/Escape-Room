package game.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a character (NPC) in the adventure game.
 *
 * Characters behave similarly to fixed GameObjects but have additional
 * functionality:
 *     They can be talked to, speaking phrases in a predetermined order.
 *     They can be given objects by the player.
 *     They may give items back to the player depending on GiveRules.
 *
 * Characters do NOT move, cannot be picked up, and typically have empty
 * attribute lists. They reside inside a Location just like objects.
 */
public class Character extends GameObject {

    /** Sequential list of phrases this character will say when talked to. */
    private final List<String> dialoguePhrases;

    /**
     * The index of the next phrase to be spoken.
     * Increments each time the player talks to the character.
     */
    private int dialogueIndex;

    /**
     * List of object names or attributes this character wants.
     *
     * For example, a character may want:
     *     "cupOfWater" (specific object)
     *     "thirst-quenching" (attribute)
     */
    private final List<String> wantedItems;

    /**
     * Constructs a new Character.
     *
     * @param name        unique name of the character
     * @param description description shown when examined
     * @param dialoguePhrases list of phrases the character will say
     * @param wantedItems list of objects or attributes the character wants
     */
    public Character(String name, String description, List<String> dialoguePhrases, List<String> wantedItems) {

        // Characters are treated like GameObjects but cannot be picked up.
        super(name, description, new ArrayList<>(), new ArrayList<>(), false);

        this.dialoguePhrases = (dialoguePhrases != null) ? new ArrayList<>(dialoguePhrases) : new ArrayList<>();

        this.wantedItems = (wantedItems != null) ? new ArrayList<>(wantedItems) : new ArrayList<>();

        this.dialogueIndex = 0;
    }


    /**
     * Returns the next thing the character says when the user talks to them.
     *
     * The character speaks phrases sequentially. When all phrases are
     * exhausted, this method returns {@code null}, indicating that the
     * character has nothing more to say.
     *
     * @return the next dialogue phrase, or {@code null} if no more exist
     */
    public String getNextDialogueLine() {
        if (dialogueIndex < dialoguePhrases.size()) {
            String line = dialoguePhrases.get(dialogueIndex);
            dialogueIndex++;
            return line;
        }
        return null; // No more things to say
    }

    /**
     * Checks whether the character has more phrases to say.
     *
     * @return true if dialogue remains, false otherwise
     */
    public boolean hasMoreDialogue() {
        return dialogueIndex < dialoguePhrases.size();
    }

    /**
     * Resets the dialogue so that the character starts from the first line again.
     *
     * <p>This is called when the game restarts.
     */
    public void resetDialogue() {
        dialogueIndex = 0;
    }


    /**
     * Returns an immutable list of the object's or attributes the character wants.
     *
     * @return list of desired item identifiers
     */
    public List<String> getWantedItems() {
        return List.copyOf(wantedItems);
    }

    /**
     * Checks whether the character wants an object with the given name.
     *
     * @param objectName the object's name
     * @return true if the name appears in the wanted items list
     */
    public boolean wantsObjectByName(String objectName) {
        return wantedItems.contains(objectName);
    }

    /**
     * Checks whether the character wants an object with a given attribute.
     *
     * @param attribute the attribute to check
     * @return true if the character wants an object with this attribute
     */
    public boolean wantsObjectByAttribute(String attribute) {
        return wantedItems.contains(attribute);
    }

    /**
     * Resets the character to its initial state.
     *
     * <p>This resets dialogue progress but does NOT modify contained objects,
     * because contained objects are defined at load time and managed by the
     * engine according to game rules.
     */
    public void reset() {
        resetDialogue();
    }
}
