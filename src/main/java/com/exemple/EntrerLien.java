package com.exemple;

import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class EntrerLien extends Application {
    
    private static final String APP_TITLE = "Reddit Comment Analyzer";
    private static final String ICON_PATH = "/com/exemple/icon.png";
    
    @Override
    public void start(Stage primaryStage) {
        try {
            initializeApplication(primaryStage);
        } catch (Exception e) {
            handleStartupError(e);
        }
    }
    
    private void initializeApplication(Stage primaryStage) {
        configurePrimaryStage(primaryStage);
        
        CommentExtractor extractor = new CommentExtractor();
        LienExtraction mainUI = new LienExtraction(primaryStage, extractor);
        
        mainUI.show();
    }
    
    private void configurePrimaryStage(Stage stage) {
        try {
            stage.setTitle(APP_TITLE);
            stage.getIcons().add(new Image(getClass().getResourceAsStream(ICON_PATH)));
            stage.setMinWidth(800);
            stage.setMinHeight(600);
            stage.centerOnScreen();
        } catch (Exception e) {
            showErrorAlert("Initialization Error", "Failed to configure application window: " + e.getMessage());
        }
    }
    
    private void handleStartupError(Exception e) {
        showErrorAlert("Application Startup Failed", 
            "An error occurred while starting the application:\n" + e.getMessage());
    }
    
    private void showErrorAlert(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        Stage alertStage = (Stage) alert.getDialogPane().getScene().getWindow();
        try {
            alertStage.getIcons().add(new Image(getClass().getResourceAsStream(ICON_PATH)));
        } catch (Exception e) {
            System.err.println("Failed to load alert icon: " + e.getMessage());
        }
        
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}