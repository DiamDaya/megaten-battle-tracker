package app.megaten.view;

import app.megaten.Controller;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.VBox;

public class GameInfoPage {
    private Controller controller;

    private CheckBox showMPCheckBox = new CheckBox("Show enemy MP (not available yet)");
    private CheckBox showSkillsCheckBox = new CheckBox("Show enemy skill list (does not work on boss fights)");

    public GameInfoPage(Controller controller) {
        this.controller = controller;
        showMPCheckBox.setSelected(controller.getShowMP());
        showMPCheckBox.setOnAction(event -> {
            controller.setShowMP(showMPCheckBox.isSelected());
        });
        showSkillsCheckBox.setSelected(controller.getShowSkills());
        showSkillsCheckBox.setOnAction(event -> {
            controller.setShowSkills(showSkillsCheckBox.isSelected());
        });

    }

    public VBox display() {
        VBox box = new VBox();
        box.getChildren().addAll(showMPCheckBox, showSkillsCheckBox);
        return box;
    }
}
