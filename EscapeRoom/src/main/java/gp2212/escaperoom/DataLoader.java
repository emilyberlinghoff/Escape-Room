package gp2212.escaperoom;

import java.nio.file.Path;

/**
 * Interface for loading and saving game data.
 * 
 * <p>DataLoader provides an abstraction for game data persistence, allowing
 * different implementations for various file formats (JSON, XML, etc.).
 * This separation enables the game engine to remain format-agnostic.</p>
 * 
 * <h2>Implementation:</h2>
 * <p>The primary implementation is {@link JDataLoader} which handles JSON
 * files using the Gson library. Additional implementations could support
 * XML, binary formats, or database storage.</p>
 * 
 * <h2>File Types:</h2>
 * <ul>
 *   <li><strong>Scenario Files:</strong> Define a new game world (rooms, objects, rules)</li>
 *   <li><strong>Save Files:</strong> Store game state including player progress</li>
 * </ul>
 * 
 * <h2>Usage Example:</h2>
 * <pre>
 *     DataLoader loader = new JDataLoader();
 *     
 *     // Start a new game
 *     GameData data = loader.loadScenario(Path.of("scenario.json"));
 *     
 *     // Save progress
 *     loader.save(data, Path.of("save.json"));
 *     
 *     // Resume later
 *     GameData savedData = loader.loadSave(Path.of("save.json"));
 * </pre>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see JDataLoader
 * @see GameData
 * @see GameEngine
 */
public interface DataLoader {

    /**
     * Loads a new game scenario from a file.
     * 
     * <p>Scenario files define the complete game world including:</p>
     * <ul>
     *   <li>Locations with descriptions and connections</li>
     *   <li>Objects with attributes and containment</li>
     *   <li>Characters with dialogue</li>
     *   <li>UseRules and GiveRules for puzzle mechanics</li>
     *   <li>Starting location and turn limit</li>
     * </ul>
     * 
     * @param scenarioFile path to the scenario file
     * @return a GameData object with the loaded scenario
     * @throws Exception if the file cannot be read or parsed
     */
    GameData loadScenario(Path scenarioFile) throws Exception;

    /**
     * Loads a previously saved game from a file.
     * 
     * <p>Save files include all scenario data plus:</p>
     * <ul>
     *   <li>Current player location</li>
     *   <li>Player inventory contents</li>
     *   <li>Current turn count</li>
     *   <li>Modified game state (unlocked doors, picked up items, etc.)</li>
     * </ul>
     * 
     * @param saveFile path to the save file
     * @return a GameData object with the loaded game state
     * @throws Exception if the file cannot be read or parsed
     */
    GameData loadSave(Path saveFile) throws Exception;

    /**
     * Saves the current game state to a file.
     * 
     * <p>The save file will contain a complete snapshot of the game,
     * allowing the player to resume exactly where they left off.</p>
     * 
     * @param data     the game data to save
     * @param saveFile path to write the save file
     * @throws Exception if the file cannot be written
     */
    void save(GameData data, Path saveFile) throws Exception;
}
