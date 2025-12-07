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

public class SecondaryController {

    @FXML private TextField limitTermsField;
    @FXML private Button generateButton;
    @FXML private Button pauseResumeButton; 
    @FXML private TextArea fibonacciOutputArea;
    @FXML private Label statusLabel;
    @FXML private ProgressBar fibonacciProgressBar;
    @FXML private Button restartButton;



    private FibonacciGeneratorTask currentTask;
    private SimpleBooleanProperty isRunning = new SimpleBooleanProperty(false);
    private SimpleBooleanProperty isPaused = new SimpleBooleanProperty(false); 
    
    private static final long DEFAULT_LIMIT = 50;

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
        limitTermsField.setPromptText("e.g., 50 or leave blank for indefinite");
    }
@FXML
private void handleRestart() {
    stopTask(); // Stop current task
    fibonacciOutputArea.clear(); // Clear output
    startTask(); // Start fresh with new limit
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
    // The previous @FXML private void handleStop() has been removed, as its logic is now contained
    // in handleGenerateStop() and the cleanupTask methods.

    private void startTask() {
        try {
            Long limit = parseLongOrNull(limitTermsField.getText());

            currentTask = new FibonacciGeneratorTask(limit);
            fibonacciOutputArea.clear(); 

            currentTask.messageProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null && !newVal.isEmpty()) {
                    Platform.runLater(() -> fibonacciOutputArea.appendText(newVal + "\n"));
                }
            });
            
            currentTask.valueProperty().addListener((obs, oldVal, newVal) -> {
                if ("PAUSED".equals(newVal)) {
                    updateStatus("PAUSED by user.", Color.ORANGE);
                fibonacciProgressBar.setVisible(true);
if (limit == null) {
    fibonacciProgressBar.setProgress(-1); // Indeterminate
} else {
    fibonacciProgressBar.progressProperty().bind(currentTask.progressProperty());
}
}
            });

            currentTask.setOnSucceeded(e -> cleanupTask("finished. " + currentTask.getTermsGenerated() + " terms generated.", Color.GREEN));
            currentTask.setOnCancelled(e -> cleanupTask("stopped after " + currentTask.getTermsGenerated() + " terms.", Color.ORANGE));
            currentTask.setOnFailed(e -> {
                cleanupTask("Error: " + currentTask.getException().getMessage(), Color.RED);
                currentTask.getException().printStackTrace();
            });

            Thread thread = new Thread(currentTask);
            thread.setDaemon(true); 
            thread.start();
            
            isRunning.set(true);
            isPaused.set(false);
            String limitMsg = (limit == null) ? "Indefinitely" : limit + " terms";
            updateStatus("Generating Fibonacci sequence, limit: " + limitMsg + "...", Color.BLUE);

        } catch (NumberFormatException e) {
            updateStatus("Invalid number format for limit.", Color.RED);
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
fibonacciProgressBar.progressProperty().unbind();
fibonacciProgressBar.setProgress(0);
fibonacciProgressBar.setVisible(false);

    }
    
    private void updateStatus(String message, Color color) {
        Platform.runLater(() -> {
            statusLabel.setText(message);
            statusLabel.setTextFill(color);
        });
    }

    private Long parseLongOrNull(String text) throws NumberFormatException {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return Long.parseLong(text.trim());
    }
    
    @FXML
    private void switchToPrimary() throws IOException {
        if (isRunning.get() && currentTask != null) {
            currentTask.stopGeneration();
        }
        App.setRoot("primary");
    }
}