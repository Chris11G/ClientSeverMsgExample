package org.example.clientsevermsgexample;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/** Small helper shared by ClientView and ServerView to draw chat bubbles. */
public final class ChatBubbles {

    private ChatBubbles() { }

    /** Message I sent: right side, blue bubble. */
    public static void addSent(VBox box, String msg) {
        add(box, msg, Pos.CENTER_RIGHT,
                "-fx-background-color: #0b84ff; -fx-background-radius: 14;", "#ffffff");
    }

    /** Message I received: left side, grey bubble. */
    public static void addReceived(VBox box, String msg) {
        add(box, msg, Pos.CENTER_LEFT,
                "-fx-background-color: #e5e5ea; -fx-background-radius: 14;", "#000000");
    }

    /** Status line (connected / disconnected...), centred and grey. */
    public static void addStatus(VBox box, String msg) {
        Platform.runLater(() -> {
            Label l = new Label(msg);
            l.setStyle("-fx-text-fill: #888888; -fx-font-size: 11;");
            HBox row = new HBox(l);
            row.setAlignment(Pos.CENTER);
            row.setPadding(new Insets(4));
            box.getChildren().add(row);
        });
    }

    private static void add(VBox box, String msg, Pos side, String bubbleStyle, String textColor) {
        // UI changes must happen on the JavaFX thread (messages arrive on a socket thread)
        Platform.runLater(() -> {
            Text text = new Text(msg);
            text.setStyle("-fx-fill: " + textColor + "; -fx-font-size: 13;");
            TextFlow bubble = new TextFlow(text);
            bubble.setStyle(bubbleStyle);
            bubble.setPadding(new Insets(6, 10, 6, 10));
            bubble.setMaxWidth(260);

            HBox row = new HBox(bubble);
            row.setAlignment(side);
            row.setPadding(new Insets(4, 8, 4, 8));
            box.getChildren().add(row);
        });
    }

    /** Keep the scroll pane pinned to the newest message. */
    public static void autoScroll(VBox box, ScrollPane sp) {
        box.heightProperty().addListener((obs, oldV, newV) -> sp.setVvalue(1.0));
    }
}
