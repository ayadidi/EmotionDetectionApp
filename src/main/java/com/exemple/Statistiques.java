package com.exemple;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.HashMap;
import java.util.Map;

public class Statistiques {

    private final Map<String, Integer> emotionCounts;

    public Statistiques(Map<String, Integer> emotionCounts) {
        this.emotionCounts = emotionCounts;
    }

    public ScrollPane createStatisticsView() {
        Map<String, String> emotionColors = getEmotionColors();

        VBox container = new VBox(30);
        container.setPadding(new Insets(30));
        container.setStyle("-fx-background-color: #121212;");

        Label title = new Label("Statistiques d'analyse émotionnelle");
        title.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 36));
        title.setTextFill(Color.web("#FFFFFF"));

        int totalDetectedEmotions = emotionCounts.values().stream().mapToInt(Integer::intValue).sum();

        Label totalCommentsLabel = new Label("Nombre total d’émotions détectées : " + totalDetectedEmotions);
        totalCommentsLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 20));
        totalCommentsLabel.setTextFill(Color.LIGHTGRAY);

        String mostCommonEmotion = emotionCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Aucune");

        Label mostCommonLabel = new Label("Émotion la plus fréquente : " + mostCommonEmotion + " 🏆");
        mostCommonLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        mostCommonLabel.setTextFill(Color.web("#FFB300"));

        BarChart<String, Number> barChart = createBarChart(emotionColors);
        PieChart pieChart = createPieChart(emotionColors);

        // Centrage de la légende du PieChart
        BorderPane piePane = new BorderPane();
        piePane.setCenter(pieChart);
        piePane.setPadding(new Insets(20));

        Platform.runLater(() -> {
            for (javafx.scene.Node node : pieChart.lookupAll(".chart-legend")) {
                BorderPane.setAlignment(node, Pos.CENTER);
                piePane.setBottom(node);
            }
        });

        container.getChildren().addAll(title, totalCommentsLabel, mostCommonLabel, barChart, piePane);

        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(700);
        scrollPane.setStyle("-fx-background: #1A1A1A;");

        return scrollPane;
    }

    private BarChart<String, Number> createBarChart(Map<String, String> emotionColors) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();

        xAxis.setLabel("Émotions");
        yAxis.setLabel("Occurrences");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Distribution des émotions");
        barChart.setLegendVisible(false);
        barChart.setPrefWidth(1200);
        barChart.setPrefHeight(600);
        barChart.setStyle("-fx-background-color: transparent;");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Map.Entry<String, Integer> entry : emotionCounts.entrySet()) {
            XYChart.Data<String, Number> data = new XYChart.Data<>(entry.getKey(), entry.getValue());
            data.nodeProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) {
                    newVal.setStyle("-fx-bar-fill: " + emotionColors.getOrDefault(entry.getKey(), "#888888") + ";");
                }
            });
            series.getData().add(data);
        }

        barChart.getData().add(series);
        return barChart;
    }

    private PieChart createPieChart(Map<String, String> emotionColors) {
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Répartition des émotions");
        pieChart.setPrefWidth(1000);
        pieChart.setPrefHeight(700);
        pieChart.setStyle("-fx-background-color: transparent;");

        for (Map.Entry<String, Integer> entry : emotionCounts.entrySet()) {
            if (entry.getValue() > 0) {
                PieChart.Data slice = new PieChart.Data(entry.getKey(), entry.getValue());
                pieChart.getData().add(slice);

                slice.getNode().addEventHandler(javafx.scene.input.MouseEvent.MOUSE_ENTERED, e -> {
                    String percent = String.format("%.2f%%", (slice.getPieValue() / getTotalValue()) * 100);
                    slice.setName(entry.getKey() + ": " + percent);
                });
            }
        }

        for (PieChart.Data data : pieChart.getData()) {
            String color = emotionColors.getOrDefault(data.getName().split(":")[0], "#888888");
            data.getNode().setStyle("-fx-pie-color: " + color + ";");
        }

        return pieChart;
    }

    private double getTotalValue() {
        return emotionCounts.values().stream().mapToInt(Integer::intValue).sum();
    }

    private Map<String, String> getEmotionColors() {
        Map<String, String> colors = new HashMap<>();
        colors.put("admiration", "#2196F3");
        colors.put("amusement", "#FFC107");
        colors.put("anger", "#E53935");
        colors.put("annoyance", "#FF7043");
        colors.put("approval", "#43A047");
        colors.put("caring", "#8BC34A");
        colors.put("confusion", "#9C27B0");
        colors.put("curiosity", "#00BCD4");
        colors.put("desire", "#EC407A");
        colors.put("disappointment", "#546E7A");
        colors.put("disapproval", "#C62828");
        colors.put("disgust", "#6D4C41");
        colors.put("embarrassment", "#F48FB1");
        colors.put("excitement", "#FFD600");
        colors.put("fear", "#7E57C2");
        colors.put("gratitude", "#26A69A");
        colors.put("grief", "#3F51B5");
        colors.put("joy", "#FFEB3B");
        colors.put("love", "#E91E63");
        colors.put("nervousness", "#BA68C8");
        colors.put("optimism", "#CDDC39");
        colors.put("pride", "#FFA000");
        colors.put("realization", "#03A9F4");
        colors.put("relief", "#4CAF50");
        colors.put("remorse", "#78909C");
        colors.put("sadness", "#5C6BC0");
        colors.put("surprise", "#4DD0E1");
        colors.put("neutral", "#BDBDBD");
        return colors;
    }
}
