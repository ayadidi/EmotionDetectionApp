package com.exemple;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

public class Commentsaffichage {
    private List<CommentReddit> comments;
    private Stage primaryStage;
    private Map<String, Integer> emotionCounts = new HashMap<>();
    private TabPane tabPane; 

    public Commentsaffichage(List<CommentReddit> comments, Stage primaryStage) {
        this.comments = comments;
        this.primaryStage = primaryStage;
    }

    public void show() {
        tabPane = new TabPane();  

        Tab commentsTab = new Tab("Commentaires", createCommentsView());

        Tab analysisTab = new Tab("Analyse", createEmotionAnalysisView());

        Tab statsTab = new Tab("Statistiques", new Statistiques(emotionCounts).createStatisticsView());

        commentsTab.setClosable(false);
        analysisTab.setClosable(false);
        statsTab.setClosable(false);

        tabPane.getTabs().addAll(commentsTab, analysisTab, statsTab);

        Button backToEntryButton = new Button("⬅ Retour à l'accueil");
        styleButton(backToEntryButton, "#555");
        backToEntryButton.setOnAction(e -> {
            EntrerLien entrerLien = new EntrerLien();
            try {
                entrerLien.start(new Stage());
                primaryStage.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        BorderPane root = new BorderPane(tabPane);
        root.setBottom(new HBox(backToEntryButton));
        BorderPane.setAlignment(backToEntryButton, Pos.CENTER);
        BorderPane.setMargin(backToEntryButton, new Insets(10));

        Scene scene = new Scene(root, 1000, 600);
        primaryStage.setTitle("Commentaires Reddit - Analyse des émotions");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void styleButton(Button button, String bgColor) {
        button.setStyle(
                "-fx-background-color: " + bgColor + "; " +
                "-fx-text-fill: white; " +
                "-fx-font-weight: bold; " +
                "-fx-padding: 8 16; " +
                "-fx-background-radius: 5;"
        );
    }

    private ScrollPane createCommentsView() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: #1A1A1B;");
        for (CommentReddit comment : comments) {
            container.getChildren().add(createCommentCard(comment));
        }
        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    private ScrollPane createEmotionAnalysisView() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: #1A1A1B;");

        Label title = new Label("Analyse des Émotions des Commentaires");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.WHITE);
        container.getChildren().add(title);

        emotionCounts.clear();

        for (CommentReddit comment : comments) {
            VBox card = createEmotionAnalysisCard(comment);
            container.getChildren().add(card);
        }

        Button backButton = new Button("Retour aux commentaires");
        styleButton(backButton, "#FF4500");
        backButton.setOnAction(e -> {
            tabPane.getSelectionModel().select(0); 
        });

        HBox backBox = new HBox(backButton);
        backBox.setAlignment(Pos.CENTER);
        container.getChildren().add(backBox);

        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    private ScrollPane createStatisticsView() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: #1A1A1B;");

        Label title = new Label("Statistiques des Émotions");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        title.setTextFill(Color.WHITE);
        container.getChildren().add(title);

        Button backButton = new Button("Retour aux commentaires");
        styleButton(backButton, "#FF4500");
        backButton.setOnAction(e -> {
            tabPane.getSelectionModel().select(0); 
        });

        HBox backBox = new HBox(backButton);
        backBox.setAlignment(Pos.CENTER);
        container.getChildren().add(backBox);

        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    private VBox createCommentCard(CommentReddit comment) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        Label author = new Label("👤 " + comment.getAuthor() + "  |  👍 " + comment.getScore());
        author.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        author.setTextFill(Color.web("#FF4500"));

        Label body = new Label(comment.getBody());
        body.setWrapText(true);
        body.setFont(Font.font("Arial", 13));
        body.setTextFill(Color.web("#1A1A1B"));

        card.getChildren().addAll(author, body);
        return card;
    }

    private VBox createEmotionAnalysisCard(CommentReddit comment) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: #2d2d2f; -fx-background-radius: 10;");

        Label author = new Label("👤 " + comment.getAuthor() + "  |  👍 " + comment.getScore());
        author.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        author.setTextFill(Color.web("#00B8FF"));

        Label body = new Label(comment.getBody());
        body.setWrapText(true);
        body.setFont(Font.font("Arial", 13));
        body.setTextFill(Color.web("#E0E0E0"));

        String result = detectEmotion(comment.getBody());
        Label emotionLabel = new Label("Émotion détectée: " + result);
        emotionLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        emotionLabel.setTextFill(Color.web("#FFDD57"));

        String emotion = result.split(" ")[0];
        emotionCounts.put(emotion, emotionCounts.getOrDefault(emotion, 0) + 1);

        VBox emotionBox = new VBox(emotionLabel);
        emotionBox.setStyle("-fx-background-color: #3A3A3C; -fx-background-radius: 5; -fx-padding: 10;");

        card.getChildren().addAll(author, body, emotionBox);
        return card;
    }

    private String detectEmotion(String text) {
        try {
            URL url = new URL("http://localhost:5000/analyze");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);

            JSONObject jsonRequest = new JSONObject();
            jsonRequest.put("text", text);

            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonRequest.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream(), "utf-8"));
            StringBuilder response = new StringBuilder();
            String inputLine;

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            JSONObject jsonResponse = new JSONObject(response.toString());
            String emotion = jsonResponse.getString("emotion");
            double confidence = jsonResponse.getDouble("confidence");

            return emotion + " (" + String.format("%.2f", confidence) + "%)";
        } catch (Exception e) {
            e.printStackTrace();
            return "Erreur";
        }
    }
}
