package com.helpinghand.view;

import com.helpinghand.model.DataStore;
import com.helpinghand.model.Opportunity;
import com.helpinghand.model.Volunteer;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Optional;
import java.util.function.Function;

/** Opportunities with a lookup box, plus a detail panel showing who has confirmed. */
public class OpportunitiesView extends VBox {

    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE, MMM d");

    private final DataStore data;
    private final TableView<Opportunity> table = new TableView<>();
    private final VBox detail = new VBox(16);

    public OpportunitiesView(DataStore data) {
        this.data = data;

        TextField search = Ui.search("Look up by title or location");
        FilteredList<Opportunity> filtered = new FilteredList<>(data.getOpportunities(), o -> true);
        search.textProperty().addListener((obs, old, text) -> filtered.setPredicate(o -> matches(o, text)));
        SortedList<Opportunity> sorted = new SortedList<>(filtered, Comparator.comparing(Opportunity::getDate));

        Button add = Ui.primary("Add opportunity");
        Button edit = Ui.secondary("Edit");
        Button remove = Ui.secondary("Remove");
        edit.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        remove.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        add.setOnAction(e -> showDialog(null).ifPresent(o -> {
            data.getOpportunities().add(o);
            table.getSelectionModel().select(o);
        }));
        edit.setOnAction(e -> editSelected());
        remove.setOnAction(e -> removeSelected());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox toolbar = new HBox(8, search, spacer, edit, remove, add);
        toolbar.getStyleClass().add("toolbar");

        table.getColumns().addAll(
                column("Opportunity", 190, Opportunity::getTitle),
                column("Date", 110, o -> o.getDate().format(DATE)),
                column("Location", 190, Opportunity::getLocation),
                column("Duration", 90, Opportunity::getDuration),
                column("Volunteers", 90, Opportunity::getStaffingText));
        table.setItems(sorted);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No opportunities match your search."));
        table.setRowFactory(tv -> {
            TableRow<Opportunity> row = new TableRow<>();
            row.setOnMouseClicked(e -> { if (e.getClickCount() == 2 && !row.isEmpty()) editSelected(); });
            return row;
        });
        table.getSelectionModel().selectedItemProperty().addListener((o, old, sel) -> showDetail(sel));

        detail.getStyleClass().add("detail-card");
        detail.setPrefWidth(300);
        detail.setMinWidth(280);
        showDetail(null);

        HBox body = new HBox(20, table, detail);
        HBox.setHgrow(table, Priority.ALWAYS);
        VBox.setVgrow(body, Priority.ALWAYS);

        getChildren().addAll(
                Ui.header("Opportunities", data.getOpportunities().size() + " ways to help"),
                toolbar, body);
        setSpacing(20);

        if (!sorted.isEmpty()) table.getSelectionModel().selectFirst();
    }

    private static boolean matches(Opportunity o, String text) {
        if (text == null || text.isBlank()) return true;
        String q = text.trim().toLowerCase();
        return o.getTitle().toLowerCase().contains(q) || o.getLocation().toLowerCase().contains(q);
    }

    /** Right-hand panel: details and the list of confirmed volunteers for the selected opportunity. */
    private void showDetail(Opportunity o) {
        detail.getChildren().clear();
        if (o == null) {
            detail.getChildren().add(Ui.label("Select an opportunity to see who has confirmed.", "muted"));
            return;
        }

        Label title = Ui.label(o.getTitle(), "detail-title");
        title.setWrapText(true);

        GridPane facts = new GridPane();
        facts.setHgap(16);
        facts.setVgap(8);
        facts.addRow(0, Ui.label("Date", "form-label"),
                Ui.label(o.getDate().format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")), "fact"));
        facts.addRow(1, Ui.label("Location", "form-label"), Ui.label(o.getLocation(), "fact"));
        facts.addRow(2, Ui.label("Duration", "form-label"), Ui.label(o.getDuration(), "fact"));
        facts.addRow(3, Ui.label("Needed", "form-label"),
                Ui.label(o.getRecommendedVolunteers() + " volunteers", "fact"));

        int open = o.getRecommendedVolunteers() - o.getConfirmedVolunteers().size();
        Label status = new Label(open > 0 ? open + " spots open" : "Fully staffed");
        status.getStyleClass().addAll("tag", open > 0 ? "tag-yellow" : "tag-green");

        Label confirmedHeading = Ui.label("Confirmed (" + o.getConfirmedVolunteers().size() + ")", "section-label");

        ListView<Volunteer> confirmed = new ListView<>(o.getConfirmedVolunteers());
        confirmed.setPlaceholder(new Label("No one has confirmed yet."));
        confirmed.getStyleClass().add("confirmed-list");
        VBox.setVgrow(confirmed, Priority.ALWAYS);

        // pick from roster volunteers who have not confirmed yet
        ComboBox<Volunteer> picker = new ComboBox<>();
        picker.setPromptText("Choose a volunteer");
        picker.setMaxWidth(Double.MAX_VALUE);
        data.getVolunteers().stream()
                .filter(v -> !o.getConfirmedVolunteers().contains(v))
                .forEach(picker.getItems()::add);
        picker.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Volunteer v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                boolean free = v.isAvailableOn(o.getDate().getDayOfWeek());
                setText(v.getName() + (free ? "  ·  available" : ""));
            }
        });
        HBox.setHgrow(picker, Priority.ALWAYS);

