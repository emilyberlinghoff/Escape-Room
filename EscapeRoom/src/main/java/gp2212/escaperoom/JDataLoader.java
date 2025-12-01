package gp2212.escaperoom;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * JSON-based implementation of DataLoader using Gson.
 * 
 * This class handles:
 * - Loading game scenarios from JSON files
 * - Loading saved games from JSON files
 * - Saving game state to JSON files
 * 
 * JSON Structure Expected:
 * {
 *   "startingLocationId": "room1",
 *   "maxTurns": 100,
 *   "objects": [...],
 *   "characters": [...],
 *   "locations": [...],
 *   "playerInventory": [...]
 * }
 */
public class JDataLoader implements DataLoader {

    private final Gson gson;

    public JDataLoader() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
    }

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
                null                 // no ending message
        );
    }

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
                endingMessage
        );
    }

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

        // Write to file
        String json = gson.toJson(root);
        Files.writeString(saveFile, json);
    }

    // -------------------------------------------------------------------------
    // Parsing helpers
    // -------------------------------------------------------------------------

    private Map<String, GameObject> parseObjects(JsonArray objectsArray) {
        Map<String, GameObject> objects = new HashMap<>();

        if (objectsArray == null) {
            return objects;
        }

        for (JsonElement element : objectsArray) {
            JsonObject objJson = element.getAsJsonObject();

            String id = objJson.get("id").getAsString();
            String name = objJson.get("name").getAsString();
            String description = objJson.get("description").getAsString();
            boolean canBePicked = objJson.has("canBePicked") 
                    ? objJson.get("canBePicked").getAsBoolean() 
                    : true;

            // Create a simple item (not a Character)
            SimpleItem item = new SimpleItem(id, name, description, canBePicked);

            // Parse attributes
            if (objJson.has("attributes")) {
                JsonObject attributesObj = objJson.getAsJsonObject("attributes");
                for (String key : attributesObj.keySet()) {
                    boolean value = attributesObj.get(key).getAsBoolean();
                    item.setAttribute(key, value);
                }
            }

            objects.put(id, item);
        }

        return objects;
    }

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

            locations.put(id, location);
        }

        return locations;
    }

    // -------------------------------------------------------------------------
    // Serialization helpers
    // -------------------------------------------------------------------------

    private JsonArray serializeObjects(Map<String, GameObject> objects) {
        JsonArray array = new JsonArray();

        for (GameObject obj : objects.values()) {
            // Skip characters (they're serialized separately)
            if (obj instanceof Character) {
                continue;
            }

            JsonObject objJson = new JsonObject();
            objJson.addProperty("id", obj.getId());
            objJson.addProperty("name", obj.getName());
            objJson.addProperty("description", obj.getDescription());
            objJson.addProperty("canBePicked", obj.canBePickedUp());

            // Serialize attributes
            if (!obj.getAttributes().isEmpty()) {
                JsonObject attributesObj = new JsonObject();
                for (Map.Entry<String, Boolean> entry : obj.getAttributes().entrySet()) {
                    attributesObj.addProperty(entry.getKey(), entry.getValue());
                }
                objJson.add("attributes", attributesObj);
            }

            array.add(objJson);
        }

        return array;
    }

    private JsonArray serializeCharacters(Map<String, Character> characters) {
        JsonArray array = new JsonArray();

        for (Character character : characters.values()) {
            JsonObject charJson = new JsonObject();
            charJson.addProperty("id", character.getId());
            charJson.addProperty("name", character.getName());
            charJson.addProperty("description", character.getDescription());

            // Note: We can't easily serialize dialogue state without adding getters
            // For now, we'll serialize an empty dialogue array
            JsonArray dialogueArray = new JsonArray();
            charJson.add("dialogue", dialogueArray);

            array.add(charJson);
        }

        return array;
    }

    private JsonArray serializeLocations(Map<String, Location> locations) {
        JsonArray array = new JsonArray();

        for (Location location : locations.values()) {
            JsonObject locJson = new JsonObject();
            locJson.addProperty("id", location.getId());
            locJson.addProperty("name", location.getName());
            locJson.addProperty("longDescription", location.getLongDescription());
            locJson.addProperty("endingLocation", location.isEndingLocation());

            // Serialize object IDs
            JsonArray objectIdsArray = new JsonArray();
            for (GameObject obj : location.getObjects()) {
                objectIdsArray.add(obj.getId());
            }
            locJson.add("objectIds", objectIdsArray);

            // Serialize character IDs
            JsonArray characterIdsArray = new JsonArray();
            for (Character character : location.getCharacters()) {
                characterIdsArray.add(character.getId());
            }
            locJson.add("characterIds", characterIdsArray);

            // Serialize connections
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
     * Simple concrete implementation of GameObject for regular items.
     * We need this because GameObject is abstract.
     */
    private static class SimpleItem extends GameObject {
        public SimpleItem(String id, String name, String description, boolean canBePicked) {
            super(id, name, description, canBePicked);
        }
    }
}
