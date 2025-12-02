package gp2212.escaperoom;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.nio.file.Path;

/**
 * JavaFX UI controller for the Escape Room game.
 *
 * Connects the FXML widgets to the GameEngine.
 */
public class GameUi {

    @FXML private Label locationNameLabel;
    @FXML private TextArea locationDescriptionArea;
    @FXML private TextArea logArea;
    @FXML private ListView<String> inventoryList;
    @FXML private ListView<String> charactersList; // can be hidden in FXML
    @FXML private TextField codeField;             // can be hidden in FXML
    @FXML private TextField commandField;

    @FXML private ImageView roomImageView;
    @FXML private ImageView tableImageView;
    @FXML private ImageView bowlImageView;
    @FXML private ImageView frameImageView;
    @FXML private ImageView stoolImageView;

    private GameEngine gameEngine;

    @FXML
    private void initialize() {
        appendLog("Welcome to the Escape Room! Load or start a new game to begin.");

        // Make sure background doesn't swallow events
        if (roomImageView != null) {
            roomImageView.setMouseTransparent(true);
        }

        // Wire object clicks
        if (bowlImageView != null) {
            bowlImageView.setOnMouseClicked(e -> onBowlClicked());
        }
        if (tableImageView != null) {
            tableImageView.setOnMouseClicked(e -> onTableClicked());
        }
        if (frameImageView != null) {
            frameImageView.setOnMouseClicked(e -> onFrameClicked());
        }
        if (stoolImageView != null) {
            stoolImageView.setOnMouseClicked(e -> onStoolClicked());
        }
    }

    public void setGameEngine(GameEngine engine) {
        this.gameEngine = engine;
        refreshAll();
    }

    public void init(GameEngine engine) {
        setGameEngine(engine);
    }

    // -------------------------------------------------------------------------
    // File / save actions
    // -------------------------------------------------------------------------

    @FXML
    private void onLoadGame() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Load Saved Game");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Save Files", "*.save", "*.json")
        );
        File file = chooser.showOpenDialog(getWindow());
        if (file == null) return;

        try {
            gameEngine.loadGame(file.toPath());
            appendLog("Loaded saved game from " + file.getName());
            refreshAll();
        } catch (GameException e) {
            showError("Could not load game", e.getMessage());
        }
    }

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

    @FXML
    private void onSaveExit() {
        onSaveGame();
        Window window = locationNameLabel.getScene().getWindow();
        if (window instanceof Stage stage) {
            stage.close();
        }
    }

    // -------------------------------------------------------------------------
    // Command & code handling
    // -------------------------------------------------------------------------

    @FXML
    private void onExecuteCommand() {
        String text = commandField.getText().trim();
        if (text.isEmpty()) return;

        appendLog("> " + text);
        runEngineCommand(text);
        commandField.clear();
    }

    private void runEngineCommand(String text) {
        if (gameEngine == null) {
            appendLog("Start a new game first.");
            return;
        }
        CommandResult result = gameEngine.handlePlayerInput(text);
        appendLog(result.getMessage());
        refreshAll();
        if (gameEngine.isGameOver()) {
            appendLog("*** Game Over ***");
            appendLog(gameEngine.getEndingMessage());
        }
    }

    @FXML
    private void onEnterCode() {
        if (gameEngine == null) {
            appendLog("Start a new game first.");
            return;
        }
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

    // -------------------------------------------------------------------------
    // Bottom buttons: PREFILL ONLY, do NOT execute
    // -------------------------------------------------------------------------

    @FXML
    private void onLook() {
        commandField.setText("look ");
        commandField.requestFocus();
        commandField.positionCaret(commandField.getText().length());
    }

    @FXML
    private void onUse() {
        String selected = inventoryList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            commandField.setText("use " + selected);
        } else {
            commandField.setText("use ");
        }
        commandField.requestFocus();
        commandField.positionCaret(commandField.getText().length());
    }

    @FXML
    private void onPickUp() {
        commandField.setText("pick up ");
        commandField.requestFocus();
        commandField.positionCaret(commandField.getText().length());
    }

    @FXML
    private void onDrop() {
        String selected = inventoryList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            commandField.setText("drop " + selected);
        } else {
            commandField.setText("drop ");
        }
        commandField.requestFocus();
        commandField.positionCaret(commandField.getText().length());
    }

    @FXML
    private void onExamine() {
        commandField.setText("examine ");
        commandField.requestFocus();
        commandField.positionCaret(commandField.getText().length());
    }

    @FXML
    private void onTalk() {
        String selected = charactersList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            commandField.setText("talk " + selected);
        } else {
            commandField.setText("talk ");
        }
        commandField.requestFocus();
        commandField.positionCaret(commandField.getText().length());
    }

    @FXML
    private void onGive() {
        String item = inventoryList.getSelectionModel().getSelectedItem();
        String target = charactersList.getSelectionModel().getSelectedItem();

        if (item != null && target != null) {
            commandField.setText("give " + item + " to " + target);
        } else if (item != null) {
            commandField.setText("give " + item + " to ");
        } else {
            commandField.setText("give ");
        }
        commandField.requestFocus();
        commandField.positionCaret(commandField.getText().length());
    }

    @FXML
    private void onGoDirection() {
        commandField.setText("go ");
        commandField.requestFocus();
        commandField.positionCaret(commandField.getText().length());
    }

    // -------------------------------------------------------------------------
    // Clickable room objects
    // -------------------------------------------------------------------------

    @FXML
    private void onBowlClicked() {
        appendLog("> pick up bowl");
        runEngineCommand("pick up bowl");
    }

    @FXML
    private void onTableClicked() {
        appendLog("It's a plain wooden table. The bowl was sitting on it.");
    }

    @FXML
    private void onFrameClicked() {
        appendLog("The golden frame hangs slightly crooked. The inside is empty... for now.");
    }

    @FXML
    private void onStoolClicked() {
        appendLog("A wobbly three-legged stool. It doesn't look safe to sit on.");
    }

    // -------------------------------------------------------------------------
    // Refresh / rendering helpers
    // -------------------------------------------------------------------------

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
        locationDescriptionArea.setText(loc.getLongDescription());

        inventoryList.getItems().clear();
        if (gameEngine.getPlayer() != null) {
            for (GameObject obj : gameEngine.getPlayer().getInventory()) {
                inventoryList.getItems().add(obj.getName());
            }
        }

        charactersList.getItems().clear();
        for (Character c : loc.getCharacters()) {
            if (!c.equals(gameEngine.getPlayer())) {
                charactersList.getItems().add(c.getName());
            }
        }
    }

    private void appendLog(String text) {
        if (logArea.getText().isEmpty()) {
            logArea.setText(text);
        } else {
            logArea.appendText("\n" + text);
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private Window getWindow() {
        return locationNameLabel.getScene().getWindow();
    }
}
