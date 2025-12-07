package com.example;

import java.io.IOException;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.paint.Color;

public class PrimaryController {

    @FXML private TextField lowerBoundField;
    @FXML private TextField upperBoundField;
    @FXML private Button generateButton;
    @FXML private Button pauseResumeButton; 
    @FXML private TextArea primeOutputArea;
    @FXML private Label statusLabel;
    @FXML private ProgressBar primeProgressBar;
    @FXML private Button restartButton;



    private PrimeGeneratorTask currentTask;
    private SimpleBooleanProperty isRunning = new SimpleBooleanProperty(false);
    private SimpleBooleanProperty isPaused = new SimpleBooleanProperty(false); 
    
    private static final long DEFAULT_START = 2;

    @FXML
    public void initialize() {
        generateButton.textProperty().bind(
            Bindings.when(isRunning)
                    .then("Stop Generation")
                    .otherwise("Start Generation")
        );
        
        pauseResumeButton.textProperty().bind(
            Bindings.when(isPaused)
                    .then("Resume")
                    .otherwise("Pause")
        );
        
        pauseResumeButton.disableProperty().bind(isRunning.not());

        statusLabel.setText("Ready");
        statusLabel.setTextFill(Color.GRAY);
    }
@FXML
private void handleRestart() {
    stopTask(); // Stop current task
    primeOutputArea.clear(); // Clear output
    startTask(); // Start fresh with new bounds
}

    @FXML
    private void handleGenerateStop() {
        if (isRunning.get()) {
            stopTask();
        } else {
            startTask();
        }
    }
    
    
    @FXML
    private void handlePauseResume() {
        if (currentTask == null || !isRunning.get()) return;

        if (isPaused.get()) {
            currentTask.resume();
            isPaused.set(false);
            updateStatus("Resuming generation...", Color.BLUE);
        } else {
            currentTask.pause();
            isPaused.set(true);
            updateStatus("Paused.", Color.ORANGE);
        }
    }



    private void startTask() {
        try {
            long start = parseLongOrDefault(lowerBoundField.getText(), DEFAULT_START);
            Long end = parseLongOrNull(upperBoundField.getText());

            currentTask = new PrimeGeneratorTask(start, end);
            primeProgressBar.setVisible(true);
if (end == null) {
    primeProgressBar.setProgress(-1); // Indeterminate
} else {
    primeProgressBar.progressProperty().bind(currentTask.progressProperty());
}


            currentTask.messageProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null && !newVal.isEmpty()) {
                    Platform.runLater(() -> primeOutputArea.appendText(newVal + "\n"));
                }
            });
            
            currentTask.valueProperty().addListener((obs, oldVal, newVal) -> {
                if ("PAUSED".equals(newVal)) {
                    updateStatus("PAUSED by user.", Color.ORANGE);
                }
            });


            currentTask.setOnSucceeded(e -> cleanupTask("finished successfully.", Color.GREEN));
            currentTask.setOnCancelled(e -> cleanupTask("stopped by user.", Color.ORANGE));
            currentTask.setOnFailed(e -> {
                cleanupTask("Error: " + currentTask.getException().getMessage(), Color.RED);
                currentTask.getException().printStackTrace();
            });

            Thread thread = new Thread(currentTask);
            thread.setDaemon(true); 
            thread.start();
            
            isRunning.set(true);
            isPaused.set(false);
            String endMsg = (end == null) ? "Indefinitely" : String.valueOf(end);
            updateStatus("Generating primes from " + start + " to " + endMsg + "...", Color.BLUE);

        } catch (NumberFormatException e) {
            updateStatus("Invalid number format in bounds.", Color.RED);
        }
    }

    private void stopTask() {
        if (currentTask != null) {
            currentTask.stopGeneration();
        }
    }
    
    private void cleanupTask(String message, Color color) {
        isRunning.set(false);
        isPaused.set(false);
        updateStatus("Generation " + message, color);
        primeProgressBar.progressProperty().unbind();
        primeProgressBar.setProgress(0);
        primeProgressBar.setVisible(false);

    }
    
    private void updateStatus(String message, Color color) {
        Platform.runLater(() -> {
            statusLabel.setText(message);
            statusLabel.setTextFill(color);
        });
    }

    private long parseLongOrDefault(String text, long defaultValue) throws NumberFormatException {
        if (text == null || text.trim().isEmpty()) {
            return defaultValue;
        }
        return Long.parseLong(text.trim());
    }

    private Long parseLongOrNull(String text) throws NumberFormatException {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return Long.parseLong(text.trim());
    }
    
    @FXML
    private void switchToSecondary() throws IOException {
        if (isRunning.get() && currentTask != null) {
            currentTask.stopGeneration();
        }
        App.setRoot("secondary");
    }
}