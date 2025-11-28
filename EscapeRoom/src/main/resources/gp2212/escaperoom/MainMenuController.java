package gp2212.escaperoom;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

/**
 * Controller for the main menu UI.
 */
public class MainMenuController {

    /** @return the current stage. */
    private Stage getStage() {
        return (Stage) newGameBtn.getScene().getWindow();
    }

    @FXML
    /** New Game button. */
    private javafx.scene.control.Button newGameBtn;

    @FXML
    /** Load Game button. */
    protected void onNewGame(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("game-view.fxml"));
            Scene gameScene = new Scene(loader.load(), 900, 600);
            gameScene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

            Stage stage = getStage();
            stage.setScene(gameScene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    /** Load Game button. */
    protected void onLoadGame(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Load Saved Game");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Save Files", "*.txt", "*.sav"));

        File file = chooser.showOpenDialog(getStage());
        if (file != null) {
            System.out.println("Load game from: " + file.getAbsolutePath());
            // TODO: integrate with your backend’s load system
        }
    }

    @FXML
    /** Quit button. */
    protected void onQuit(ActionEvent event) {
        Stage stage = getStage();
        stage.close();
    }

    @FXML
    private void onScoreBoard(ActionEvent e) {
        System.out.println("TODO: open score board");
    }

    @FXML
    private void onSettings(ActionEvent e) {
        System.out.println("TODO: open settings");
    }

    @FXML
    private void onInstructions(ActionEvent e) {
        System.out.println("TODO: open instructions");
    }

    @FXML
    private void onCredits(ActionEvent e) {
        System.out.println("TODO: open credits");
    }

}
