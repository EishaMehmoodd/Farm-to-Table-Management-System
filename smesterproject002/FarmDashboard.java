package org.example.smesterproject002;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class FarmDashboard {
    private User currentUser;
    private String primaryColor;

    // UI Layout Components
    private BorderPane mainLayout;
    private StackPane contentArea;
    private Button notifBtn;
    private int unreadCount = 0;

    // UI Elements
    private ListView<String> notificationListView;
    private TableView<Product> productsTable;
    private TableView<Order> ordersTable;
    private ComboBox<String> feedbackProductCombo;

    public FarmDashboard(User user) {
        this.currentUser = user;
        if (currentUser instanceof Farmer) {
            primaryColor = "green"; // Green
        } else {
            primaryColor = "blue"; // Blue
        }

        try {
            if (currentUser.getNotificationLog() != null) {
                unreadCount = currentUser.getNotificationLog().size();
            }
        } catch (Exception e) { unreadCount = 0; }
    }

    public void start(Stage stage) {
        mainLayout = new BorderPane();
        mainLayout.setStyle("-fx-background-color: lightgray;");

        // --- HEADER ---
        HBox header = new HBox(20);
        header.setPadding(new Insets(10, 20, 10, 20));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: white; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 0, 2, 0, 0);");

        Label title = new Label("Farm Management");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        title.setTextFill(Color.web(primaryColor));

        Label userLbl = new Label("Welcome, " + currentUser.getName());
        userLbl.setFont(Font.font("Segoe UI", 14));

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);

        notifBtn = new Button("🔔 " + unreadCount);
        notifBtn.setStyle("-fx-background-color: red; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 15;");
        notifBtn.setOnAction(e -> {
            loadView(createNotificationView());
            unreadCount = 0;
            updateNotifBadge();
        });

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: gray; -fx-text-fill: white;");
        logoutBtn.setOnAction(e -> {
            DataStore.saveData(MainApp.users, MainApp.products, MainApp.orders);
            new MainApp().start(stage);
        });

        header.getChildren().addAll(title, spacer, userLbl, notifBtn, logoutBtn);
        mainLayout.setTop(header);

        // --- SIDEBAR ---
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(20, 10, 20, 10));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: " + primaryColor + ";");

        Button btnProd = createSidebarButton(currentUser instanceof Farmer ? "My Inventory" : "Marketplace");
        Button btnOrder = createSidebarButton("Orders");
        Button btnAnalytics = createSidebarButton("Analytics");

        sidebar.getChildren().addAll(btnProd, btnOrder, btnAnalytics);

        if(currentUser instanceof Buyer) {
            Button btnFeedback = createSidebarButton("Give Feedback");
            sidebar.getChildren().add(btnFeedback);
            btnFeedback.setOnAction(e -> loadView(createFeedbackView()));
        }

        btnProd.setOnAction(e -> loadView(createProductView()));
        btnOrder.setOnAction(e -> {
            if(currentUser instanceof Buyer) loadView(createBuyerOrderView());
            else loadView(createFarmerOrderView());
        });
        btnAnalytics.setOnAction(e -> loadView(createAnalyticsView()));

        mainLayout.setLeft(sidebar);

        // --- CONTENT AREA ---
        contentArea = new StackPane();
        contentArea.setPadding(new Insets(20));
        mainLayout.setCenter(contentArea);

        loadView(createProductView());

        if(currentUser instanceof Farmer) {
            HBox bottom = new HBox();
            bottom.setPadding(new Insets(10));
            bottom.setStyle("-fx-background-color: darkslategray;");
            bottom.setAlignment(Pos.CENTER_RIGHT);
            Label earn = new Label("TOTAL REVENUE: PKR " + String.format("%.2f", ((Farmer)currentUser).getTotalEarnings()));
            earn.setTextFill(Color.LIGHTGREEN);
            earn.setFont(Font.font("Consolas", FontWeight.BOLD, 18));
            bottom.getChildren().add(earn);
            mainLayout.setBottom(bottom);
        }

        stage.setScene(new Scene(mainLayout, 1100, 720));
        stage.setTitle("Farm System - " + currentUser.getName());
        stage.centerOnScreen();
        stage.show();
    }

    // --- HELPER METHODS ---
    private void loadView(Region view) {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(view);
    }

    private void updateNotifBadge() {
        try {
            if (currentUser.getNotificationLog() != null) {
                unreadCount = currentUser.getNotificationLog().size();
                notifBtn.setText("🔔 " + unreadCount);
            }
        } catch (Exception ignored) {}
    }


    // --- PRODUCT VIEW (Updated: Added Season Selection) ---
    private VBox createProductView() {
        VBox box = new VBox(15);
        Label header = new Label(currentUser instanceof Farmer ? "Manage Inventory" : "Marketplace");
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));

        productsTable = new TableView<>();
        productsTable.getColumns().addAll(
                createColumn("Product Name", Product::getName),
                createColumn("Price (PKR)", p -> String.format("%.2f", p.getBasePrice())),
                createColumn("Stock", p -> String.valueOf(p.getQuantity())),
                // --- NEW: Display Season ---
                createColumn("Season", Product::getPreferredSeason), // Make sure Product has getPreferredSeason() getter
                createColumn("Farmer", p -> getFarmerName(p.getFarmerUsername())),
                createColumn("Contact", p -> getFarmerContact(p.getFarmerUsername())),
                createColumn("Rating", p -> getAverageRatingStars(p))
        );
        refreshProductTable();

        box.getChildren().addAll(header, productsTable);

        if(currentUser instanceof Farmer) {
            HBox form = new HBox(10);
            TextField name = new TextField(); name.setPromptText("Name");
            TextField price = new TextField(); price.setPromptText("Price");
            TextField qty = new TextField(); qty.setPromptText("Qty");

            // --- NEW: Season Dropdown ---
            ComboBox<String> seasonCombo = new ComboBox<>();
            seasonCombo.getItems().addAll("Summer", "Winter", "Spring", "Autumn", "All Year");
            seasonCombo.setPromptText("Season");

            Button add = new Button("Add Product");
            add.setStyle("-fx-background-color: "+primaryColor+"; -fx-text-fill: white;");

            add.setOnAction(e -> {
                try {
                    // Check if season is selected
                    if(seasonCombo.getValue() == null) {
                        NotificationSystem.sendAlert(currentUser, "Please select a season!");
                        return;
                    }

                    Product p = new Product(name.getText(), Double.parseDouble(price.getText()),
                            Integer.parseInt(qty.getText()),
                            seasonCombo.getValue(), // <-- Use Selected Season
                            currentUser.getUsername());

                    MainApp.products.add(p);
                    saveAndRefresh();

                    name.clear(); price.clear(); qty.clear(); seasonCombo.setValue(null);
                    NotificationSystem.sendAlert(currentUser, "Product Added!");
                } catch(Exception ex) { NotificationSystem.sendAlert(currentUser, "Invalid Input"); }
            });
            form.getChildren().addAll(name, price, qty, seasonCombo, add);
            box.getChildren().add(form);
        }
        return box;
    }

    // --- . BUYER ORDER VIEW ---
    private VBox createBuyerOrderView() {
        VBox layout = new VBox(15);
        Label header = new Label("Place Order");
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));

        ComboBox<String> productCombo = new ComboBox<>();
        productCombo.setPromptText("1. Select Product");
        MainApp.products.stream().map(Product::getName).distinct().forEach(name -> productCombo.getItems().add(name));

        ComboBox<String> farmerSelectionCombo = new ComboBox<>();
        farmerSelectionCombo.setPromptText("2. Select Farmer");

        productCombo.setOnAction(e -> {
            farmerSelectionCombo.getItems().clear();
            String selectedProd = productCombo.getValue();
            if(selectedProd != null) {
                MainApp.products.stream()
                        .filter(p -> p.getName().equals(selectedProd) && p.getQuantity() > 0)
                        .forEach(p -> {
                            String fName = getFarmerName(p.getFarmerUsername());
                            String itemLabel = fName + " (Price: " + p.getBasePrice() + " | Stock: " + p.getQuantity() + ") - " + p.getFarmerUsername();
                            farmerSelectionCombo.getItems().add(itemLabel);
                        });
            }
        });

        TextField qtyField = new TextField(); qtyField.setPromptText("3. Quantity");
        ComboBox<String> delCombo = new ComboBox<>(); delCombo.getItems().addAll("Drone", "Truck"); delCombo.setPromptText("4. Delivery");

        Button btn = new Button("Confirm Order");
        btn.setStyle("-fx-background-color: orange; -fx-text-fill: white; -fx-font-weight: bold;");

        btn.setOnAction(e -> {
            try {
                String pName = productCombo.getValue();
                String farmerString = farmerSelectionCombo.getValue();

                if(pName == null || farmerString == null || qtyField.getText().isEmpty()) {
                    NotificationSystem.sendAlert(currentUser, "Fill all fields!"); return;
                }

                String fUsername = farmerString.substring(farmerString.lastIndexOf("- ") + 2);
                Product finalProduct = MainApp.products.stream().filter(p -> p.getName().equals(pName) && p.getFarmerUsername().equals(fUsername)).findFirst().orElse(null);

                if(finalProduct != null) {
                    Farmer finalFarmer = (Farmer) MainApp.users.stream().filter(u -> u instanceof Farmer && u.getUsername().equals(fUsername)).findFirst().orElse(null);
                    if(finalFarmer != null) {
                        int q = Integer.parseInt(qtyField.getText());
                        if(q > finalProduct.getQuantity()) { NotificationSystem.sendAlert(currentUser, "Not enough stock"); return; }

                        Deliverable d = delCombo.getValue().equals("Drone") ? new DroneDelivery() : new Logistics();
                        Order o = new Order((Buyer)currentUser, finalProduct, q, finalFarmer, d);
                        o.processOrder("Summer", "None");

                        MainApp.orders.add(o);
                        NotificationSystem.sendAlert(currentUser, "Order Placed!");

                        try {
                            finalFarmer.addNotification("NEW ORDER: Sold " + q + " x " + pName);
                            finalFarmer.checkInventoryForWaste(MainApp.products);
                        } catch (Exception ignored) {}

                        saveAndRefresh();
                        productCombo.setValue(null); farmerSelectionCombo.getItems().clear(); qtyField.clear();
                    }
                }
            } catch(Exception ex) { NotificationSystem.sendAlert(currentUser, "Error placing order"); }
        });

        // --- HISTORY TABLE ---
        ordersTable = new TableView<>();
        ordersTable.getColumns().addAll(
                createColumn("Product", o -> o.product.getName()),
                createColumn("Farmer", o -> o.farmer.getName()),
                createColumn("Qty", o -> String.valueOf(o.quantity)),
                createColumn("My Plan", o -> o.buyer.getSubscriptionPlan() != null ? o.buyer.getSubscriptionPlan().planName : "Free"),
                createColumn("Discount Saved", o -> {
                    double originalPrice = o.product.getBasePrice() * o.quantity;
                    double paid = o.getTotalPaid();
                    return String.format("%.2f", originalPrice - paid);
                }),
                createColumn("Total Paid", o -> String.format("%.2f", o.getTotalPaid())),
                createColumn("Rating", o -> o.getRating() > 0 ? o.getRating() + " ⭐" : "-")
        );
        refreshOrderTable();

        layout.getChildren().addAll(header, new HBox(10, productCombo, farmerSelectionCombo, qtyField, delCombo, btn), new Separator(), new Label("My Orders"), ordersTable);
        return layout;
    }

    // --- 3. FARMER ORDER VIEW ---
    private VBox createFarmerOrderView() {
        VBox box = new VBox(15);
        Label header = new Label("Incoming Orders");
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));

        ordersTable = new TableView<>();
        ordersTable.getColumns().addAll(
                createColumn("Buyer Name", o -> o.buyer.getName()),
                createColumn("Product", o -> o.product.getName()),
                createColumn("Qty", o -> String.valueOf(o.quantity)),
                createColumn("Earnings", o -> String.format("%.2f", o.getTotalPaid())),
                createColumn("Customer Review", o -> o.getReview().isEmpty() ? "No Review" : o.getRating() + "⭐: " + o.getReview())
        );
        refreshOrderTable();
        box.getChildren().addAll(header, ordersTable);
        return box;
    }

    // --- . FEEDBACK VIEW ---
    private VBox createFeedbackView() {
        VBox box = new VBox(15);
        Label header = new Label("Feedback");
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));

        feedbackProductCombo = new ComboBox<>();
        updateFeedbackCombo();
        feedbackProductCombo.setPromptText("Select Purchased Product");

        TextArea txt = new TextArea(); txt.setPromptText("Review..."); txt.setPrefHeight(80);
        Slider rate = new Slider(1, 5, 5); rate.setShowTickLabels(true); rate.setMajorTickUnit(1); rate.setSnapToTicks(true);
        Button submit = new Button("Submit Feedback");
        submit.setStyle("-fx-background-color: "+primaryColor+"; -fx-text-fill: white;");

        submit.setOnAction(e -> {
            String pName = feedbackProductCombo.getValue();
            if(pName != null) {
                Order o = MainApp.orders.stream()
                        .filter(ord -> ord.buyer.getUsername().equals(currentUser.getUsername()) && ord.product.getName().equals(pName))
                        .findFirst().orElse(null);
                if(o != null) {
                    o.setRating((int)rate.getValue());
                    o.setReview(txt.getText());
                    try { o.farmer.addNotification("FEEDBACK: " + rate.getValue() + " Stars on " + pName); } catch (Exception ignored) {}
                    NotificationSystem.sendAlert(currentUser, "Feedback Sent!");
                    saveAndRefresh();
                    txt.clear();
                }
            }
        });

        box.getChildren().addAll(header, feedbackProductCombo, rate, txt, submit);
        return box;
    }

    // --- . ANALYTICS VIEW ---
    private VBox createAnalyticsView() {
        VBox box = new VBox(15);
        Label header = new Label("Analytics");
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));

        TableView<Product> table = new TableView<>();
        table.getColumns().addAll(
                createColumn("Product", Product::getName),
                createColumn("Farmer", p -> getFarmerName(p.getFarmerUsername())),
                createColumn("Total Units Sold", p -> String.valueOf(p.getTotalUnitsSold()))
        );
        MainApp.products.sort(Comparator.comparingInt(Product::getTotalUnitsSold).reversed());
        table.setItems(FXCollections.observableArrayList(MainApp.products));

        box.getChildren().addAll(header, table);
        return box;
    }

    // --- . NOTIFICATION VIEW ---
    private VBox createNotificationView() {
        VBox box = new VBox(15);
        Label header = new Label("Notifications");
        header.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));

        notificationListView = new ListView<>();
        try {
            if(currentUser.getNotificationLog() != null) {
                notificationListView.setItems(FXCollections.observableArrayList(currentUser.getNotificationLog()));
            }
        } catch (Exception ignored) {}

        Button clear = new Button("Clear History");
        clear.setOnAction(e -> {
            try { currentUser.getNotificationLog().clear(); } catch(Exception ignored) {}
            notificationListView.getItems().clear();
            updateNotifBadge();
        });

        box.getChildren().addAll(header, notificationListView, clear);
        return box;
    }


    private Button createSidebarButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(10, 10, 10, 20));
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14px; -fx-border-width: 0 0 1 0; -fx-border-color: rgba(255,255,255,0.2);");

        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: rgba(255,255,255,0.2); -fx-text-fill: white; -fx-font-size: 14px;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 14px; -fx-border-width: 0 0 1 0; -fx-border-color: rgba(255,255,255,0.2);"));

        return btn;
    }

    private void saveAndRefresh() {
        DataStore.saveData(MainApp.users, MainApp.products, MainApp.orders);
        refreshProductTable();
        refreshOrderTable();
        updateFeedbackCombo();
        updateNotifBadge();
    }

    private void refreshProductTable() {
        if(productsTable == null) return;
        if (currentUser instanceof Farmer) {
            List<Product> myProducts = MainApp.products.stream().filter(p -> p.getFarmerUsername().equals(currentUser.getUsername())).collect(Collectors.toList());
            productsTable.setItems(FXCollections.observableArrayList(myProducts));
        } else {
            productsTable.setItems(FXCollections.observableArrayList(MainApp.products));
        }
    }

    private void refreshOrderTable() {
        if(ordersTable == null) return;
        List<Order> filtered;
        if(currentUser instanceof Farmer) {
            filtered = MainApp.orders.stream().filter(o -> o.farmer.getUsername().equals(currentUser.getUsername())).collect(Collectors.toList());
        } else {
            filtered = MainApp.orders.stream().filter(o -> o.buyer.getUsername().equals(currentUser.getUsername())).collect(Collectors.toList());
        }
        ordersTable.setItems(FXCollections.observableArrayList(filtered));
    }

    private void updateFeedbackCombo() {
        if(feedbackProductCombo != null) {
            feedbackProductCombo.getItems().clear();
            MainApp.orders.stream()
                    .filter(o -> o.buyer.getUsername().equals(currentUser.getUsername()))
                    .map(o -> o.product.getName())
                    .distinct()
                    .forEach(name -> feedbackProductCombo.getItems().add(name));
        }
    }

    private String getFarmerName(String username) {
        User u = MainApp.users.stream().filter(user -> user.getUsername().equals(username)).findFirst().orElse(null);
        return (u != null) ? u.getName() : "Unknown";
    }

    // --- HELPER TO GET CONTACT ---
    private String getFarmerContact(String username) {
        User u = MainApp.users.stream().filter(user -> user.getUsername().equals(username)).findFirst().orElse(null);
        return (u != null) ? u.getContact() : "N/A";
    }

    private String getAverageRatingStars(Product p) {
        List<Order> productOrders = MainApp.orders.stream().filter(o -> o.product.getName().equals(p.getName()) && o.getRating() > 0).collect(Collectors.toList());
        if (productOrders.isEmpty()) return "No Ratings";
        double avg = productOrders.stream().mapToInt(Order::getRating).average().orElse(0.0);
        return String.format("%.1f ⭐ (%d)", avg, productOrders.size());
    }

    private <T> TableColumn<T, String> createColumn(String title, javafx.util.Callback<T, String> mapper) {
        TableColumn<T, String> col = new TableColumn<>(title);
        col.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(mapper.call(c.getValue())));
        return col;
    }
}