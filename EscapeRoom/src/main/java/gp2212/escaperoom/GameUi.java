package gp2212.escaperoom;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.nio.file.Path;

/**
 * JavaFX controller for the main game user interface.
 * 
 * <p>GameUi serves as the bridge between the {@link GameEngine} and the JavaFX
 * view layer. It handles all user input, updates the display, and manages
 * the visual representation of the game state.</p>
 * 
 * <h2>UI Components:</h2>
 * <ul>
 *   <li><strong>Location Display:</strong> Shows current room name and description</li>
 *   <li><strong>Command Input:</strong> Text field for player commands</li>
 *   <li><strong>Code Input:</strong> Text field for numeric puzzle codes</li>
 *   <li><strong>Inventory List:</strong> Shows items the player is carrying</li>
 *   <li><strong>Characters List:</strong> Shows NPCs in the current location</li>
 *   <li><strong>Log Area:</strong> Displays command history and responses</li>
 *   <li><strong>Room Image:</strong> Visual representation of current location</li>
 *   <li><strong>Object Images:</strong> Individual images for room objects</li>
 * </ul>
 * 
 * <h2>FXML Binding:</h2>
 * <p>This controller is bound to game-view.fxml. All fields annotated with
 * {@code @FXML} are automatically injected by the JavaFX loader.</p>
 * 
 * <h2>Design Pattern:</h2>
 * <p>GameUi follows the MVC pattern where it acts as the Controller,
 * GameEngine is the Model, and the FXML file defines the View.</p>
 * 
 * @author Emily Berlinghoff
 * @author Zachary Alexander Hettich
 * @author Ilia Mehdizadeh-Hakak
 * @author Tamanna Nair
 * @author Melvin Clemens Roger
 * @version 1.0
 * @since 2025
 * @see GameEngine
 * @see HelloApplication
 */
public class GameUi {

    /** Label displaying the current location name. */
    @FXML private Label locationNameLabel;
    
    /** Text area showing the location description. */
    @FXML private TextArea locationDescriptionArea;
    
    /** Text area for command history and responses. */
    @FXML private TextArea logArea;
    
    /** List view showing player inventory. */
    @FXML private ListView<String> inventoryList;
    
    /** List view showing characters in the room. */
    @FXML private ListView<String> charactersList;
    
    /** Text field for entering puzzle codes. */
    @FXML private TextField codeField;
    
    /** Text field for entering commands. */
    @FXML private TextField commandField;
    
    /** Image view for the room background. */
    @FXML private ImageView roomImageView;

    // Room 1 object images
    /** Image view for the table. */
    @FXML private ImageView tableImageView;
    /** Image view for the bowl. */
    @FXML private ImageView bowlImageView;
    /** Image view for the picture frame. */
    @FXML private ImageView frameImageView;
    /** Image view for the stool. */
    @FXML private ImageView stoolImageView;
    /** Image view for the door. */
    @FXML private ImageView doorImageView;
    /** Image view for the prisoner character. */
    @FXML private ImageView prisonerImageView;

    // Room 2 object images
    /** Image view for the chamber door. */
    @FXML private ImageView chamberDoorImageView;
    /** Image view for the chest. */
    @FXML private ImageView chestImageView;
    /** Image view for the vine. */
    @FXML private ImageView vineImageView;
    /** Image view for the stick. */
    @FXML private ImageView stickImageView;
    /** Image view for the knife. */
    @FXML private ImageView knifeImageView;
    /** Image view for the wizard character. */
    @FXML private ImageView wizardImageView;
    /** Image view for the display case. */
    @FXML private ImageView displayCaseImageView;
    /** Image view for the pedestal. */
    @FXML private ImageView pedestalImageView;
    /** Image view for the mirror shard. */
    @FXML private ImageView mirrorShardImageView;

    /** Reference to the game engine. */
    private GameEngine gameEngine;

    /**
     * Initializes the controller with a game engine.
     * 
     * <p>This method must be called after the FXML has been loaded and
     * before the game can be played. It links the UI to the game logic
     * and performs an initial refresh of all displays.</p>
     * 
     * @param gameEngine the game engine to use
     */
    @FXML
    public void init(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        refreshAll();
    }

    // ============================================================
    // Command Execution Helpers
    // ============================================================

