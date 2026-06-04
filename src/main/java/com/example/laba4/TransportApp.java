package com.example.laba4;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class TransportApp extends Application {

    private ObservableList<Trip> tripsData = FXCollections.observableArrayList();
    private CityGraph cityGraph;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        cityGraph = new CityGraph();
        initializeSchedule();

        primaryStage.setTitle("Транспортна система Вінниці");

        Tab tabSchedule = new Tab("🚏 Табло Рейсів");
        tabSchedule.setClosable(false);
        tabSchedule.setContent(createScheduleView());

        Tab tabRoute = new Tab("📍 Планувальник маршруту");
        tabRoute.setClosable(false);
        tabRoute.setContent(createRoutePlannerView());

        TabPane tabPane = new TabPane(tabSchedule, tabRoute);

        Scene scene = new Scene(tabPane, 950, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createScheduleView() {
        TableView<Trip> table = new TableView<>();

        TableColumn<Trip, String> colRoute = new TableColumn<>("Маршрут");
        colRoute.setCellValueFactory(new PropertyValueFactory<>("routeNumber"));
        colRoute.setMinWidth(150);

        TableColumn<Trip, String> colDest = new TableColumn<>("Кінцева");
        colDest.setCellValueFactory(new PropertyValueFactory<>("destination"));
        colDest.setMinWidth(300);

        TableColumn<Trip, String> colTime = new TableColumn<>("Час прибуття");
        colTime.setCellValueFactory(new PropertyValueFactory<>("timeString"));
        colTime.setMinWidth(100);

        table.getColumns().addAll(colRoute, colDest, colTime);
        table.setItems(tripsData);

        TextField searchField = new TextField();
        searchField.setPromptText("Пошук (напр. Сабарів)...");

        Button btnSearch = new Button("🔍 Знайти");
        btnSearch.setOnAction(e -> filterTrips(searchField.getText()));

        Button btnReset = new Button("🔄 Всі");
        btnReset.setOnAction(e -> {
            searchField.clear();
            filterTrips("");
        });

        Button btnSort = new Button("⏱ Сорт. за часом");
        btnSort.setOnAction(e -> FXCollections.sort(tripsData, Comparator.comparing(Trip::getArrivalTime)));

        HBox controls = new HBox(10, searchField, btnSearch, btnReset, btnSort);
        controls.setPadding(new Insets(10));

        VBox layout = new VBox(10, controls, table);
        layout.setPadding(new Insets(10));
        return layout;
    }

    private VBox createRoutePlannerView() {
        Label lblFrom = new Label("Звідки:");
        ComboBox<String> comboFrom = new ComboBox<>();
        comboFrom.setPrefWidth(400);

        Label lblTo = new Label("Куди:");
        ComboBox<String> comboTo = new ComboBox<>();
        comboTo.setPrefWidth(400);

        List<String> stops = new ArrayList<>(cityGraph.getAllStops());
        Collections.sort(stops);

        comboFrom.getItems().addAll(stops);
        comboTo.getItems().addAll(stops);

        CheckBox checkDirectOnly = new CheckBox("Тільки прямий рейс (без пересадок)");
        checkDirectOnly.setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Button btnFindRoute = new Button("🚀 Побудувати маршрут");
        btnFindRoute.setStyle("-fx-font-size: 14px; -fx-base: #3498db;");

        TextArea resultArea = new TextArea();
        resultArea.setEditable(false);
        resultArea.setWrapText(true);
        resultArea.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14px;");

        btnFindRoute.setOnAction(e -> {
            String from = comboFrom.getValue();
            String to = comboTo.getValue();
            if (from != null && to != null) {
                String result;
                if (checkDirectOnly.isSelected()) {
                    result = cityGraph.findDirectPath(from, to);
                } else {
                    result = cityGraph.findShortestPath(from, to);
                }
                resultArea.setText(result);
            } else {
                resultArea.setText("⚠️ Оберіть початкову та кінцеву зупинки!");
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, lblFrom, comboFrom);
        grid.addRow(1, lblTo, comboTo);
        grid.add(checkDirectOnly, 1, 2);
        grid.add(btnFindRoute, 1, 3);

        VBox layout = new VBox(20, grid, new Label("Результат:"), resultArea);
        layout.setPadding(new Insets(20));
        return layout;
    }

    private void filterTrips(String query) {
        if (query == null || query.isEmpty()) {
            tripsData.clear();
            initializeSchedule();
            return;
        }
        ObservableList<Trip> filtered = FXCollections.observableArrayList();
        tripsData.clear();
        initializeSchedule();
        List<Trip> current = new ArrayList<>(tripsData);
        tripsData.clear();
        for (Trip trip : current) {
            if (trip.getRouteNumber().toLowerCase().contains(query.toLowerCase()) ||
                    trip.getDestination().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(trip);
            }
        }
        tripsData.setAll(filtered);
    }

    private void initializeSchedule() {
        // Тролейбуси
        tripsData.add(new Trip("Тролейбус 1", "Лугова", LocalTime.of(14, 0)));
        tripsData.add(new Trip("Тролейбус 1", "ВПЗ", LocalTime.of(15, 10)));
        tripsData.add(new Trip("Тролейбус 2", "вул. Гетьмана Мазепи", LocalTime.of(12, 15)));
        tripsData.add(new Trip("Тролейбус 2", "Водоканал", LocalTime.of(13, 45)));
        tripsData.add(new Trip("Тролейбус 3", "Мікрорайон ВПЗ", LocalTime.of(14, 15)));
        tripsData.add(new Trip("Тролейбус 3", "вул. Ващука Миколи", LocalTime.of(15, 5)));
        tripsData.add(new Trip("Тролейбус 5", "Залізничний вокзал", LocalTime.of(14, 5)));
        tripsData.add(new Trip("Тролейбус 5", "вул. Ващука Миколи", LocalTime.of(14, 55)));

        // Трамваї
        tripsData.add(new Trip("Трамвай 4", "Залізничний вокзал", LocalTime.of(14, 30)));
        tripsData.add(new Trip("Трамвай 4", "Барське шосе", LocalTime.of(15, 30)));
        tripsData.add(new Trip("Трамвай 1", "Залізничний вокзал", LocalTime.of(13, 50)));
        tripsData.add(new Trip("Трамвай 1", "Електромережа", LocalTime.of(14, 40)));
        tripsData.add(new Trip("Трамвай 5", "Електромережа", LocalTime.of(12, 20)));
        tripsData.add(new Trip("Трамвай 5", "Західний автовокзал", LocalTime.of(13, 0)));
        tripsData.add(new Trip("Трамвай 6", "Залізничний вокзал", LocalTime.of(12, 0)));
        tripsData.add(new Trip("Трамвай 6", "Вишенька", LocalTime.of(12, 50)));

        // Автобуси (Виправлені помилки з 08, 09)
        tripsData.add(new Trip("Автобус 16", "Водоканал", LocalTime.of(10, 0)));
        tripsData.add(new Trip("Автобус 16", "Аграрний університет", LocalTime.of(11, 20)));

        tripsData.add(new Trip("Автобус 21", "Барське шосе", LocalTime.of(7, 30)));
        tripsData.add(new Trip("Автобус 21", "Педколедж", LocalTime.of(8, 15)));

        tripsData.add(new Trip("Автобус 24", "вул. Бучми (ліс)", LocalTime.of(9, 10)));
        tripsData.add(new Trip("Автобус 24", "Вишенька", LocalTime.of(10, 15)));

        tripsData.add(new Trip("Автобус 11", "вул. Ботанічна", LocalTime.of(8, 30)));
        tripsData.add(new Trip("Автобус 11", "Сабарів", LocalTime.of(9, 25)));
    }
}