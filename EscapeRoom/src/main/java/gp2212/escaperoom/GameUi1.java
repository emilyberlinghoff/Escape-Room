package gp2212.escaperoom;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class GameUi1 {

    // ---------------------------
    // FXML UI Components
    // ---------------------------

    @FXML private Label locationLabel;
    @FXML private ImageView imageView;
    @FXML private TextArea descriptionArea;
    @FXML private ListView<String> inventoryList;
    @FXML private TextArea gameLogArea;
    @FXML private TextField commandTargetField;

    @FXML private Button useButton;
    @FXML private Button pickUpButton;
    @FXML private Button dropButton;
    @FXML private Button examineButton;
    @FXML private Button giveButton;
    @FXML private Button talkButton;
    @FXML private Button goButton;
    @FXML private Button saveExitButton;


    // ---------------------------
    // Game Engine
    // ---------------------------

    private GameEngine gameEngine;

    // Observable wrapper for inventory
    private final ObservableList<String> inventoryObservable =
            FXCollections.observableArrayList();


    // ---------------------------
    // UI setup (auto-called by FXMLLoader)
    // ---------------------------

    @FXML
    public void initialize() {
        inventoryList.setItems(inventoryObservable);
    }


    // ---------------------------
    // Init called from previous scene
    // ---------------------------

    public void init(GameEngine engine) {
        this.gameEngine = engine;
        refreshEntireUI();
    }


    // ---------------------------
    // UPDATE ENTIRE UI
    // ---------------------------

    private void refreshEntireUI() {
        if (gameEngine == null) return;

        // ----- LOCATION -----
        var location = gameEngine.getCurrentLocation();
        if (location != null) {
            locationLabel.setText(location.getName());
            descriptionArea.setText(location.getLongDescription());
            loadImage("/gp2212/escaperoom/images/room1.png");
        }

        // ----- INVENTORY -----
        if (gameEngine.getPlayer() != null) {
            inventoryObservable.setAll(
                    gameEngine.getPlayer().getInventory().stream()
                            .map(GameObject::getName)
                            .toList()
            );
        }

        // ----- GAME LOG -----
        gameLogArea.appendText("Entered location: "
                + (location != null ? location.getName() : "Unknown")
                + "\n");
    }


    // ---------------------------
    // IMAGE LOADING
    // ---------------------------

    private void loadImage(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) return;

        try {
            Image img = new Image(getClass().getResourceAsStream(resourcePath));
            imageView.setImage(img);
        } catch (Exception e) {
            System.out.println("Failed to load image: " + resourcePath);
        }
    }


    // ---------------------------
    // Button Actions (empty for now)
    // ---------------------------

    @FXML private void onUse() {
        // TODO: implement UseCommand
    }

    @FXML private void onPickUp() {
        // TODO: implement PickUp command
    }

    @FXML private void onDrop() {
        // TODO: implement Drop command
    }

    @FXML private void onExamine() {
        // TODO: implement Examine command
    }

    @FXML private void onGive() {
        // TODO: implement Give command
    }

    @FXML private void onTalk() {
        // TODO: implement Talk command
    }

    @FXML private void onGo() {
        // TODO: replace this with selection-based move
        CommandResult result = gameEngine.movePlayer("north");
        gameLogArea.appendText(result.getMessage() + "\n");

        refreshEntireUI();
    }

    @FXML private void onSaveExit() {
        // TODO: open save window or call gameEngine.saveGame(...)
    }
}
