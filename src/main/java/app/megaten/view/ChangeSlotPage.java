package app.megaten.view;

import app.megaten.Controller;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class ChangeSlotPage {
    private Controller controller;
    private TextField textField = new TextField("28011");
    private Button changeButton = new Button("Change slot");

    public ChangeSlotPage(Controller controller) {
        this.controller = controller;
        changeButton.setOnAction(event -> changeSlot());
    }

    public void changeSlot() {
        try {
            int value = Integer.parseInt(textField.getText());
            controller.changeSlot(value);
        } catch (NumberFormatException e) {
            Alert failureAlert = new Alert(Alert.AlertType.ERROR);
            failureAlert.setTitle("Error");
            failureAlert.setContentText("Slot needs to be a numeric value");
            failureAlert.show();
        } catch (Exception e) {
            Alert failureAlert = new Alert(Alert.AlertType.ERROR);
            failureAlert.setTitle("Error");
            failureAlert.setContentText(e.getMessage());
            failureAlert.show();
        }
    }

    public VBox display() {
        VBox vBox = new VBox();
        Label slotLabel = new Label("PCSX2 Slot (only change this if you know what you're doing):");
        vBox.getChildren().addAll(slotLabel, textField, changeButton);
        return vBox;
    }


}
