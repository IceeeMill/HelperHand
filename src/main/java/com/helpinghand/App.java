package com.helpinghand;

import com.helpinghand.model.ApplicantFile;
import com.helpinghand.model.DataStore;
import com.helpinghand.view.CalendarView;
import com.helpinghand.view.HomeView;
import com.helpinghand.view.OpportunitiesView;
import com.helpinghand.view.RecruitingView;
import com.helpinghand.view.RosterView;
import javafx.application.Application;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.function.Supplier;

/** Entry point: a sidebar for navigation and a content area that shows one page at a time. */
public class App extends Application {

    private final DataStore data = new DataStore();
    private final BorderPane root = new BorderPane();
    private final ToggleGroup nav = new ToggleGroup();
    private final RecruitServer recruitServer = new RecruitServer(data);

    @Override
    public void start(Stage stage) {
        data.loadSampleData();
        data.getApplicants().setAll(ApplicantFile.load());
        recruitServer.start();

        Label brand = new Label("Helping Hand");
        brand.getStyleClass().add("brand");

        VBox sidebar = new VBox(4, brand,
                navButton("Home", () -> new HomeView()),
                navButton("Volunteers", () -> new RosterView(data)),
                navButton("Opportunities", () -> new OpportunitiesView(data)),
                navButton("Calendar", () -> new CalendarView(data)),
                navButton("Recruiting", () -> new RecruitingView(data, recruitServer,
                        url -> getHostServices().showDocument(url))));
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        sidebar.getChildren().add(spacer);
        sidebar.getStyleClass().add("sidebar");

        root.setLeft(sidebar);
        nav.getToggles().get(0).setSelected(true);
        show(new HomeView());

        Scene scene = new Scene(root, 1200, 760);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.setTitle("Helping Hand");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    /** A sidebar button that rebuilds its page each time it is opened, so data is always current. */
    private ToggleButton navButton(String text, Supplier<Node> page) {
        ToggleButton b = new ToggleButton(text);
        b.setToggleGroup(nav);
        b.getStyleClass().add("nav-button");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(e -> {
            b.setSelected(true); // keep one page selected at all times
            show(page.get());
        });
        return b;
    }

    @Override
    public void stop() {
        recruitServer.stop();
    }

    private void show(Node page) {
        page.getStyleClass().add("page");
        root.setCenter(page);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
