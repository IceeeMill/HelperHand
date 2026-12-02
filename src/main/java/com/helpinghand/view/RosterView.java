package com.helpinghand.view;

import com.helpinghand.model.DataStore;
import com.helpinghand.model.Volunteer;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Optional;

/** Roster of volunteers with a lookup (search) box. */
public class RosterView extends VBox {

    private final DataStore data;
    private final TableView<Volunteer> table = new TableView<>();

    public RosterView(DataStore data) {
        this.data = data;

        TextField search = Ui.search("Look up by name, phone, email, or day");
        FilteredList<Volunteer> filtered = new FilteredList<>(data.getVolunteers(), v -> true);
        search.textProperty().addListener((obs, old, text) -> filtered.setPredicate(v -> matches(v, text)));

        Button add = Ui.primary("Add volunteer");
        Button edit = Ui.secondary("Edit");
        Button remove = Ui.secondary("Remove");
        edit.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());
        remove.disableProperty().bind(table.getSelectionModel().selectedItemProperty().isNull());

        add.setOnAction(e -> showDialog(null).ifPresent(v -> data.getVolunteers().add(v)));
        edit.setOnAction(e -> editSelected());
        remove.setOnAction(e -> removeSelected());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox toolbar = new HBox(8, search, spacer, edit, remove, add);
        toolbar.getStyleClass().add("toolbar");

        TableColumn<Volunteer, String> name = column("Name", 240, v -> v.getName());
        TableColumn<Volunteer, String> phone = column("Phone", 180, v -> v.getPhone());
        TableColumn<Volunteer, String> email = column("Email", 220, v -> v.getEmail());
        TableColumn<Volunteer, String> avail = column("Availability", 240, v -> v.getAvailabilityText());
        table.getColumns().addAll(name, phone, email, avail);
        table.setItems(filtered);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No volunteers match your search."));
        table.setRowFactory(tv -> {
            TableRow<Volunteer> row = new TableRow<>();
            row.setOnMouseClicked(e -> { if (e.getClickCount() == 2 && !row.isEmpty()) editSelected(); });
            return row;
        });
        VBox.setVgrow(table, Priority.ALWAYS);

        getChildren().addAll(
                Ui.header("Volunteers", data.getVolunteers().size() + " people on the roster"),
                toolbar, table);
        setSpacing(20);
    }

    private static boolean matches(Volunteer v, String text) {
        if (text == null || text.isBlank()) return true;
        String q = text.trim().toLowerCase();
        return v.getName().toLowerCase().contains(q)
                || v.getPhone().toLowerCase().contains(q)
                || v.getEmail().toLowerCase().contains(q)
                || v.getAvailabilityText().toLowerCase().contains(q);
    }

    private void editSelected() {
        Volunteer v = table.getSelectionModel().getSelectedItem();
        if (v != null) showDialog(v).ifPresent(x -> table.refresh());
    }

    private void removeSelected() {
        Volunteer v = table.getSelectionModel().getSelectedItem();
        if (v == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Remove " + v.getName() + " from the roster? They will also be removed from any opportunities.",
                ButtonType.CANCEL, ButtonType.OK);
        confirm.setHeaderText(null);
        confirm.setTitle("Remove volunteer");
        confirm.showAndWait().filter(b -> b == ButtonType.OK).ifPresent(b -> data.removeVolunteer(v));
    }

    /** Add (existing == null) or edit a volunteer. Returns the saved volunteer. */
    private Optional<Volunteer> showDialog(Volunteer existing) {
        Dialog<Volunteer> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add volunteer" : "Edit volunteer");
        dialog.setHeaderText(null);
        dialog.getDialogPane().getStylesheets().addAll(getScene().getStylesheets());
        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CANCEL, save);

        TextField nameField = new TextField(existing == null ? "" : existing.getName());
        nameField.setPromptText("Full name");
        TextField phoneField = new TextField(existing == null ? "" : existing.getPhone());
        phoneField.setPromptText("(954) 555-0100");
        TextField emailField = new TextField(existing == null ? "" : existing.getEmail());
        emailField.setPromptText("name@example.com");

        HBox days = new HBox(6);
        EnumSet<DayOfWeek> chosen = EnumSet.noneOf(DayOfWeek.class);
        if (existing != null) chosen.addAll(existing.getAvailability());
        for (DayOfWeek d : DayOfWeek.values()) {
            ToggleButton t = new ToggleButton(d.getDisplayName(TextStyle.SHORT, Locale.US));
            t.getStyleClass().add("day-toggle");
            t.setSelected(chosen.contains(d));
            t.selectedProperty().addListener((o, was, on) -> { if (on) chosen.add(d); else chosen.remove(d); });
            days.getChildren().add(t);
        }

        GridPane form = new GridPane();
        form.setHgap(16);
        form.setVgap(14);
        form.setPadding(new Insets(8, 0, 0, 0));
        form.addRow(0, Ui.label("Name", "form-label"), nameField);
        form.addRow(1, Ui.label("Phone", "form-label"), phoneField);
        form.addRow(2, Ui.label("Email", "form-label"), emailField);
        form.addRow(3, Ui.label("Available", "form-label"), days);
        nameField.setPrefWidth(320);
        dialog.getDialogPane().setContent(form);

        dialog.getDialogPane().lookupButton(save).disableProperty()
                .bind(nameField.textProperty().isEmpty());

        dialog.setResultConverter(button -> {
            if (button != save) return null;
            String n = nameField.getText().trim();
            String p = phoneField.getText().trim();
            Volunteer v = existing != null ? existing : new Volunteer(n, p, chosen);
            v.setEmail(emailField.getText().trim());
            if (existing == null) return v;
            existing.setName(n);
            existing.setPhone(p);
            existing.setAvailability(chosen);
            return existing;
        });
        nameField.requestFocus();
        return dialog.showAndWait();
    }

    private static TableColumn<Volunteer, String> column(String title, double width,
                                                         java.util.function.Function<Volunteer, String> value) {
        TableColumn<Volunteer, String> c = new TableColumn<>(title);
        c.setPrefWidth(width);
        c.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return c;
    }
}
