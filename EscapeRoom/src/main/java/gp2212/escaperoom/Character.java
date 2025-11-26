package gp2212.escaperoom;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Minimal character (NPC) in the Escape Room game.
 *
 * This is enough for the UI:
 *  - Characters have an id, name, description (via GameObject)
 *  - They can optionally have dialogue lines.
 */
public class Character extends GameObject {

    /** Dialogue lines this character will speak in order. */
    private final List<String> dialoguePhrases = new ArrayList<>();

    /** Index of next phrase to speak. */
    private int dialogueIndex = 0;

    public Character(String id, String name, String description) {
        super(id, name, description);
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