    /**
     * Executes a command string and updates the UI.
     * 
     * <p>This method:</p>
     * <ol>
     *   <li>Logs the command to the display</li>
     *   <li>Passes the command to the game engine</li>
     *   <li>Logs the response</li>
     *   <li>Refreshes all UI elements</li>
     *   <li>Checks for game over condition</li>
     * </ol>
     * 
     * @param command the command string to execute
     */
    private void execute(String command) {
        if (command.trim().isEmpty()) return;
        appendLog("> " + command);

        CommandResult result = gameEngine.handlePlayerInput(command);
        appendLog(result.getMessage());
        refreshAll();

        if (gameEngine.isGameOver()) {
            appendLog("*** Game Over ***");
            appendLog(gameEngine.getEndingMessage());
        }
    }

    /**
     * Gets the text from the command input field.
     * 
     * @return the trimmed input text
     */
    @FXML
    private String getInput() {
        return commandField.getText().trim();
    }

    // ============================================================
    // Action Button Handlers
    // ============================================================

    /**
     * Handles the Examine button click.
     * 
     * <p>If input is provided, examines that target. Otherwise,
     * examines the current room.</p>
     */
    @FXML
    private void onExamine() {
        String noun = getInput();
        if (!noun.isEmpty()) {
            execute("examine " + noun);
        } else {
            execute("examine");
        }
        commandField.clear();
    }

    /**
     * Handles the Pick Up button click.
     */
    @FXML
    private void onPickUp() {
        String noun = getInput();
        if (!noun.isEmpty()) {
            execute("pick up " + noun);
        } else {
            execute("pick up");
        }
        commandField.clear();
    }

    /**
     * Handles the Drop button click.
     */
    @FXML
    private void onDrop() {
        String noun = getInput();
        if (!noun.isEmpty()) {
            execute("drop " + noun);
        } else {
            execute("drop");
        }
        commandField.clear();
    }

    /**
     * Handles the Use button click.
     */
    @FXML
    private void onUse() {
        String noun = getInput();
        if (!noun.isEmpty()) {
            execute("use " + noun);
        } else {
            execute("use");
        }
        commandField.clear();
    }

    /**
     * Handles the Talk button click.
     */
    @FXML
    private void onTalk() {
        String noun = getInput();
        if (!noun.isEmpty()) {
            execute("talk " + noun);
        } else {
            execute("talk");
        }
        commandField.clear();
    }

    /**
     * Handles the Give button click.
     * 
     * <p>Expects input in the format "item to character".</p>
     */
    @FXML
    private void onGive() {
        String raw = getInput();
        if (!raw.isEmpty()) {
            execute("give " + raw);
        } else {
            execute("give");
        }
        commandField.clear();
    }

    /**
     * Handles the Go button click.
     */
    @FXML
    private void onGo() {
        String direction = getInput();
        if (!direction.isEmpty()) {
            execute("go " + direction);
        } else {
            execute("go");
        }
        commandField.clear();
    }

    // ============================================================
    // Code Entry Handler
    // ============================================================

    /**
     * Handles code entry for puzzle mechanisms.
     * 
     * <p>Reads the code from the code input field and passes it
     * to the game engine for validation.</p>
     */
    @FXML
    private void onEnterCode() {
        String code = codeField.getText().trim();
        if (code.isEmpty()) return;

        appendLog("> entered code: " + code);
        CommandResult result = gameEngine.handleCodeEntry(code);
        appendLog(result.getMessage());

        refreshAll();
        codeField.clear();

        if (gameEngine.isGameOver()) {
            appendLog("*** Game Over ***");
            appendLog(gameEngine.getEndingMessage());
        }
    }

    // ============================================================
    // Save Functions
    // ============================================================

