package com.example.productinventoryapp;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.Map;

public class ProductInventoryApp extends Application {

    private ListView<String> listView = new ListView<>();
    private PieChart pieChart = new PieChart();
    private Label statusLabel = new Label();

    private TextField nameField = new TextField();
    private TextField stockField = new TextField();
    private TextField soldField = new TextField();

    private ComboBox<String> typeCombo = new ComboBox<>();

    // Map product types to units...........
    private Map<String, String> productUnits = Map.ofEntries(
            Map.entry("Mobile", "units"),
            Map.entry("Laptop", "units"),
            Map.entry("Camera", "units"),
            Map.entry("Television", "units"),
            Map.entry("Headphones", "units"),
            Map.entry("Smart Watch", "units"),
            Map.entry("Rice", "kg"),
            Map.entry("Sugar", "kg"),
            Map.entry("Oil", "litre"),
            Map.entry("Milk", "litre"),
            Map.entry("Flour", "kg"),
            Map.entry("Tea Powder", "kg"),
            Map.entry("Chair", "units"),
            Map.entry("Table", "units"),
            Map.entry("Cupboard", "units"),
            Map.entry("Sofa", "units"),
            Map.entry("Bed", "units"),
            Map.entry("Bookshelf", "units"),
            Map.entry("Pen", "units"),
            Map.entry("Pencil", "units"),
            Map.entry("Notebook", "units"),
            Map.entry("Eraser", "units"),
            Map.entry("Marker", "units")
    );


