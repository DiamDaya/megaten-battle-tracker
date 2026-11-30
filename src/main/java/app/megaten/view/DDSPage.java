package app.megaten.view;

import app.megaten.Controller;
import app.megaten.model.EnemyData;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DDSPage {
    private Controller controller;
    private VBox box = new VBox();
    private Button refresh = new Button("Refresh");

    public DDSPage(Controller controller) {
        this.controller = controller;
        try {
            controller.connect();
        } catch (Exception e) {
            Alert failureAlert = new Alert(Alert.AlertType.ERROR);
            failureAlert.setTitle("Error");
            failureAlert.setContentText("Couldn't establish a connection with the emulator. Please open the emulator before accessing this page and try again");
            failureAlert.show();
        }
        controller.setGame("DDS");
        refresh.setOnAction(event -> refresh());
    }

    public void refresh() {
        box.getChildren().clear();
        if (controller.verifyGameConnected()) {
            if (controller.verifyInBattle()) {
                ArrayList<EnemyData> enemyData = controller.getEnemyData();
                if (!enemyData.isEmpty())
                    {
                        HBox enemiesBox = new HBox();
                        enemiesBox.setSpacing(10.0);
                        for (EnemyData enemy : enemyData) {
                            VBox enemyBox = new VBox();
                            Label idLabel = new Label("ID: " + enemy.getId());
                            idLabel.getStyleClass().add("DDS");
                            Label nameLabel = new Label(enemy.getName());
                            nameLabel.getStyleClass().add("DDS");
                            Label hpLabel = new Label("HP: " + enemy.getHP());
                            hpLabel.getStyleClass().add("DDS");
                            enemyBox.getChildren().addAll(idLabel, nameLabel, hpLabel);
                            if (controller.getShowSkills()) {
                                ListView<String> skillList = new ListView<>();
                                skillList.setPrefSize(150,340);
                                skillList.setEditable(false);
                                skillList.getItems().addAll(enemy.getSkills());
                                enemyBox.getChildren().add(skillList);
                            }
                            enemyBox.setAlignment(Pos.CENTER);
                            enemiesBox.getChildren().add(enemyBox);
                        }
                        box.getChildren().add(enemiesBox);
                    }
            }
            else {
                box.getChildren().add(new Label("Not currently in battle. Enter a fight and refresh for enemy info."));
            }
        }
        else {
            box.getChildren().add(new Label("If the game is not turned on, do so and then refresh. Otherwise, please is not recognised. Either reopen the application or send a message."));
        }
        box.getChildren().add(refresh);
    }

    public VBox display() {
        refresh();
        return box;
    }
}
