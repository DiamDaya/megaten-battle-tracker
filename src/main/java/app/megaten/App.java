package app.megaten;

import app.megaten.view.ChangeSlotPage;
import app.megaten.view.DDSPage;
import app.megaten.view.GameInfoPage;
import app.megaten.view.MainPage;
import atlantafx.base.theme.PrimerDark;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.util.Objects;

public class App extends Application {
    private BorderPane root = new BorderPane();
    private MenuBar menuBar = new MenuBar();
    private Controller controller  = new Controller();

    public App() {
        Menu gameMenu = new Menu("Games");
        MenuItem ddsMenuItem = new MenuItem("Digital Devil Saga");
        ddsMenuItem.setOnAction(event -> {
            root.setCenter(new DDSPage(controller).display());
        });
        ImageView ddsLogo = new ImageView(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/app/megaten/DDSLogo.png"))));
        ddsLogo.setFitWidth(64);
        ddsLogo.setFitHeight(64);
        ddsMenuItem.setGraphic(ddsLogo);
        MenuItem dds2MenuItem = new MenuItem("Coming soon...");
        ImageView dds2Logo = new ImageView(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/app/megaten/DDS2Logo.png"))));
        dds2Logo.setFitWidth(64);
        dds2Logo.setFitHeight(64);
        dds2MenuItem.setGraphic(dds2Logo);
        gameMenu.getItems().addAll(ddsMenuItem, dds2MenuItem);


        Menu settingsMenu = new Menu("Settings");
        MenuItem gameInfoMenuItem = new MenuItem("Game info");
        gameInfoMenuItem.setOnAction(event -> {
            root.setCenter(new GameInfoPage(controller).display());
        });
        MenuItem pcsx2MenuItem = new MenuItem("PCSX2 Connection");
        pcsx2MenuItem.setOnAction(event -> {
            root.setCenter(new ChangeSlotPage(controller).display());
        });
        settingsMenu.getItems().addAll(gameInfoMenuItem, pcsx2MenuItem);

        menuBar.getMenus().addAll(gameMenu, settingsMenu);
    }

    @Override
    public void start(Stage stage) throws Exception {
        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());
        root.setTop(menuBar);
        root.setCenter(new MainPage().display());
        Scene scene = new Scene(root, 1920, 1080);
        stage.setTitle("MegaTen Battle Tracker");
        stage.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("Style.css").toExternalForm());
        stage.getIcons().add(new Image(Objects.requireNonNull(getClass().getResourceAsStream("MegaTen.png"))));
        stage.setOnCloseRequest(event -> controller.close());
        stage.show();
    }
}
