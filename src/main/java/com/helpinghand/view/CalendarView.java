package com.helpinghand.view;

import com.helpinghand.model.DataStore;
import com.helpinghand.model.Opportunity;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/** Month calendar that shows each opportunity on its date. */
public class CalendarView extends VBox {

    private static final String[] CHIP_COLORS = {"chip-blue", "chip-green", "chip-yellow", "chip-red"};
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMMM yyyy");

    private final DataStore data;
    private final GridPane grid = new GridPane();
    private final Label monthLabel = new Label();
    private YearMonth month = YearMonth.now();

    public CalendarView(DataStore data) {
        this.data = data;

        monthLabel.getStyleClass().add("month-label");
        Button prev = Ui.secondary("Previous");
        Button today = Ui.secondary("Today");
        Button next = Ui.secondary("Next");
        prev.setOnAction(e -> { month = month.minusMonths(1); render(); });
        next.setOnAction(e -> { month = month.plusMonths(1); render(); });
        today.setOnAction(e -> { month = YearMonth.now(); render(); });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox toolbar = new HBox(8, monthLabel, spacer, prev, today, next);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("toolbar");

        // 7 equal columns; rows share the remaining height
        for (int i = 0; i < 7; i++) {
            ColumnConstraints c = new ColumnConstraints();
            c.setPercentWidth(100.0 / 7);
            grid.getColumnConstraints().add(c);
        }
        grid.getStyleClass().add("calendar");
        VBox.setVgrow(grid, Priority.ALWAYS);

        getChildren().addAll(Ui.header("Calendar", "Every opportunity, by date"), toolbar, grid);
        setSpacing(20);
        render();
    }

    private void render() {
        monthLabel.setText(month.format(MONTH));
        grid.getChildren().clear();
        grid.getRowConstraints().clear();

        // weekday headings, starting on Sunday
        RowConstraints headRow = new RowConstraints();
        grid.getRowConstraints().add(headRow);
        for (int col = 0; col < 7; col++) {
            DayOfWeek d = DayOfWeek.SUNDAY.plus(col);
            Label h = new Label(d.getDisplayName(TextStyle.SHORT, Locale.US).toUpperCase());
            h.getStyleClass().add("weekday");
            h.setMaxWidth(Double.MAX_VALUE);
            grid.add(h, col, 0);
        }

        int offset = month.atDay(1).getDayOfWeek().getValue() % 7; // Sunday = 0
        int days = month.lengthOfMonth();
        int weeks = (int) Math.ceil((offset + days) / 7.0);
        for (int w = 0; w < weeks; w++) {
            RowConstraints r = new RowConstraints();
            r.setVgrow(Priority.ALWAYS);
            grid.getRowConstraints().add(r);
        }

        LocalDate now = LocalDate.now();
        for (int cell = 0; cell < weeks * 7; cell++) {
            int dayNum = cell - offset + 1;
            VBox box = new VBox(4);
            box.getStyleClass().add("day-cell");
            box.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
            box.setMinHeight(70);

            if (dayNum >= 1 && dayNum <= days) {
                LocalDate date = month.atDay(dayNum);
                Label num = new Label(String.valueOf(dayNum));
                num.getStyleClass().add("day-number");
                if (date.equals(now)) num.getStyleClass().add("today");
                box.getChildren().add(num);

                data.getOpportunities().stream()
                        .filter(o -> o.getDate().equals(date))
                        .forEach(o -> box.getChildren().add(chip(o)));
            } else {
                box.getStyleClass().add("day-empty");
            }
            grid.add(box, cell % 7, cell / 7 + 1);
        }
    }

    /** Small label for an opportunity inside a day cell; hover for details. */
    private Label chip(Opportunity o) {
        Label chip = new Label(o.getTitle());
        chip.getStyleClass().addAll("event-chip", CHIP_COLORS[Math.floorMod(o.getTitle().hashCode(), CHIP_COLORS.length)]);
        chip.setMaxWidth(Double.MAX_VALUE);
        Tooltip tip = new Tooltip(o.getTitle() + "\n" + o.getLocation() + "  ·  " + o.getDuration()
                + "\n" + o.getStaffingText() + " volunteers confirmed");
        tip.setShowDelay(Duration.millis(150));
        chip.setTooltip(tip);
        return chip;
    }
}
