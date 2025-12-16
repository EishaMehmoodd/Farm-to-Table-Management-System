package org.example.smesterproject002;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.text.TextFlow;

public class NotificationSystem {

    public static TextFlow guiNotifications;

    public static void sendAlert(User user, String message) {
        System.out.println(">>> NOTIFICATION: " + message);


        if (user != null) {
            user.addNotification(message);
        }

        // . Show Popup
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("New Notification");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.show();
        });
    }
}