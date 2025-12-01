package gp2212.escaperoom;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public class MainMenuController {

    // This matches fx:id="root" in main-menu.fxml
    @FXML
    private VBox root;

    private Stage getStage() {
        return (Stage) root.getScene().getWindow();
    }

    @FXML
    private void onNewGame(ActionEvent event) {
        try {
            // 1. Create game engine
            GameEngine engine = new GameEngine(new JDataLoader());
            engine.startNewGame(Path.of("src/main/resources/gp2212/escaperoom/test_scenario.json"));  // example file

            // 2. Load the Game UI FXML
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("game-view1.fxml")
            );
            Scene gameScene = new Scene(loader.load(), 1000, 890);

            // 3. Get controller & pass game engine
            GameUi1 controller = loader.getController();
            controller.init(engine);

            // 4. Swap scene
            Stage stage = getStage();
            stage.setScene(gameScene);
            stage.setTitle("Escape Room");
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showInfo("Error", "Could not start new game.");
        }
    }



    @FXML
    private void onLoadGame(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Load Saved Game");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Save Files", "*.txt", "*.sav")
        );

        File file = chooser.showOpenDialog(getStage());
        if (file != null) {
            System.out.println("Load game from: " + file.getAbsolutePath());
            // TODO: hook into backend loading
        }
    }

    @FXML
    private void onScoreBoard(ActionEvent e) {
        showInfo("Score Board", "Not implemented yet.");
    }

    @FXML
    private void onSettings(ActionEvent e) {
        showInfo("Settings", "Not implemented yet.");
    }

    @FXML
    private void onInstructions(ActionEvent e) {
        showInfo("Instructions", "Not implemented yet.");
    }

    @FXML
    private void onCredits(ActionEvent e) {
        showInfo("Credits", "Not implemented yet.");
    }

    @FXML
    private void onQuit(ActionEvent event) {
        getStage().close();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