    /**
     * Handles the Save Game menu action.
     * 
     * <p>Opens a file chooser dialog and saves the game to the
     * selected location.</p>
     */
    @FXML
    private void onSaveGame() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Game");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Save Files", "*.save")
        );
        File file = chooser.showSaveDialog(getWindow());
        if (file == null) return;

        try {
            Path savePath = file.toPath();
            gameEngine.saveGame(savePath);
            appendLog("Game saved to " + savePath.getFileName());
        } catch (GameException e) {
            showError("Could not save game", e.getMessage());
        }
    }

    /**
     * Handles the Save and Exit menu action.
     * 
     * <p>Saves the game and then closes the application window.</p>
     */
    @FXML
    private void onSaveExit() {
        onSaveGame();
        Window window = locationNameLabel.getScene().getWindow();
        if (window instanceof Stage stage) {
            stage.close();
        }
    }

    // ============================================================
    // UI Refresh Methods
    // ============================================================

    /**
     * Refreshes all UI elements to reflect current game state.
     * 
     * <p>Updates:</p>
     * <ul>
     *   <li>Location name and description</li>
     *   <li>Room background image</li>
     *   <li>Object visibility based on room contents</li>
     *   <li>Inventory list</li>
     *   <li>Characters list</li>
     * </ul>
     */
    private void refreshAll() {
        if (gameEngine == null || gameEngine.getCurrentLocation() == null) {
            locationNameLabel.setText("(no location)");
            locationDescriptionArea.clear();
            inventoryList.getItems().clear();
            charactersList.getItems().clear();
            return;
        }

        Location loc = gameEngine.getCurrentLocation();
        locationNameLabel.setText(loc.getName());
        locationDescriptionArea.setText(loc.getCurrentDescription());

        // Update room image
        if (roomImageView != null) {
            String imgPath = loc.getImagePath();

            if (imgPath != null && !imgPath.isEmpty()) {
                try {
                    Image img = new Image(getClass().getResourceAsStream(imgPath));
                    roomImageView.setImage(img);
                } catch (Exception e) {
                    roomImageView.setImage(null);
                    appendLog("Could not load image for location: " + imgPath);
                }
            } else {
                roomImageView.setImage(null);
            }
        }

        // Update object visibility for Room 1
        updateObjectVisibility(tableImageView, loc, "Wooden Table");
        updateObjectVisibility(bowlImageView, loc, "Red Bowl");
        updateObjectVisibility(frameImageView, loc, "Gold Picture Frame");
        updateObjectVisibility(stoolImageView, loc, "Three-Legged Stool");
        updateObjectVisibility(doorImageView, loc, "Locked Iron Door");
        updateCharacterVisibility(prisonerImageView, loc, "Old Prisoner");

        // Update object visibility for Room 2
        updateObjectVisibility(vineImageView, loc, "Thick Vine");
        updateObjectVisibility(chestImageView, loc, "Locked Iron Chest");
        updateObjectVisibility(stickImageView, loc, "Wooden Stick");
        updateObjectVisibility(knifeImageView, loc, "Rusty Knife");
        updateObjectVisibility(chamberDoorImageView, loc, "Sealed Chamber Door");
        updateCharacterVisibility(wizardImageView, loc, "Mysterious Wizard");

        // Update object visibility for Room 3
        updateObjectVisibility(displayCaseImageView, loc, "Glass Display Case");
        updateObjectVisibility(pedestalImageView, loc, "Marble Pedestal");
        updateObjectVisibility(mirrorShardImageView, loc, "Mirror Shard");

        // Update inventory list
        inventoryList.getItems().clear();
        for (GameObject obj : gameEngine.getPlayer().getInventory()) {
            inventoryList.getItems().add(obj.getName());
        }

        // Update characters list
        charactersList.getItems().clear();
        for (Character c : loc.getCharacters()) {
            if (!c.equals(gameEngine.getPlayer())) {
                charactersList.getItems().add(c.getName());
            }
        }
    }

    /**
     * Updates the visibility of an object image based on location contents.
     * 
     * @param imageView  the image view to update
     * @param loc        the current location
     * @param objectName the name of the object to check for
     */
    private void updateObjectVisibility(ImageView imageView, Location loc, String objectName) {
        if (imageView != null) {
            boolean hasObject = (loc.getObjectByName(objectName) != null);
            imageView.setVisible(hasObject);
            imageView.setManaged(hasObject);
        }
    }

    /**
     * Updates the visibility of a character image based on location contents.
     * 
     * @param imageView     the image view to update
     * @param loc           the current location
     * @param characterName the name of the character to check for
     */
    private void updateCharacterVisibility(ImageView imageView, Location loc, String characterName) {
        if (imageView != null) {
            boolean hasCharacter = (loc.getCharacterByName(characterName) != null);
            imageView.setVisible(hasCharacter);
            imageView.setManaged(hasCharacter);
        }
    }

    // ============================================================
    // Utility Methods
    // ============================================================

    /**
     * Appends text to the log area.
     * 
     * @param text the text to append
     */
    private void appendLog(String text) {
        if (logArea.getText().isEmpty()) {
            logArea.setText(text);
        } else {
            logArea.appendText("\n" + text);
        }
    }

    /**
     * Shows an error dialog.
     * 
     * @param title   the dialog title
     * @param message the error message
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Gets the current window.
     * 
     * @return the window containing this UI
     */
    private Window getWindow() {
        return locationNameLabel.getScene().getWindow();
    }
}