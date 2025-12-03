package gp2212.escaperoom;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a non-player character (NPC) in the adventure game.
 * 
 * <p>Characters are interactive entities that the player can engage with
 * through dialogue and item exchanges. Unlike regular GameObjects, characters
 * have additional functionality for conversation and receiving items from
 * the player.</p>
 * 
 * <h2>Character Capabilities:</h2>
 * <ul>
 *   <li><strong>Dialogue System:</strong> Characters speak phrases in a predetermined
 *       order when talked to by the player</li>
 *   <li><strong>Item Reception:</strong> Characters can receive objects from the player
 *       and provide rewards based on GiveRules</li>
 *   <li><strong>Fixed Position:</strong> Characters do not move between locations</li>
 * </ul>
 * 
 * <h2>Dialogue Mechanics:</h2>
 * <p>Each character maintains a list of dialogue phrases that are delivered
 * sequentially when the player uses the talk command. Once all phrases have
 * been spoken, the character indicates they have nothing more to say.</p>
 * 
 * <h2>Inheritance:</h2>
 * <p>Character extends {@link GameObject} but is always non-pickable and
 * typically has no attributes. Characters reside in Locations alongside
 * regular objects.</p>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see GameObject
 * @see Location
 * @see TalkCommand
 * @see GiveCommand
 * @see GiveRule
 */
public class Character extends GameObject {

    /** 
     * Dialogue lines this character will speak in order.
     * Each line is delivered sequentially when the player talks to this character.
     */
    private final List<String> dialoguePhrases = new ArrayList<>();

    /** 
     * Index of the next phrase to speak.
     * Increments each time {@link #getNextDialogueLine()} is called.
     */
    private int dialogueIndex = 0;

    /**
     * Constructs a new character with the specified properties.
     * 
     * <p>Characters are always created as non-pickable objects since
     * they represent NPCs that cannot be added to the player's inventory.</p>
     * 
     * @param id          unique identifier for this character
     * @param name        display name shown to the player
     * @param description description shown when examining the character
     * @throws NullPointerException if any parameter is null
     */
    public Character(String id, String name, String description) {
        super(id, name, description, false);
    }

    /**
     * Adds a line of dialogue to this character's dialogue sequence.
     * 
     * <p>Dialogue lines are delivered in the order they are added when
     * the player talks to this character. Multiple lines can be added
     * to create a conversation progression.</p>
     * 
     * @param line the dialogue line to add; must not be null
     * @throws NullPointerException if line is null
     */
    public void addDialogueLine(String line) {
        dialoguePhrases.add(Objects.requireNonNull(line));
    }

    /**
     * Returns the next dialogue line from this character.
     * 
     * <p>Each call advances the dialogue index, so subsequent calls
     * return different lines until all dialogue is exhausted. Once
     * all lines have been delivered, this method returns null.</p>
     * 
     * <p>Example dialogue progression:</p>
     * <pre>
     *     character.getNextDialogueLine(); // "Hello, traveler!"
     *     character.getNextDialogueLine(); // "I have a quest for you."
     *     character.getNextDialogueLine(); // "Will you help me?"
     *     character.getNextDialogueLine(); // null (no more dialogue)
     * </pre>
     * 
     * @return the next dialogue line, or {@code null} if the character
     *         has no more dialogue to deliver
     */
    public String getNextDialogueLine() {
        if (dialogueIndex < dialoguePhrases.size()) {
            return dialoguePhrases.get(dialogueIndex++);
        }
        return null;
    }

    /**
     * Resets the dialogue back to the first line.
     * 
     * <p>After calling this method, the next call to 
     * {@link #getNextDialogueLine()} will return the first
     * dialogue line again. This can be used to allow the player
     * to re-read important information.</p>
     */
    public void resetDialogue() {
        dialogueIndex = 0;
    }
}