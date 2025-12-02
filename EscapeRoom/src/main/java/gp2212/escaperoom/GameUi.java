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
    @FXML private ImageView tableImageView;
    @FXML private ImageView bowlImageView;
    @FXML private ImageView frameImageView;
    @FXML private ImageView stoolImageView;
    @FXML private javafx.scene.image.ImageView roomBackground;
    @FXML private javafx.scene.image.ImageView girlImageView;
    @FXML private javafx.scene.image.ImageView spiderImageView;

    private GameEngine gameEngine;

    @FXML
    private void initialize() {
        appendLog("Welcome to the Escape Room! Load or start a new game to begin.");

        // Wire object clicks

        // Room 1 objects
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

        // Room 2 objects
        if (girlImageView != null) {
            girlImageView.setOnMouseClicked(e -> onGirlClicked());
        }
        if (spiderImageView != null) {
            spiderImageView.setOnMouseClicked(e -> onSpiderClicked());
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

        // If the spider is caught, hide the Room 2 spider image
        if (result.getMessage().toLowerCase().contains("trap the spider") ||
            result.getMessage().toLowerCase().contains("flip the bowl over the giant spider")) {
            if (spiderImageView != null) {
                spiderImageView.setVisible(false);
            }
        }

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

        // If they selected nothing in inventory
        if (selected == null) {
            commandField.setText("use ");
            commandField.requestFocus();
            commandField.positionCaret(commandField.getText().length());
            return;
        }

        // Smart autofill for Room 2 spider puzzle:
        if (selected.equalsIgnoreCase("bowl") &&
            gameEngine != null &&
            gameEngine.getCurrentLocation().getId().equals("corridor")) {

            // Autofill the intended puzzle command
            commandField.setText("use bowl on spider");
            commandField.requestFocus();
            commandField.positionCaret(commandField.getText().length());
            return;
        }

        // Default: just fill "use <item>"
        commandField.setText("use " + selected);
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

    // Room 1 objects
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

    // Room 2 objects
    @FXML
    private void onGirlClicked() {
        // You can either talk via the engine, or just log a hint.
        appendLog("The girl whispers, 'That spider is blocking the way north... " +
                "Maybe you could use something to trap it?'");
    }

    @FXML
    private void onSpiderClicked() {
        appendLog("The giant spider hisses, its legs twitching. Maybe something from the previous room could help you catch it...");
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

        updateRoomGraphics(loc);
    }

    private void updateRoomGraphics(Location loc) {
        if (roomBackground == null) {
            // FXML not wired to images yet; nothing to do.
            return;
        }

        // ---- 1) Pick the correct background image ----
        String imageFile;

        switch (loc.getId()) {
            case "cell":             // starting room
                imageFile = "room1.png";
                break;
            case "corridor":         // SECOND ROOM -> Room 2
                imageFile = "room2.png";
                break;
            case "storage":
                imageFile = "room3.png";
                break;
            case "wizard_chamber":
                imageFile = "room4.png";
                break;
            case "guard_room":
            case "freedom":
                imageFile = "room5.png";
                break;
            default:
                imageFile = "room1.png"; // fallback
        }

        var url = getClass().getResource("/gp2212/escaperoom/images/" + imageFile);
        if (url != null) {
            roomBackground.setImage(new javafx.scene.image.Image(url.toExternalForm()));
        }

        // ---- 2) Girl + spider only in Room 2 ----
        boolean inRoom2 = "corridor".equals(loc.getId());   // 👈 second room

        if (girlImageView != null) {
            girlImageView.setVisible(inRoom2);
            if (inRoom2 && girlImageView.getImage() == null) {
                var girlUrl = getClass().getResource("/gp2212/escaperoom/images/girl.png");
                if (girlUrl != null) {
                    girlImageView.setImage(new javafx.scene.image.Image(girlUrl.toExternalForm()));
                }
            }
        }

        if (spiderImageView != null) {
            spiderImageView.setVisible(inRoom2);
            if (inRoom2 && spiderImageView.getImage() == null) {
                var spiderUrl = getClass().getResource("/gp2212/escaperoom/images/spider.png");
                if (spiderUrl != null) {
                    spiderImageView.setImage(new javafx.scene.image.Image(spiderUrl.toExternalForm()));
                }
            }
        }

        // ---- 3) Optional: hide room-1 furniture in Room 2 ----
        boolean inRoom1 = "cell".equals(loc.getId()); // adjust if needed

        if (tableImageView != null)  tableImageView.setVisible(inRoom1);
        if (bowlImageView != null)   bowlImageView.setVisible(inRoom1);
        if (frameImageView != null)  frameImageView.setVisible(inRoom1);
        if (stoolImageView != null)  stoolImageView.setVisible(inRoom1);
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