    @Override
    public void start(Stage stage) {

        /*  HEADING  */
        Label heading = new Label("Product Inventory & Sales Dashboard");
        heading.setTextFill(Color.WHITE);
        heading.setStyle("-fx-background-color:#0A2342; -fx-font-size:20px;");
        heading.setPadding(new Insets(10));
        heading.setMaxWidth(Double.MAX_VALUE);
        heading.setAlignment(javafx.geometry.Pos.CENTER);

        /* TREE VIEW */
        TreeItem<String> root = new TreeItem<>("Products");
        root.setExpanded(true);

        TreeItem<String> electronics = new TreeItem<>("Electronics");
        electronics.getChildren().addAll(
                new TreeItem<>("Mobile"),
                new TreeItem<>("Laptop"),
                new TreeItem<>("Camera"),
                new TreeItem<>("Television"),
                new TreeItem<>("Headphones"),
                new TreeItem<>("Smart Watch")
        );

        TreeItem<String> grocery = new TreeItem<>("Grocery");
        grocery.getChildren().addAll(
                new TreeItem<>("Rice"),
                new TreeItem<>("Sugar"),
                new TreeItem<>("Oil"),
                new TreeItem<>("Milk"),
                new TreeItem<>("Flour"),
                new TreeItem<>("Tea Powder")
        );

        TreeItem<String> furniture = new TreeItem<>("Furniture");
        furniture.getChildren().addAll(
                new TreeItem<>("Chair"),
                new TreeItem<>("Table"),
                new TreeItem<>("Cupboard"),
                new TreeItem<>("Sofa"),
                new TreeItem<>("Bed"),
                new TreeItem<>("Bookshelf")
        );

        TreeItem<String> stationery = new TreeItem<>("Stationery");
        stationery.getChildren().addAll(
                new TreeItem<>("Pen"),
                new TreeItem<>("Pencil"),
                new TreeItem<>("Notebook"),
                new TreeItem<>("Eraser"),
                new TreeItem<>("Marker")
        );

        root.getChildren().addAll(electronics, grocery, furniture, stationery);
        TreeView<String> treeView = new TreeView<>(root);
        treeView.setPrefWidth(220);

        /* COMBO BOX */
        typeCombo.getItems().addAll(
                "Mobile", "Laptop", "Camera", "Television", "Headphones", "Smart Watch",
                "Rice", "Sugar", "Oil", "Milk", "Flour", "Tea Powder",
                "Chair", "Table", "Cupboard", "Sofa", "Bed", "Bookshelf",
                "Pen", "Pencil", "Notebook", "Eraser", "Marker"
        );
        typeCombo.setPromptText("Select Product Type");


        typeCombo.setOnAction(e -> {
            String type = typeCombo.getValue();
            String unit = productUnits.getOrDefault(type, "units");
            stockField.setPromptText("Stock Quantity (" + unit + ")");
            soldField.setPromptText("Sold Quantity (" + unit + ")");
        });

        // TreeView selection -> populate ComboBox
        treeView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if(newVal != null && newVal.isLeaf()) {
                typeCombo.setValue(newVal.getValue());
                String unit = productUnits.getOrDefault(newVal.getValue(), "units");
                stockField.setPromptText("Stock Quantity (" + unit + ")");
                soldField.setPromptText("Sold Quantity (" + unit + ")");
            }
        });

        /*  TEXT FIELDS  */
        nameField.setPromptText("Product Name");
        stockField.setPromptText("Stock Quantity");
        soldField.setPromptText("Sold Quantity");

        /* BUTTONS */
        Button addBtn = new Button("Add Product");
        Button removeBtn = new Button("Remove Product");
        Button clearBtn = new Button("Clear Fields");
        Button chartBtn = new Button("Show Pie Chart");

        addBtn.setOnAction(e -> addProduct());
        removeBtn.setOnAction(e -> removeProduct());
        clearBtn.setOnAction(e -> clearFields());
        chartBtn.setOnAction(e -> showChart());
        listView.setOnMouseClicked(e -> showChart());

        statusLabel.setTextFill(Color.BLUE);

        /*LAYOUT*/
        VBox left = new VBox(10, new Label("Categories"), treeView);
        left.setPadding(new Insets(10));

        VBox center = new VBox(10,
                new Label("Product Type"),
                typeCombo,
                nameField,
                stockField,
                soldField,
                addBtn,
                removeBtn,
                clearBtn,
                chartBtn,
                statusLabel
        );
        center.setPadding(new Insets(10));

        VBox right = new VBox(10,
                new Label("Product List"),
                listView,
                pieChart
        );
        right.setPadding(new Insets(10));

        BorderPane rootPane = new BorderPane();
        rootPane.setTop(heading);
        rootPane.setLeft(left);
        rootPane.setCenter(center);
        rootPane.setRight(right);

        Scene scene = new Scene(rootPane, 1000, 600);
        stage.setScene(scene);
        stage.setTitle("Product Inventory System");
        stage.show();
    }

    private void addProduct() {
        try {
            String type = typeCombo.getValue();
            if (type == null) {
                statusLabel.setText("Please select a product type!");
                return;
            }
            if (nameField.getText().isEmpty()) {
                statusLabel.setText("Please enter a product name!");
                return;
            }

            int stock = Integer.parseInt(stockField.getText());
            int sold = Integer.parseInt(soldField.getText());

            if (sold > stock) {
                statusLabel.setText("Sold quantity cannot exceed stock!");
                return;
            }

            String unit = productUnits.getOrDefault(type, "units");
            String item = nameField.getText() + " – " + type +
                    " – Stock: " + stock + " " + unit +
                    " → Sold: " + sold + " " + unit;

            listView.getItems().add(item);
            FXCollections.sort(listView.getItems());
            statusLabel.setText("Product Added Successfully!");
            clearFields();

        } catch (NumberFormatException e) {
            statusLabel.setText("Invalid Stock or Sold Value!");
        }
    }

    private void removeProduct() {
        int index = listView.getSelectionModel().getSelectedIndex();
        if (index >= 0) {
            listView.getItems().remove(index);
            pieChart.getData().clear();
            statusLabel.setText("Product removed!");
        }
    }

    private void clearFields() {
        nameField.clear();
        stockField.clear();
        soldField.clear();
        typeCombo.getSelectionModel().clearSelection();
        stockField.setPromptText("Stock Quantity");
        soldField.setPromptText("Sold Quantity");
    }

    private void showChart() {
        String selected = listView.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        try {
            String type = selected.split("–")[1].trim();
            String unit = productUnits.getOrDefault(type, "units");

            String[] parts = selected.split("Stock: ")[1].split(" → Sold: ");
            int stock = Integer.parseInt(parts[0].trim().split(" ")[0]);
            int sold = Integer.parseInt(parts[1].trim().split(" ")[0]);
            int remaining = stock - sold;

            ObservableList<PieChart.Data> data = FXCollections.observableArrayList(
                    new PieChart.Data("Sold (" + sold + " " + unit + ")", sold),
                    new PieChart.Data("Remaining (" + remaining + " " + unit + ")", remaining)
            );

            pieChart.setData(data);

            pieChart.getData().forEach(d -> {
                if(d.getName().startsWith("Sold")) d.getNode().setStyle("-fx-pie-color: #ff4d4d;");
                else d.getNode().setStyle("-fx-pie-color: #4da6ff;");
            });

        } catch (Exception ignored) {
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
