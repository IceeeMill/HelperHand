package com.helpinghand.view;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;

/** Main page: the Helping Hand name with a big logo. */
public class HomeView extends StackPane {

    public HomeView() {
        Label name = new Label("Helping Hand");
        name.getStyleClass().add("hero-title");

        Label tagline = new Label("Recruit, organize, and manage volunteers for community service.");
        tagline.getStyleClass().add("hero-subtitle");

        VBox content = new VBox(28, logo(), name, tagline);
        content.setAlignment(Pos.CENTER);
        getChildren().add(content);
        getStyleClass().add("home");
    }

    /** An open hand drawn from rounded bars, holding a small heart. */
    private Group logo() {
        Group hand = new Group();

        // four fingers
        double[] heights = {78, 92, 88, 72};
        for (int i = 0; i < heights.length; i++) {
            Rectangle finger = new Rectangle(i * 28, 100 - heights[i], 22, heights[i] + 20);
            finger.setArcWidth(22);
            finger.setArcHeight(22);
            finger.getStyleClass().add("logo-ink");
            hand.getChildren().add(finger);
        }

        // palm
        Rectangle palm = new Rectangle(0, 80, 106, 96);
        palm.setArcWidth(48);
        palm.setArcHeight(48);
        palm.getStyleClass().add("logo-ink");

        // thumb
        Rectangle thumb = new Rectangle(-30, 92, 24, 76);
        thumb.setArcWidth(24);
        thumb.setArcHeight(24);
        thumb.setRotate(-38);
        thumb.getStyleClass().add("logo-ink");

        // heart in the palm
        SVGPath heart = new SVGPath();
        heart.setContent("M 0 6 C 0 -2 10 -4 13 3 C 16 -4 26 -2 26 6 C 26 14 18 19 13 24 C 8 19 0 14 0 6 Z");
        heart.setLayoutX(40);
        heart.setLayoutY(114);
        heart.getStyleClass().add("logo-heart");

        hand.getChildren().addAll(palm, thumb, heart);

        // pale circle behind the hand
        StackPane badge = new StackPane(hand);
        badge.getStyleClass().add("logo-badge");
        badge.setMinSize(240, 240);
        badge.setMaxSize(240, 240);
        return new Group(badge);
    }
}
