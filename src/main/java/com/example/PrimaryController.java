package com.example;

import java.io.IOException;
import javafx.application.Platform; // Import Platform
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class PrimaryController {
    @FXML
    private TextField lowerBoundField;

    @FXML
    private TextField upperBoundField;

    @FXML
    private TextField lowerBoundFibonacciField;

    @FXML
    private TextField upperBoundFibonacciField;

    @FXML
    private TextArea primeNumbersArea;
    @FXML
    private TextArea fibonacciArea;

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("secondary");
    }

    private ThreadManager primeNumberGenerator;
    private Thread fibonacciGenerator;
    private int currentPrimeNumber = 2;
    private int u0 = 0, u1 = 1, currentFibonacciNumber = 1;

    private boolean isPaused = false;
    private SharedData object = new SharedData();

    @FXML
    private void generatePrimes() {
        int lowerBound = tryParse(lowerBoundField.getText(), 2);
        if (lowerBound < 2) {
            lowerBound = 2;
        }
        Integer upperBound = tryParse(upperBoundField.getText(), null);
        if (primeNumberGenerator == null || !primeNumberGenerator.isAlive()) {
            primeNumberGenerator = new ThreadManager(object, primeNumbersArea, lowerBound, upperBound);
            primeNumberGenerator.start();
        }
    }

    @FXML
    private void generateFibonacci() {
        int lowerBound = tryParse(lowerBoundFibonacciField.getText(), 2);
        if (lowerBound < 2) {
            lowerBound = 2;
        }
        Integer upperBound = tryParse(upperBoundFibonacciField.getText(), null);
        if (fibonacciGenerator == null || !fibonacciGenerator.isAlive()) {
            fibonacciGenerator = new Thread(() -> {
                if (upperBound != null) {
                    for (; currentFibonacciNumber <= upperBound;) {
                        final int fibValue = getNextFibonacciNumber();
                        Platform.runLater(() -> fibonacciArea.appendText(" %d".formatted(fibValue))); // Update UI on FX thread
                        try {
                            Thread.sleep(500);
                        } catch (InterruptedException e) {
                            // e.printStackTrace();
                        }
                    }
                } else {
                    while (true) {
                        final int fibValue = getNextFibonacciNumber();
                        Platform.runLater(() -> fibonacciArea.appendText(" %d".formatted(fibValue))); // Update UI on FX thread
                        try {
                            Thread.sleep(500);
                        } catch (InterruptedException e) {
                            // e.printStackTrace();
                        }
                    }
                }
            });
            fibonacciGenerator.start();
        }
    }

    @FXML
    private void handlePauseResume() throws InterruptedException {
        System.out.println("Current thread id: "+ Thread.currentThread().threadId());
        if (primeNumberGenerator != null && primeNumberGenerator.isAlive()) {
            isPaused = !isPaused;
            primeNumberGenerator.setIsPaused(isPaused);
            if(!isPaused){
                object.resume();
            }
        }
    }

    private Integer tryParse(String numberStr, Integer defaultValue) {
        try {
            return Integer.parseInt(numberStr);
        } catch (Exception e) {
            return defaultValue;
        }
    }
    // ... rest of the helper methods remain the same ...
    private int getNextPrimeNumber() {
        while (true) {
            currentPrimeNumber++;
            if (isPrime(currentPrimeNumber)) {
                return currentPrimeNumber;
            }
        }
    }

    private boolean isPrime(int number) {
        boolean prime = true;
        int half = number / 2;
        for (int i = 2; i <= half; i++) {
            if (number % i == 0) {
                prime = false;
                break;
            }
        }
        return prime;
    }

    private int getNextFibonacciNumber() {
        u0 = u1;
        u1 = currentFibonacciNumber;
        currentFibonacciNumber = u0 + u1;
        return currentFibonacciNumber;
    }
}
