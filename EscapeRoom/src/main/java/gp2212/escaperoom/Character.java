package gp2212.escaperoom;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    /** Dialogue lines this character will speak in order. */
    private final List<String> dialoguePhrases = new ArrayList<>();

    /** Index of next phrase to speak. */
    private int dialogueIndex = 0;

    /**
     * Construct a new character with the given id, name, and description.
     */
    public Character(String id, String name, String description) {
        super(id, name, description, false);
    }

    /**
     * Add a line of dialogue.
     */
    public void addDialogueLine(String line) {
        dialoguePhrases.add(Objects.requireNonNull(line));
    }

    /**
     * Returns the next thing the character says, or null if they’re done talking.
     */
    public String getNextDialogueLine() {
        if (dialogueIndex < dialoguePhrases.size()) {
            return dialoguePhrases.get(dialogueIndex++);
        }
        return null;
    }

    /**
     * Reset dialogue back to the first line.
     */
    public void resetDialogue() {
        dialogueIndex = 0;
    }
}
