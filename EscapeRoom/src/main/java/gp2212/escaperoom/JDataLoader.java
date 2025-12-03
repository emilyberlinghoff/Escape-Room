package gp2212.escaperoom;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * JSON-based implementation of {@link DataLoader} using Google Gson.
 * 
 * <p>JDataLoader handles all file I/O operations for the Escape Room game,
 * including loading scenario files and saving/loading game progress. It uses
 * the Gson library for JSON parsing and serialization.</p>
 * 
 * <h2>Supported Operations:</h2>
 * <ul>
 *   <li>Loading game scenarios from JSON files</li>
 *   <li>Loading saved games from JSON files</li>
 *   <li>Saving game state to JSON files</li>
 * </ul>
 * 
 * <h2>JSON Structure for Scenarios:</h2>
 * <pre>
 * {
 *   "startingLocationId": "room1",
 *   "maxTurns": 100,
 *   "objects": [...],
 *   "characters": [...],
 *   "locations": [...],
 *   "playerInventory": [...],
 *   "useRules": [...],
 *   "giveRules": [...]
 * }
 * </pre>
 * 
 * <h2>Dependencies:</h2>
 * <p>This class requires the Google Gson library. Add the following to pom.xml:</p>
 * <pre>
 * &lt;dependency&gt;
 *     &lt;groupId&gt;com.google.code.gson&lt;/groupId&gt;
 *     &lt;artifactId&gt;gson&lt;/artifactId&gt;
 *     &lt;version&gt;2.10.1&lt;/version&gt;
 * &lt;/dependency&gt;
 * </pre>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see DataLoader
 * @see GameData
 * @see GameEngine
 */
public class JDataLoader implements DataLoader {

    /** Gson instance configured for pretty printing. */
    private final Gson gson;

