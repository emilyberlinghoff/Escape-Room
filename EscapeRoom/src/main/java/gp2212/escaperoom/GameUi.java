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

    // Room 1
    @FXML private ImageView tableImageView;
    @FXML private ImageView bowlImageView;
    @FXML private ImageView frameImageView;
    @FXML private ImageView stoolImageView;
    @FXML private ImageView doorImageView;
    @FXML private ImageView prisonerImageView;

    // Room 2
    @FXML private ImageView chamberDoorImageView;
    @FXML private ImageView chestImageView;
    @FXML private ImageView vineImageView;
    @FXML private ImageView stickImageView;
    @FXML private ImageView knifeImageView;
    @FXML private ImageView wizardImageView;
    @FXML private ImageView displayCaseImageView;
    @FXML private ImageView pedestalImageView;
    @FXML private ImageView mirrorShardImageView;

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

            // ===== Images for Room 1 =====
            if (tableImageView != null) {
                boolean hasTable = (loc.getObjectByName("Wooden Table") != null);
                tableImageView.setVisible(hasTable);
                tableImageView.setManaged(hasTable);
            }

            if (bowlImageView != null) {
                boolean hasBowl = (loc.getObjectByName("Red Bowl") != null);
                bowlImageView.setVisible(hasBowl);
                bowlImageView.setManaged(hasBowl);
            }

            if (frameImageView != null) {
                boolean hasFrame = (loc.getObjectByName("Gold Picture Frame") != null);
                frameImageView.setVisible(hasFrame);
                frameImageView.setManaged(hasFrame);
            }

            if (stoolImageView != null) {
                boolean hasStool = (loc.getObjectByName("Three-Legged Stool") != null);
                stoolImageView.setVisible(hasStool);
                stoolImageView.setManaged(hasStool);
            }

            if (doorImageView != null) {
                boolean hasDoor = (loc.getObjectByName("Locked Iron Door") != null);
                doorImageView.setVisible(hasDoor);
                doorImageView.setManaged(hasDoor);
            }

            if (prisonerImageView != null) {
                // assuming Old Prisoner is a Character, not an object
                boolean hasPrisoner = (loc.getCharacterByName("Old Prisoner") != null);
                prisonerImageView.setVisible(hasPrisoner);
                prisonerImageView.setManaged(hasPrisoner);
            }

            // ===== Images for Room 2 =====
            if (vineImageView != null) {
                boolean hasVine = (loc.getObjectByName("Thick Vine") != null);
                vineImageView.setVisible(hasVine);
                vineImageView.setManaged(hasVine);
            }

            if (chestImageView != null) {
                boolean hasChest = (loc.getObjectByName("Locked Iron Chest") != null);
                chestImageView.setVisible(hasChest);
                chestImageView.setManaged(hasChest);
            }

            if (stickImageView != null) {
                boolean hasStick = (loc.getObjectByName("Wooden Stick") != null);
                stickImageView.setVisible(hasStick);
                stickImageView.setManaged(hasStick);
            }

            if (knifeImageView != null) {
                boolean hasKnife = (loc.getObjectByName("Rusty Knife") != null);
                knifeImageView.setVisible(hasKnife);
                knifeImageView.setManaged(hasKnife);
            }

            if (chamberDoorImageView != null) {
                boolean hasChamberDoor = (loc.getObjectByName("Sealed Chamber Door") != null);
                chamberDoorImageView.setVisible(hasChamberDoor);
                chamberDoorImageView.setManaged(hasChamberDoor);
            }

            if (wizardImageView != null) {
                boolean hasWizard = (loc.getCharacterByName("Mysterious Wizard") != null);
                wizardImageView.setVisible(hasWizard);
                wizardImageView.setManaged(hasWizard);
            }

            // ===== Images for Room 3 =====
            if (displayCaseImageView != null) {
                boolean hasDisplayCase = (loc.getObjectByName("Glass Display Case") != null);
                displayCaseImageView.setVisible(hasDisplayCase);
                displayCaseImageView.setManaged(hasDisplayCase);
            }

            if (pedestalImageView != null) {
                boolean hasPedestal = (loc.getObjectByName("Marble Pedestal") != null);
                pedestalImageView.setVisible(hasPedestal);
                pedestalImageView.setManaged(hasPedestal);
            }

            if (mirrorShardImageView != null) {
                boolean hasMirrorShard = (loc.getObjectByName("Mirror Shard") != null);
                mirrorShardImageView.setVisible(hasMirrorShard);
                mirrorShardImageView.setManaged(hasMirrorShard);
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