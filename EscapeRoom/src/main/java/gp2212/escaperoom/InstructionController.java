package gp2212.escaperoom;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;



public class InstructionController {

    @FXML
    private AnchorPane root;

    private Stage getStage() {
        return (Stage) root.getScene().getWindow();
    }

    @FXML
    private void backToMainMenu(ActionEvent e) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    HelloApplication.class.getResource("main-menu.fxml")
            );

            Scene scene = new Scene(loader.load(), 900, 600);
            Stage stage = getStage();
            stage.setScene(scene);

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

}