    /**
     * Constructs a new JDataLoader with default Gson configuration.
     */
    public JDataLoader() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }

    /**
     * {@inheritDoc}
     * 
     * <p>Loads a scenario file and creates all game objects, locations,
     * characters, and rules defined in the JSON.</p>
     * 
     * @param scenarioFile path to the JSON scenario file
     * @return a GameData object containing all loaded data
     * @throws FileNotFoundException if the scenario file doesn't exist
     * @throws IllegalStateException if the starting location is not found
     */
    @Override
    public GameData loadScenario(Path scenarioFile) throws Exception {
        if (!Files.exists(scenarioFile)) {
            throw new FileNotFoundException("Scenario file not found: " + scenarioFile);
        }

        String jsonContent = Files.readString(scenarioFile);
        JsonObject root = JsonParser.parseString(jsonContent).getAsJsonObject();

        // Parse basic scenario info
        String startingLocationId = root.get("startingLocationId").getAsString();
        int maxTurns = root.has("maxTurns") ? root.get("maxTurns").getAsInt() : 100;

        // Parse objects
        Map<String, GameObject> objects = parseObjects(root.getAsJsonArray("objects"));

        // Parse characters
        Map<String, Character> characters = parseCharacters(root.getAsJsonArray("characters"));

        // Parse locations
        Map<String, Location> locations = parseLocations(
                root.getAsJsonArray("locations"),
                objects,
                characters
        );

        // Create player
        Location startingLocation = locations.get(startingLocationId);
        if (startingLocation == null) {
            throw new IllegalStateException("Starting location not found: " + startingLocationId);
        }

        Player player = new Player(startingLocation);

        // Add any starting inventory items
        if (root.has("playerInventory")) {
            JsonArray inventoryArray = root.getAsJsonArray("playerInventory");
            for (JsonElement element : inventoryArray) {
                String objectId = element.getAsString();
                GameObject obj = objects.get(objectId);
                if (obj != null) {
                    player.addToInventory(obj);
                }
            }
        }

        // Parse use rules
        List<UseRule> useRules = new ArrayList<>();
        if (root.has("useRules")) {
            useRules = parseUseRules(root.getAsJsonArray("useRules"));
        }

        // Parse give rules
        List<GiveRule> giveRules = new ArrayList<>();
        if (root.has("giveRules")) {
            giveRules = parseGiveRules(root.getAsJsonArray("giveRules"));
        }

        return new GameData(
                locations,
                objects,
                characters,
                player,
                startingLocationId,
                startingLocationId,  // current = starting for new game
                0,                   // turn count starts at 0
                maxTurns,
                false,               // game not over
                null,                // no ending message
                useRules,
                giveRules
        );
    }

    /**
     * {@inheritDoc}
     * 
     * <p>Loads a previously saved game, restoring all state including
     * player position, inventory, turn count, and world modifications.</p>
     * 
     * @param saveFile path to the JSON save file
     * @return a GameData object containing the saved state
     * @throws FileNotFoundException if the save file doesn't exist
     */
    @Override
    public GameData loadSave(Path saveFile) throws Exception {
        if (!Files.exists(saveFile)) {
            throw new FileNotFoundException("Save file not found: " + saveFile);
        }

        String jsonContent = Files.readString(saveFile);
        JsonObject root = JsonParser.parseString(jsonContent).getAsJsonObject();

        // Parse game state
        String currentLocationId = root.get("currentLocationId").getAsString();
        String startingLocationId = root.get("startingLocationId").getAsString();
        int turnCount = root.get("turnCount").getAsInt();
        int maxTurns = root.get("maxTurns").getAsInt();
        boolean gameOver = root.get("gameOver").getAsBoolean();
        String endingMessage = root.has("endingMessage") && !root.get("endingMessage").isJsonNull()
                ? root.get("endingMessage").getAsString()
                : null;

        // Parse objects
        Map<String, GameObject> objects = parseObjects(root.getAsJsonArray("objects"));

        // Parse characters
        Map<String, Character> characters = parseCharacters(root.getAsJsonArray("characters"));

        // Parse locations
        Map<String, Location> locations = parseLocations(
                root.getAsJsonArray("locations"),
                objects,
                characters
        );

        // Parse player
        Location currentLocation = locations.get(currentLocationId);
        Player player = new Player(currentLocation);

        // Restore player inventory
        if (root.has("playerInventory")) {
            JsonArray inventoryArray = root.getAsJsonArray("playerInventory");
            for (JsonElement element : inventoryArray) {
                String objectId = element.getAsString();
                GameObject obj = objects.get(objectId);
                if (obj != null) {
                    player.addToInventory(obj);
                }
            }
        }

        // Parse use rules
        List<UseRule> useRules = new ArrayList<>();
        if (root.has("useRules")) {
            useRules = parseUseRules(root.getAsJsonArray("useRules"));
        }

        // Parse give rules
        List<GiveRule> giveRules = new ArrayList<>();
        if (root.has("giveRules")) {
            giveRules = parseGiveRules(root.getAsJsonArray("giveRules"));
        }

        return new GameData(
                locations,
                objects,
                characters,
                player,
                startingLocationId,
                currentLocationId,
                turnCount,
                maxTurns,
                gameOver,
                endingMessage,
                useRules,
                giveRules
        );
    }

    /**
     * {@inheritDoc}
     * 
     * <p>Saves the current game state to a JSON file. The file can be
     * loaded later with {@link #loadSave(Path)}.</p>
     * 
     * @param data     the game data to save
     * @param saveFile path to write the save file
     */
    @Override
    public void save(GameData data, Path saveFile) throws Exception {
        JsonObject root = new JsonObject();

        // Save game state
        root.addProperty("currentLocationId", data.getCurrentLocationId());
        root.addProperty("startingLocationId", data.getStartingLocationId());
        root.addProperty("turnCount", data.getTurnCount());
        root.addProperty("maxTurns", data.getMaxTurns());
        root.addProperty("gameOver", data.isGameOver());
        if (data.getEndingMessage() != null) {
            root.addProperty("endingMessage", data.getEndingMessage());
        }

        // Save objects
        root.add("objects", serializeObjects(data.getObjects()));

        // Save characters
        root.add("characters", serializeCharacters(data.getCharacters()));

        // Save locations
        root.add("locations", serializeLocations(data.getLocations()));

        // Save player inventory
        JsonArray inventoryArray = new JsonArray();
        for (GameObject obj : data.getPlayer().getInventory()) {
            inventoryArray.add(obj.getId());
        }
        root.add("playerInventory", inventoryArray);

        // Save useRules
        root.add("useRules", serializeUseRules(data.getUseRules()));

        // Save giveRules
        root.add("giveRules", serializeGiveRules(data.getGiveRules()));

        // Write to file
        String json = gson.toJson(root);
        Files.writeString(saveFile, json);
    }

    // -------------------------------------------------------------------------
    // Parsing Helper Methods
    // -------------------------------------------------------------------------

    /**
     * Parses a JSON array of objects into a map.
     * 
     * <p>Handles both simple objects and containers with contained objects.
     * Two-pass parsing ensures contained objects are properly linked.</p>
     * 
     * @param objectsArray the JSON array of object definitions
     * @return map of object ID to GameObject
     */
    private Map<String, GameObject> parseObjects(JsonArray objectsArray) {
        Map<String, GameObject> objects = new HashMap<>();

        if (objectsArray == null) {
            return objects;
        }

        // First pass: Create all objects
        for (JsonElement element : objectsArray) {
            JsonObject objJson = element.getAsJsonObject();

            String id = objJson.get("id").getAsString();
            String name = objJson.get("name").getAsString();
            String description = objJson.get("description").getAsString();
            boolean canBePicked = objJson.has("canBePicked")
                    ? objJson.get("canBePicked").getAsBoolean()
                    : true;

            GameObject item = new GameObject(id, name, description, canBePicked);

            // Parse attributes
            if (objJson.has("attributes")) {
                JsonObject attributesObj = objJson.getAsJsonObject("attributes");
                for (String key : attributesObj.keySet()) {
                    boolean value = attributesObj.get(key).getAsBoolean();
                    item.setAttribute(key, value);
                }
            }

            // Restore examination state
            if (objJson.has("hasBeenExamined") && objJson.get("hasBeenExamined").getAsBoolean()) {
                item.markAsExamined();
            }

            objects.put(id, item);
        }

        // Second pass: Add contained objects
        for (JsonElement element : objectsArray) {
            JsonObject objJson = element.getAsJsonObject();
            String id = objJson.get("id").getAsString();
            GameObject container = objects.get(id);

            if (objJson.has("containedObjects")) {
                JsonArray containedArray = objJson.getAsJsonArray("containedObjects");
                for (JsonElement containedElement : containedArray) {
                    String containedId = containedElement.getAsString();
                    GameObject containedObj = objects.get(containedId);
                    if (containedObj != null) {
                        container.addContainedObject(containedObj);
                    }
                }
            }
        }

        return objects;
    }

    /**
     * Parses a JSON array of characters into a map.
     * 
     * @param charactersArray the JSON array of character definitions
     * @return map of character ID to Character
     */
    private Map<String, Character> parseCharacters(JsonArray charactersArray) {
        Map<String, Character> characters = new HashMap<>();

        if (charactersArray == null) {
            return characters;
        }

        for (JsonElement element : charactersArray) {
            JsonObject charJson = element.getAsJsonObject();

            String id = charJson.get("id").getAsString();
            String name = charJson.get("name").getAsString();
            String description = charJson.get("description").getAsString();

            Character character = new Character(id, name, description);

            // Parse dialogue
            if (charJson.has("dialogue")) {
                JsonArray dialogueArray = charJson.getAsJsonArray("dialogue");
                for (JsonElement line : dialogueArray) {
                    character.addDialogueLine(line.getAsString());
                }
            }

            characters.put(id, character);
        }

        return characters;
    }

    /**
     * Parses a JSON array of locations into a map.
     * 
     * <p>Links objects and characters to their respective locations
     * based on the ID references in the JSON.</p>
     * 
     * @param locationsArray the JSON array of location definitions
     * @param allObjects     map of all parsed objects
     * @param allCharacters  map of all parsed characters
     * @return map of location ID to Location
     */
    private Map<String, Location> parseLocations(
            JsonArray locationsArray,
            Map<String, GameObject> allObjects,
            Map<String, Character> allCharacters) {

        Map<String, Location> locations = new HashMap<>();

        if (locationsArray == null) {
            return locations;
        }

        for (JsonElement element : locationsArray) {
            JsonObject locJson = element.getAsJsonObject();

            String id = locJson.get("id").getAsString();
            String name = locJson.get("name").getAsString();
            String longDescription = locJson.get("longDescription").getAsString();
            boolean endingLocation = locJson.has("endingLocation")
                    ? locJson.get("endingLocation").getAsBoolean()
                    : false;

            // Room image path
            String imagePath = locJson.has("image")
                    ? locJson.get("image").getAsString()
                    : null;

            // Parse objects in this location
            List<GameObject> locationObjects = new ArrayList<>();
            if (locJson.has("objectIds")) {
                JsonArray objectIdsArray = locJson.getAsJsonArray("objectIds");
                for (JsonElement objIdElement : objectIdsArray) {
                    String objectId = objIdElement.getAsString();
                    GameObject obj = allObjects.get(objectId);
                    if (obj != null) {
                        locationObjects.add(obj);
                    }
                }
            }

            // Parse characters in this location
            List<Character> locationCharacters = new ArrayList<>();
            if (locJson.has("characterIds")) {
                JsonArray characterIdsArray = locJson.getAsJsonArray("characterIds");
                for (JsonElement charIdElement : characterIdsArray) {
                    String characterId = charIdElement.getAsString();
                    Character character = allCharacters.get(characterId);
                    if (character != null) {
                        locationCharacters.add(character);
                    }
                }
            }

            // Parse connections
            Map<String, Connection> connections = new HashMap<>();
            if (locJson.has("connections")) {
                JsonArray connectionsArray = locJson.getAsJsonArray("connections");
                for (JsonElement connElement : connectionsArray) {
                    JsonObject connJson = connElement.getAsJsonObject();

                    String direction = connJson.get("direction").getAsString();
                    String targetLocationId = connJson.get("targetLocationId").getAsString();
                    boolean locked = connJson.has("locked")
                            ? connJson.get("locked").getAsBoolean()
                            : false;

                    connections.put(
                            direction.toLowerCase(),
                            new Connection(direction, targetLocationId, locked)
                    );
                }
            }

            Location location = new Location(
                    id,
                    name,
                    longDescription,
                    endingLocation,
                    locationCharacters,
                    locationObjects,
                    connections
            );

            location.setImagePath(imagePath);
            locations.put(id, location);
        }

        return locations;
    }

    /**
     * Parses a JSON array of UseRules.
     * 
     * @param rulesArray the JSON array of rule definitions
     * @return list of UseRule objects
     */
    private List<UseRule> parseUseRules(JsonArray rulesArray) {
        List<UseRule> rules = new ArrayList<>();

        if (rulesArray == null) {
            return rules;
        }

        for (JsonElement element : rulesArray) {
            JsonObject ruleJson = element.getAsJsonObject();

            String primaryObject = ruleJson.has("primaryObject")
                    ? ruleJson.get("primaryObject").getAsString()
                    : null;
            String primaryAttribute = ruleJson.has("primaryAttribute")
                    ? ruleJson.get("primaryAttribute").getAsString()
                    : null;
            String secondaryObject = ruleJson.has("secondaryObject")
                    ? ruleJson.get("secondaryObject").getAsString()
                    : null;
            String secondaryAttribute = ruleJson.has("secondaryAttribute")
                    ? ruleJson.get("secondaryAttribute").getAsString()
                    : null;
            String resultText = ruleJson.get("resultText").getAsString();

            String removesCharacter = ruleJson.has("removesCharacter")
                    ? ruleJson.get("removesCharacter").getAsString()
                    : null;
            boolean deathTrigger = ruleJson.has("deathTrigger")
                    ? ruleJson.get("deathTrigger").getAsBoolean()
                    : false;

            List<String> resultingObjects = new ArrayList<>();
            if (ruleJson.has("resultingObjects")) {
                JsonArray resultArray = ruleJson.getAsJsonArray("resultingObjects");
                for (JsonElement resultElement : resultArray) {
                    resultingObjects.add(resultElement.getAsString());
                }
            }

            UseRule rule = new UseRule(
                    primaryObject, primaryAttribute,
                    secondaryObject, secondaryAttribute,
                    resultText, resultingObjects,
                    removesCharacter, deathTrigger
            );

            rules.add(rule);
        }

        return rules;
    }

    /**
     * Parses a JSON array of GiveRules.
     * 
     * @param rulesArray the JSON array of rule definitions
     * @return list of GiveRule objects
     */
    private List<GiveRule> parseGiveRules(JsonArray rulesArray) {
        List<GiveRule> rules = new ArrayList<>();

        if (rulesArray == null) {
            return rules;
        }

        for (JsonElement element : rulesArray) {
            JsonObject ruleJson = element.getAsJsonObject();

            String characterName = ruleJson.get("characterName").getAsString();
            String requiredObject = ruleJson.has("requiredObject")
                    ? ruleJson.get("requiredObject").getAsString()
                    : null;
            String requiredAttribute = ruleJson.has("requiredAttribute")
                    ? ruleJson.get("requiredAttribute").getAsString()
                    : null;
            String responseText = ruleJson.get("responseText").getAsString();
            boolean endsGame = ruleJson.has("endsGame")
                    ? ruleJson.get("endsGame").getAsBoolean()
                    : false;

            List<String> rewardObjects = new ArrayList<>();
            if (ruleJson.has("rewardObjects")) {
                JsonArray rewardArray = ruleJson.getAsJsonArray("rewardObjects");
                for (JsonElement rewardElement : rewardArray) {
                    rewardObjects.add(rewardElement.getAsString());
                }
            }

            GiveRule rule;
            if (requiredObject != null) {
                rule = new GiveRule(characterName, requiredObject, responseText, rewardObjects, endsGame);
            } else {
                rule = new GiveRule(characterName, requiredAttribute, responseText, rewardObjects, endsGame, true);
            }

            rules.add(rule);
        }

        return rules;
    }

    // -------------------------------------------------------------------------
    // Serialization Helper Methods
    // -------------------------------------------------------------------------

    /**
     * Serializes a map of objects to a JSON array.
     * 
     * @param objects the objects to serialize
     * @return JSON array representation
     */
    private JsonArray serializeObjects(Map<String, GameObject> objects) {
        JsonArray array = new JsonArray();

        for (GameObject obj : objects.values()) {
            if (obj instanceof Character) {
                continue;
            }

            JsonObject objJson = new JsonObject();
            objJson.addProperty("id", obj.getId());
            objJson.addProperty("name", obj.getName());
            objJson.addProperty("description", obj.getDescription());
            objJson.addProperty("canBePicked", obj.canBePickedUp());

            if (!obj.getAttributes().isEmpty()) {
                JsonObject attributesObj = new JsonObject();
                for (Map.Entry<String, Boolean> entry : obj.getAttributes().entrySet()) {
                    attributesObj.addProperty(entry.getKey(), entry.getValue());
                }
                objJson.add("attributes", attributesObj);
            }

            if (!obj.getContainedObjects().isEmpty()) {
                JsonArray containedArray = new JsonArray();
                for (GameObject contained : obj.getContainedObjects()) {
                    containedArray.add(contained.getId());
                }
                objJson.add("containedObjects", containedArray);
            }

            if (obj.hasBeenExamined()) {
                objJson.addProperty("hasBeenExamined", true);
            }

            array.add(objJson);
        }

        return array;
    }

    /**
     * Serializes a map of characters to a JSON array.
     * 
     * @param characters the characters to serialize
     * @return JSON array representation
     */
    private JsonArray serializeCharacters(Map<String, Character> characters) {
        JsonArray array = new JsonArray();

        for (Character character : characters.values()) {
            JsonObject charJson = new JsonObject();
            charJson.addProperty("id", character.getId());
            charJson.addProperty("name", character.getName());
            charJson.addProperty("description", character.getDescription());

            JsonArray dialogueArray = new JsonArray();
            charJson.add("dialogue", dialogueArray);

            array.add(charJson);
        }

        return array;
    }

    /**
     * Serializes a map of locations to a JSON array.
     * 
     * @param locations the locations to serialize
     * @return JSON array representation
     */
    private JsonArray serializeLocations(Map<String, Location> locations) {
        JsonArray array = new JsonArray();

        for (Location location : locations.values()) {
            JsonObject locJson = new JsonObject();
            locJson.addProperty("id", location.getId());
            locJson.addProperty("name", location.getName());
            locJson.addProperty("longDescription", location.getLongDescription());
            locJson.addProperty("endingLocation", location.isEndingLocation());

            if (location.getImagePath() != null) {
                locJson.addProperty("image", location.getImagePath());
            }

            JsonArray objectIdsArray = new JsonArray();
            for (GameObject obj : location.getObjects()) {
                objectIdsArray.add(obj.getId());
            }
            locJson.add("objectIds", objectIdsArray);

            JsonArray characterIdsArray = new JsonArray();
            for (Character character : location.getCharacters()) {
                characterIdsArray.add(character.getId());
            }
            locJson.add("characterIds", characterIdsArray);

            JsonArray connectionsArray = new JsonArray();
            for (Connection conn : location.getConnections().values()) {
                JsonObject connJson = new JsonObject();
                connJson.addProperty("direction", conn.getDirection());
                connJson.addProperty("targetLocationId", conn.getTargetLocationId());
                connJson.addProperty("locked", conn.isLocked());
                connectionsArray.add(connJson);
            }
            locJson.add("connections", connectionsArray);

            array.add(locJson);
        }

        return array;
    }

    /**
     * Serializes a list of UseRules to a JSON array.
     * 
     * @param rules the rules to serialize
     * @return JSON array representation
     */
    private JsonArray serializeUseRules(List<UseRule> rules) {
        JsonArray array = new JsonArray();

        if (rules == null) {
            return array;
        }

        for (UseRule rule : rules) {
            JsonObject ruleJson = new JsonObject();

            if (rule.getPrimaryObjectName() != null) {
                ruleJson.addProperty("primaryObject", rule.getPrimaryObjectName());
            }
            if (rule.getPrimaryAttribute() != null) {
                ruleJson.addProperty("primaryAttribute", rule.getPrimaryAttribute());
            }
            if (rule.getSecondaryObjectName() != null) {
                ruleJson.addProperty("secondaryObject", rule.getSecondaryObjectName());
            }
            if (rule.getSecondaryAttribute() != null) {
                ruleJson.addProperty("secondaryAttribute", rule.getSecondaryAttribute());
            }

            ruleJson.addProperty("resultText", rule.getResultText());

            JsonArray resultingObjects = new JsonArray();
            for (String objId : rule.getResultingObjects()) {
                resultingObjects.add(objId);
            }
            ruleJson.add("resultingObjects", resultingObjects);

            if (rule.getRemovesCharacter() != null) {
                ruleJson.addProperty("removesCharacter", rule.getRemovesCharacter());
            }
            if (rule.isDeathTrigger()) {
                ruleJson.addProperty("deathTrigger", true);
            }

            array.add(ruleJson);
        }

        return array;
    }

    /**
     * Serializes a list of GiveRules to a JSON array.
     * 
     * @param rules the rules to serialize
     * @return JSON array representation
     */
    private JsonArray serializeGiveRules(List<GiveRule> rules) {
        JsonArray array = new JsonArray();

        if (rules == null) {
            return array;
        }

        for (GiveRule rule : rules) {
            JsonObject ruleJson = new JsonObject();

            ruleJson.addProperty("characterName", rule.getCharacterName());

            if (rule.getRequiredObjectName() != null) {
                ruleJson.addProperty("requiredObject", rule.getRequiredObjectName());
            }
            if (rule.getRequiredAttribute() != null) {
                ruleJson.addProperty("requiredAttribute", rule.getRequiredAttribute());
            }

            ruleJson.addProperty("responseText", rule.getResponseText());

            JsonArray rewardObjects = new JsonArray();
            for (String objId : rule.getRewardObjects()) {
                rewardObjects.add(objId);
            }
            ruleJson.add("rewardObjects", rewardObjects);

            ruleJson.addProperty("endsGame", rule.endsGame());

            array.add(ruleJson);
        }

        return array;
    }
}
