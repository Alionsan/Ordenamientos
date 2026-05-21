package com.clase.ordenamiento;

import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Construye y muestra la interfaz gráfica,
 */
public class GUI extends Application {

    private Videojuego[] dataset;
    private AdministradorOrdenamiento administrador = new AdministradorOrdenamiento();

    private static final String[] ALGORITMOS = {
            "Selección Directa", "Shell Sort", "QuickSort",
            "MergeSort", "Radix Sort", "Arrays.sort()", "Arrays.parallelSort()"
    };

    @Override
    public void start(Stage stage) {
        stage.setTitle("Práctica #6 - Ordenamiento de Videojuegos");

        TableView<Videojuego> tabla = construirTabla();
        tabla.setPrefHeight(250);

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Algoritmo");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Tiempo (Nanosegundos)");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setAnimated(false);
        barChart.setTitle("Tiempos de Ejecución — Criterio: " + Criterio.FECHA_LANZAMIENTO);

        ComboBox<Criterio> comboCriterio = new ComboBox<>(
                FXCollections.observableArrayList(Criterio.values()));
        comboCriterio.setValue(Criterio.FECHA_LANZAMIENTO);
        comboCriterio.setOnAction(e ->
                barChart.setTitle("Tiempos de Ejecución — Criterio: " + comboCriterio.getValue()));

        Button btnCargar   = new Button("1. Cargar games.csv");
        Button btnAnalizar = new Button("2. Ejecutar Algoritmos y Comparar Tiempos");
        btnAnalizar.setDisable(true);

        btnCargar.setOnAction(e -> {
            dataset = LectorCSV.leer("games.csv");
            if (dataset != null && dataset.length > 0) {
                tabla.setItems(FXCollections.observableArrayList(dataset));
                btnAnalizar.setDisable(false);
            }
        });

        btnAnalizar.setOnAction(e -> {
            Criterio criterioSeleccionado = comboCriterio.getValue();

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Nanosegundos");

            for (String alg : ALGORITMOS) {
                long tiempo = administrador.medirTiempo(dataset, alg, criterioSeleccionado);
                series.getData().add(new XYChart.Data<>(alg, tiempo));
                System.out.println(alg + " [" + criterioSeleccionado + "]: " + tiempo + " ns");
            }

            barChart.getData().clear();
            barChart.getData().add(series);
            yAxis.setLabel("Tiempo (ns) — " + criterioSeleccionado);
        });

        HBox criterioBox = new HBox(8, new Label("Criterio de ordenamiento:"), comboCriterio);
        criterioBox.setPadding(new Insets(0, 0, 4, 0));

        VBox topBox = new VBox(10, btnCargar, criterioBox, btnAnalizar);
        topBox.setPadding(new Insets(10));

        BorderPane layout = new BorderPane();
        layout.setTop(topBox);
        layout.setCenter(tabla);
        layout.setBottom(barChart);

        stage.setScene(new Scene(layout, 960, 720));
        stage.show();
    }

    private TableView<Videojuego> construirTabla() {
        TableView<Videojuego> tabla = new TableView<>();

        TableColumn<Videojuego, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));

        TableColumn<Videojuego, String> colTitulo = new TableColumn<>("Título");
        colTitulo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitulo()));

        TableColumn<Videojuego, String> colFecha = new TableColumn<>("Fecha de Lanzamiento");
        colFecha.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFechaLanzamiento()));
        colFecha.setComparator((a, b) ->
                d(a).compareTo(d(b)));

        TableColumn<Videojuego, Number> colRating = new TableColumn<>("Rating");
        colRating.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getRating()));

        TableColumn<Videojuego, Number> colListed = new TableColumn<>("Times Listed");
        colListed.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getTimesListed()));

        TableColumn<Videojuego, Number> colReviews = new TableColumn<>("Nº Reseñas");
        colReviews.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getNumberOfReviews()));

        TableColumn<Videojuego, String> colGenero = new TableColumn<>("Género");
        colGenero.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getGenero()));

        tabla.getColumns().addAll(colId, colTitulo, colFecha, colRating,
                colListed, colReviews, colGenero);
        return tabla;
    }

    private java.time.LocalDate d(String s) {
        try {
            return java.time.LocalDate.parse(s.trim(),
                    java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy", java.util.Locale.US));
        } catch (Exception e) {
            return java.time.LocalDate.of(1900, 1, 1);
        }
    }

    public static void main(String[] args) { launch(args); }
}