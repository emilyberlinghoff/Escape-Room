package gp2212.escaperoom;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.nio.file.Path;
import javafx.scene.control.TextField;

/**
 * JavaFX UI controller for the Escape Room game.
 *
 * Responsibilities:
 *  - Connects buttons, text fields, and lists to the GameEngine.
 *  - Renders current location, inventory, and characters.
 *  - Sends player commands to the engine and prints results in the log.
 */
public class GameUi {

    @FXML private Label locationNameLabel;
    @FXML private TextArea locationDescriptionArea;
    @FXML private TextArea logArea;
    @FXML private ListView<String> inventoryList;
    @FXML private ListView<String> charactersList;
    @FXML private TextField codeField;
    @FXML private TextField commandField;

    private GameEngine gameEngine;

    @FXML
    private void initialize() {
        appendLog("Welcome to Escape Room! Start a new game or load a save.");

        // TODO: Replace DummyDataLoader with your real DataLoader implementation.
        // For now, this is just to show where the engine is created.
        this.gameEngine = new GameEngine(new DummyDataLoader());
    }

    // -------------------------------------------------------------------------
    // Menu / top-bar actions
    // -------------------------------------------------------------------------

    @FXML
    private void onNewGame() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Open Scenario File");
        chooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Scenario Files", "*.json", "*.xml"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        File file = chooser.showOpenDialog(getWindow());
        if (file == null) {
            return;
        }

        try {
            gameEngine.startNewGame(Path.of(file.toURI()));
            refreshAll();
            appendLog("New game started from: " + file.getName());
        } catch (GameException e) {
            showError("Could not start game", e.getMessage());
        }
    }

    @FXML
    private void onLoadGame() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Load Saved Game");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Save Files", "*.save", "*.*")
        );

        File file = chooser.showOpenDialog(getWindow());
        if (file == null) {
            return;
        }

        try {
            gameEngine.loadGame(Path.of(file.toURI()));
            refreshAll();
            appendLog("Loaded saved game: " + file.getName());
        } catch (GameException e) {
            showError("Could not load game", e.getMessage());
        }
    }

    @FXML
    private void onSaveGame() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Game");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Save Files", "*.save", "*.*")
        );

        File file = chooser.showSaveDialog(getWindow());
        if (file == null) {
            return;
        }

        try {
            gameEngine.saveGame(Path.of(file.toURI()));
            appendLog("Game saved to: " + file.getName());
        } catch (GameException e) {
            showError("Could not save game", e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Command handling
    // -------------------------------------------------------------------------

    @FXML
    private void onExecuteCommand() {
        String text = commandField.getText().trim();
        if (text.isEmpty()) {
            return;
        }

        appendLog("> " + text);

        // For now this uses the raw-input helper.
        // Later you can have a CommandParser that returns a Command.
        CommandResult result = gameEngine.handlePlayerInput(text);
        appendLog(result.getMessage());

        refreshAll();
        commandField.clear();

        if (gameEngine.isGameOver()) {
            appendLog("*** Game Over ***");
            appendLog(gameEngine.getEndingMessage());
        }
    }

    @FXML
    private void onLook() {
        commandField.setText("look");
        onExecuteCommand();
    }

    @FXML
    private void onUse() {
        String selected = inventoryList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            commandField.setText("use " + selected);
        } else {
            commandField.setText("use ");
            commandField.positionCaret(commandField.getText().length());
        }
        commandField.requestFocus();
    }

    @FXML
    private void onTalk() {
        String selected = charactersList.getSelectionModel().getSelectedItem();
        if (selected != null) {
            commandField.setText("talk " + selected);
        } else {
            commandField.setText("talk ");
            commandField.positionCaret(commandField.getText().length());
        }
        commandField.requestFocus();
    }

    @FXML
    private void onHelp() {
        appendLog("Try commands like: 'look', 'go north', 'take key', 'use key on door', 'talk guard'.");
    }

    // -------------------------------------------------------------------------
    // Rendering helpers
    // -------------------------------------------------------------------------

    private void refreshAll() {
        if (gameEngine.getCurrentLocation() == null) {
            locationNameLabel.setText("(no location)");
            locationDescriptionArea.clear();
            inventoryList.getItems().clear();
            charactersList.getItems().clear();
            return;
        }

        // TODO: implement these in your model:
        //   - Location.getName()
        //   - Location.getLongDescription()
        //   - Player.getInventory()
        //   - Location.getCharacters()

        Location loc = gameEngine.getCurrentLocation();
        locationNameLabel.setText(loc.getName());
        locationDescriptionArea.setText(loc.getLongDescription());

        inventoryList.getItems().clear();
        for (GameObject obj : gameEngine.getPlayer().getInventory()) {
            inventoryList.getItems().add(obj.getName());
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

    // -------------------------------------------------------------------------
    // Temporary stub so this compiles once you create DataLoader & GameData.
    // You can delete this later when you have a real DataLoader implementation.
    // -------------------------------------------------------------------------
    private static class DummyDataLoader implements DataLoader {
        @Override
        public GameData loadScenario(Path scenarioFile) {
            throw new UnsupportedOperationException("Data loading not implemented yet.");
        }

        @Override
        public GameData loadSave(Path saveFile) {
            throw new UnsupportedOperationException("Save loading not implemented yet.");
        }

        @Override
        public void save(GameData data, Path saveFile) {
            throw new UnsupportedOperationException("Saving not implemented yet.");
        }
    }
}
