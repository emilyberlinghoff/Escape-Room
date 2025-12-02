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

public class GameUi {

    @FXML private Label locationNameLabel;
    @FXML private TextArea locationDescriptionArea;
    @FXML private TextArea logArea;
    @FXML private ListView<String> inventoryList;
    @FXML private ListView<String> charactersList;
    @FXML private TextField codeField;
    @FXML private TextField commandField;
    @FXML private ImageView roomImageView;

    private GameEngine gameEngine;

    @FXML
    public void init(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        refreshAll();
    }

    // ============================================================
    // ===============  COMMAND EXECUTION HELPERS  =================
    // ============================================================

    /** Executes a command string (e.g. "examine cup") */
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

    /** Returns text the player typed ("cup", "crate", "north", etc.) */
    @FXML
    private String getInput() {
        return commandField.getText().trim();
    }

    // ============================================================
    // ===================== ACTION BUTTONS ========================
    // ============================================================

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

    @FXML
    private void onGive() {
        // expects user to type something like: "apple to npc"
        String raw = getInput();
        if (!raw.isEmpty()) {
            execute("give " + raw);
        } else {
            execute("give");
        }
        commandField.clear();
    }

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
    // ============== "LOOK" and CODE ENTERING ====================
    // ============================================================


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
    // ==================== SAVE FUNCTIONS ========================
    // (LEAVE THESE UNCHANGED)
    // ============================================================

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

    // ============================================================
    // ====================== REFRESH UI ===========================
    // ============================================================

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

        // update room image
        if (roomImageView != null) {
            String imgPath = loc.getImagePath();  // assumes you added this getter

            if (imgPath != null && !imgPath.isEmpty()) {
                try {
                    // images/xxx.png should be in src/main/resources/images/...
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

    // ============================================================
    // ===================== UTILITY HELPERS ======================
    // ============================================================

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