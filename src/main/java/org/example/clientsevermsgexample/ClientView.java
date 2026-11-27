package org.example.clientsevermsgexample;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.ResourceBundle;

/** Controller for client-view.fxml — User 1 (the client side of the chat). */
public class ClientView implements Initializable {

    @FXML private Button button_send;
    @FXML private TextField tf_message;
    @FXML private ScrollPane sp_main;
    @FXML private VBox vbox_messages;

    private ChatConnection connection;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        ChatBubbles.autoScroll(vbox_messages, sp_main);

        connection = new ChatConnection(
                msg -> ChatBubbles.addReceived(vbox_messages, msg),
                status -> ChatBubbles.addStatus(vbox_messages, status));
        connection.connectToServer();

        button_send.setOnAction(e -> sendMessage());
        tf_message.setOnAction(e -> sendMessage()); // Enter key also sends
    }

    private void sendMessage() {
        String msg = tf_message.getText().trim();
        if (msg.isEmpty()) return;
        if (connection.send(msg)) {
            ChatBubbles.addSent(vbox_messages, msg);
            tf_message.clear();
        } else {
            ChatBubbles.addStatus(vbox_messages, "Not connected yet - start User 2 first.");
        }
    }

    /** Called when the window is closed. */
    public void shutdown() {
        connection.close();
    }
}
