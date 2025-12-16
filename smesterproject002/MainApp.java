
package org.example.smesterproject002;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.ArrayList;
import java.util.List;

public class MainApp extends Application {

    public static List<User> users = new ArrayList<>();
    public static List<Product> products = new ArrayList<>();
    public static List<Order> orders = new ArrayList<>();

    private Stage primaryStage;

    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        DataStore.loadData(users, products, orders);

        showSplashScreen();
        stage.show();
    }

    @Override
    public void stop() {
        DataStore.saveData(users, products, orders);
    }

    //  SPLASH SCREEN
    private void showSplashScreen() {
        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: darkslategray;");

        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);

        Label title = new Label("Farm-to-Table");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 40));
        title.setTextFill(Color.LIGHTGREEN);

        Label subtitle = new Label("Management System");
        subtitle.setFont(Font.font("Segoe UI", 20));
        subtitle.setTextFill(Color.WHITE);

        ProgressIndicator loader = new ProgressIndicator();
        loader.setStyle(" -fx-progress-color: lightgreen;");

        content.getChildren().addAll(title, subtitle, loader);
        root.getChildren().add(content);

        Scene scene = new Scene(root, 900, 600);
        primaryStage.setScene(scene);

        PauseTransition delay = new PauseTransition(Duration.seconds(2));
        delay.setOnFinished(e -> showLogin());
        delay.play();
    }

    // LOGIN SCREEN
    private void showLogin() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, darkslategray, cadetblue);");

        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));
        card.setMaxWidth(350);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 10, 0, 0, 5);");

        Label title = new Label("System Login");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        title.setTextFill(Color.DARKSLATEGRAY);

        TextField userF = new TextField(); userF.setPromptText("Username"); styleField(userF);
        PasswordField passF = new PasswordField(); passF.setPromptText("Password"); styleField(passF);

        Button loginBtn = new Button("LOGIN");
        styleButton(loginBtn, "mediumseagreen");

        Button signBtn = new Button("Create Account");
        signBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: dogerblue; -fx-font-weight: bold; -fx-cursor: hand;");

        //  LOGIN ACTION
        loginBtn.setOnAction(e -> {
            User u = users.stream().filter(user -> user.getUsername().equals(userF.getText())
                    && user.checkPassword(passF.getText())).findFirst().orElse(null);

            if(u != null) {
                try {
                    // Try to open dashboard
                    new FarmDashboard(u).start(primaryStage);
                } catch (Exception ex) {
                    // IF IT CRASHES, SHOW WHY
                    ex.printStackTrace(); // Print to console
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Error");
                    alert.setHeaderText("Dashboard failed to open");
                    alert.setContentText("Error: " + ex.getMessage() + "\nTry deleting farm_full_data.ser file.");
                    alert.show();
                }
            } else {
                NotificationSystem.sendAlert(null, "Invalid Credentials");
            }
        });

        signBtn.setOnAction(e -> showSignup());

        card.getChildren().addAll(title, new Label("Please sign in to continue"), userF, passF, loginBtn, signBtn);
        root.getChildren().add(card);
        primaryStage.setScene(new Scene(root, 900, 600));
    }

    //  SIGNUP SCREEN
    private void showSignup() {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, teal, lightgreen);");

        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));
        card.setMaxWidth(400);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 10, 0, 0, 5);");

        Label title = new Label("Register");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));

        TextField name = new TextField(); name.setPromptText("Full Name"); styleField(name);
        TextField id = new TextField(); id.setPromptText("ID / CNIC"); styleField(id);
        TextField contact = new TextField(); contact.setPromptText("Contact Info"); styleField(contact);
        TextField user = new TextField(); user.setPromptText("Set Username"); styleField(user);
        PasswordField pass = new PasswordField(); pass.setPromptText("Set Password"); styleField(pass);

        ComboBox<String> role = new ComboBox<>();
        role.getItems().addAll("Farmer", "Buyer");
        role.setPromptText("Select Role");
        role.setMaxWidth(Double.MAX_VALUE);

        ComboBox<SubscriptionPlan> sub = new ComboBox<>();
        sub.getItems().addAll(SubscriptionPlan.values());
        sub.setPromptText("Subscription Plan");
        sub.setMaxWidth(Double.MAX_VALUE);
        sub.setVisible(false);

        role.setOnAction(e -> sub.setVisible(role.getValue() != null && role.getValue().equals("Buyer")));

        Button regBtn = new Button("REGISTER");
        styleButton(regBtn, "dodgerblue");

        Button backBtn = new Button("Back to Login");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: gray;");

        regBtn.setOnAction(e -> {
            if(role.getValue() == null) return;
            try {
                User newUser;
                if(role.getValue().equals("Farmer")) {
                    newUser = new Farmer(name.getText(), id.getText(), contact.getText(), user.getText(), pass.getText());
                } else {
                    newUser = new Buyer(name.getText(), id.getText(), contact.getText(), user.getText(), pass.getText(), sub.getValue());
                }
                users.add(newUser);
                DataStore.saveData(users, products, orders);
                NotificationSystem.sendAlert(null, "Account Created! Please Login.");
                showLogin();
            } catch (Exception ex) {
                NotificationSystem.sendAlert(null, "Please fill all fields!");
            }
        });

        backBtn.setOnAction(e -> showLogin());
        card.getChildren().addAll(title, name, id, contact, user, pass, role, sub, regBtn, backBtn);
        root.getChildren().add(card);
        primaryStage.setScene(new Scene(root, 900, 600));
    }

    private void styleField(TextField tf) {
        tf.setStyle("-fx-background-color: gainsboro ; -fx-background-radius: 5; -fx-padding: 10;");
    }

    private void styleButton(Button btn, String colorHex) {
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle("-fx-background-color: " + colorHex + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-padding: 10; -fx-cursor: hand;");
    }
}