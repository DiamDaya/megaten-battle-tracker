package app.megaten.view;

import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class MainPage {
    private Label text = new Label("Welcome to the MegaTen Battle Tracker!\nBegin by verifying how much data you want displayed in the 'Game info' setting and then choose the game you are playing.");

    public MainPage() {
        text.setWrapText(true);
    }

    public VBox display() {
        VBox page = new VBox();
        VBox.setVgrow(text, Priority.ALWAYS);
        page.getChildren().add(text);
        return page;
    }
}