        Button confirmBtn = Ui.primary("Confirm");
        confirmBtn.setMinWidth(Region.USE_PREF_SIZE);
        confirmBtn.disableProperty().bind(picker.valueProperty().isNull());
        confirmBtn.setOnAction(e -> {
            o.confirm(picker.getValue());
            table.refresh();
            showDetail(o);
        });

        Button removeBtn = Ui.secondary("Remove from opportunity");
        removeBtn.setMaxWidth(Double.MAX_VALUE);
        removeBtn.disableProperty().bind(confirmed.getSelectionModel().selectedItemProperty().isNull());
        removeBtn.setOnAction(e -> {
            o.unconfirm(confirmed.getSelectionModel().getSelectedItem());
            table.refresh();
            showDetail(o);
        });

        HBox addRow = new HBox(8, picker, confirmBtn);
        detail.getChildren().addAll(title, status, facts, new Separator(),
                confirmedHeading, confirmed, removeBtn, addRow);
    }

    private void editSelected() {
        Opportunity o = table.getSelectionModel().getSelectedItem();
        if (o != null) showDialog(o).ifPresent(x -> { table.refresh(); showDetail(o); });
    }

    private void removeSelected() {
        Opportunity o = table.getSelectionModel().getSelectedItem();
        if (o == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Remove \"" + o.getTitle() + "\"?", ButtonType.CANCEL, ButtonType.OK);
        confirm.setHeaderText(null);
        confirm.setTitle("Remove opportunity");
        confirm.showAndWait().filter(b -> b == ButtonType.OK).ifPresent(b -> data.getOpportunities().remove(o));
    }

    /** Add (existing == null) or edit an opportunity. */
    private Optional<Opportunity> showDialog(Opportunity existing) {
        Dialog<Opportunity> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add opportunity" : "Edit opportunity");
        dialog.setHeaderText(null);
        dialog.getDialogPane().getStylesheets().addAll(getScene().getStylesheets());
        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, save);

        TextField titleField = new TextField(existing == null ? "" : existing.getTitle());
        titleField.setPromptText("e.g. Park Cleanup");
        DatePicker datePicker = new DatePicker(existing == null ? LocalDate.now() : existing.getDate());
        datePicker.setMaxWidth(Double.MAX_VALUE);
        TextField locationField = new TextField(existing == null ? "" : existing.getLocation());
        locationField.setPromptText("Where it takes place");
        TextField durationField = new TextField(existing == null ? "" : existing.getDuration());
        durationField.setPromptText("e.g. 2 hours");
        Spinner<Integer> recommended = new Spinner<>(1, 500,
                existing == null ? 5 : existing.getRecommendedVolunteers());
        recommended.setEditable(true);
        recommended.setMaxWidth(Double.MAX_VALUE);

        GridPane form = new GridPane();
        form.setHgap(16);
        form.setVgap(14);
        form.setPadding(new Insets(8, 0, 0, 0));
        form.addRow(0, Ui.label("Title", "form-label"), titleField);
        form.addRow(1, Ui.label("Date", "form-label"), datePicker);
        form.addRow(2, Ui.label("Location", "form-label"), locationField);
        form.addRow(3, Ui.label("Duration", "form-label"), durationField);
        form.addRow(4, Ui.label("Volunteers needed", "form-label"), recommended);
        titleField.setPrefWidth(320);
        dialog.getDialogPane().setContent(form);

        dialog.getDialogPane().lookupButton(save).disableProperty().bind(
                titleField.textProperty().isEmpty().or(datePicker.valueProperty().isNull()));

        dialog.setResultConverter(button -> {
            if (button != save) return null;
            Opportunity o = existing != null ? existing
                    : new Opportunity("", LocalDate.now(), "", "", 1);
            o.setTitle(titleField.getText().trim());
            o.setDate(datePicker.getValue());
            o.setLocation(locationField.getText().trim());
            o.setDuration(durationField.getText().trim());
            o.setRecommendedVolunteers(recommended.getValue());
            return o;
        });
        return dialog.showAndWait();
    }

    private static TableColumn<Opportunity, String> column(String title, double width,
                                                           Function<Opportunity, String> value) {
        TableColumn<Opportunity, String> c = new TableColumn<>(title);
        c.setPrefWidth(width);
        c.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return c;
    }
}
