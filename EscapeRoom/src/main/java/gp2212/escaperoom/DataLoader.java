package gp2212.escaperoom;

import java.nio.file.Path;

/**
 * Abstraction for loading/saving game data.
 *
 * The real implementation will know how to read your scenario/save files
 * (e.g., JSON or XML) and map them into GameData.
 *
 * For now, this interface just matches what GameEngine and DummyDataLoader expect.
 */
public interface DataLoader {

    /**
     * Load a new game scenario (rooms, objects, characters, etc.) from disk.
     */
    GameData loadScenario(Path scenarioFile) throws Exception;

    /**
     * Load a previously saved game from disk.
     */
    GameData loadSave(Path saveFile) throws Exception;

    /**
     * Save the current game state to disk.
     */
    void save(GameData data, Path saveFile) throws Exception;
}
