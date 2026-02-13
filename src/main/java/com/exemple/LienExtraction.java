package com.exemple;

import java.util.List;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LienExtraction {
    private Stage stage;
    private CommentExtractor extractor;
    private StackPane rootPane;
    private Scene scene;

    public LienExtraction(Stage stage, CommentExtractor extractor) {
        this.stage = stage;
        this.extractor = extractor;
        this.rootPane = new StackPane();
        this.scene = new Scene(rootPane, 800, 450);
    }

    public void show() {
        showMainView();
        stage.setTitle("Reddit Comment Extractor");
        stage.setScene(scene);
        stage.show();
    }

    private void showMainView() {
        Label titleLabel = new Label("🔥 Reddit Comment Extractor");
        titleLabel.setStyle("-fx-font-size: 26px; -fx-text-fill: white; -fx-font-weight: bold;");

        TextField urlField = new TextField();
        urlField.setPromptText("Paste a Reddit post URL here...");
        urlField.setStyle("-fx-background-radius: 8; -fx-background-color: #FFFFFF; -fx-padding: 10;");
        urlField.setPrefWidth(500);

        Button extractButton = new Button("Extract Comments");
        extractButton.setStyle("-fx-background-color: #FF4500; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8;");
        extractButton.setOnMouseEntered(e -> extractButton.setStyle("-fx-background-color: #e03d00; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8;"));
        extractButton.setOnMouseExited(e -> extractButton.setStyle("-fx-background-color: #FF4500; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8;"));

        extractButton.setOnAction(e -> {
            String url = urlField.getText().trim();
            if (url.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Empty URL", "Please enter a Reddit post URL.");
                return;
            }

            try {
                List<CommentReddit> comments = extractor.extractComments(url);
                if (comments != null && !comments.isEmpty()) {
                    Commentsaffichage commentsUI = new Commentsaffichage(comments, stage);
                    commentsUI.show();
                } else {
                    showAlert(Alert.AlertType.INFORMATION, "No Comments", "No comments were found.");
                }
            } catch (ExceptionReddit ex) {
                showAlert(Alert.AlertType.ERROR, "Error", ex.getMessage());
            }
        });

        VBox layout = new VBox(25, titleLabel, urlField, extractButton);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));
        layout.setStyle("-fx-background-color: #1A1A1B;");

        rootPane.getChildren().setAll(layout);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
