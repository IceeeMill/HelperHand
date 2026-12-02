package com.helpinghand.view;

import com.helpinghand.RecruitServer;
import com.helpinghand.model.Applicant;
import com.helpinghand.model.ApplicantFile;
import com.helpinghand.model.DataStore;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ListChangeListener;
import javafx.scene.control.*;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Clipboard;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;
import java.util.function.Function;

/** Share the application link, then approve applicants into Volunteers or turn them down. */
public class RecruitingView extends VBox {

    private static final DateTimeFormatter DOB = DateTimeFormatter.ofPattern("MMM d, yyyy");
    private static final DateTimeFormatter SUBMITTED = DateTimeFormatter.ofPattern("MMM d, h:mm a");

    private final DataStore data;
    private final TableView<Applicant> table = new TableView<>();
    private final Label subtitle = new Label();

    public RecruitingView(DataStore data, RecruitServer server, Consumer<String> openInBrowser) {
        this.data = data;

        // header with a live count
        VBox header = Ui.header("Recruiting", "");
        subtitle.getStyleClass().add("page-subtitle");
        header.getChildren().set(1, subtitle);
        updateSubtitle();
        ListChangeListener<Applicant> counter = c -> updateSubtitle();
        data.getApplicants().addListener(counter);
        sceneProperty().addListener((o, old, scene) -> {
            if (scene == null) data.getApplicants().removeListener(counter);
        });

        // shareable link
        VBox linkCard = new VBox(10);
        linkCard.getStyleClass().add("link-card");
        if (server.isRunning()) {
            TextField link = new TextField(server.getLink());
            link.setEditable(false);
            link.getStyleClass().add("link-field");
            HBox.setHgrow(link, Priority.ALWAYS);

            Button copy = Ui.secondary("Copy link");
            copy.setOnAction(e -> {
                ClipboardContent content = new ClipboardContent();
                content.putString(link.getText());
                Clipboard.getSystemClipboard().setContent(content);
                copy.setText("Copied");
            });
            Button open = Ui.secondary("Open form");
            open.setOnAction(e -> openInBrowser.accept(link.getText()));

            Label hint = Ui.label("Send this link to applicants. It works for anyone on the same Wi-Fi network "
                    + "while Helping Hand is open.", "muted");
            hint.setWrapText(true);
            linkCard.getChildren().addAll(Ui.label("Application link", "section-label"),
                    new HBox(8, link, copy, open), hint);
        } else {
            linkCard.getChildren().add(Ui.label("The application form could not start. "
                    + "Close other apps using ports 8080 to 8099 and reopen Helping Hand.", "muted"));
        }

        // applicants waiting for review
        Button reject = Ui.secondary("Decline");
        Button approve = Ui.primary("Add to volunteers");
        reject.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        approve.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        reject.setOnAction(e -> decline());
        approve.setOnAction(e -> approve());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox toolbar = new HBox(8, Ui.label("Applications", "toolbar-title"), spacer, reject, approve);
        toolbar.getStyleClass().add("toolbar");

        table.getColumns().addAll(
                column("Full name", 200, Applicant::getFullName),
                column("Date of birth", 130, a -> a.getDateOfBirth().format(DOB)),
                column("Email", 220, Applicant::getEmail),
                column("Phone", 140, Applicant::getPhone),
                column("Submitted", 140, a -> a.getSubmitted().format(SUBMITTED)));
        table.setItems(data.getApplicants());
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No applications yet. Share the link above to start recruiting."));
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(header, linkCard, toolbar, table);
        setSpacing(20);
    }

    private void approve() {
        Applicant a = table.getSelectionModel().getSelectedItem();
        if (a == null) return;
        data.getVolunteers().add(a.toVolunteer());
        data.getApplicants().remove(a);
        ApplicantFile.save(data.getApplicants());
    }

    private void decline() {
        Applicant a = table.getSelectionModel().getSelectedItem();
        if (a == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Decline " + a.getFullName() + "'s application? It will be removed from this list.",
                ButtonType.CANCEL, ButtonType.OK);
        confirm.setHeaderText(null);
        confirm.setTitle("Decline application");
        confirm.getDialogPane().getStylesheets().addAll(getScene().getStylesheets());
        confirm.showAndWait().filter(b -> b == ButtonType.OK).ifPresent(b -> {
            data.getApplicants().remove(a);
            ApplicantFile.save(data.getApplicants());
        });
    }

    private void updateSubtitle() {
        int n = data.getApplicants().size();
        subtitle.setText(n == 0 ? "No applications waiting"
                : n + (n == 1 ? " application" : " applications") + " waiting for review");
    }

    private static TableColumn<Applicant, String> column(String title, double width,
                                                         Function<Applicant, String> value) {
        TableColumn<Applicant, String> c = new TableColumn<>(title);
        c.setPrefWidth(width);
        c.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return c;
    }
}
