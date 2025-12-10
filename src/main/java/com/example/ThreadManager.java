package com.example;

import javafx.application.Platform; // Import Platform
import javafx.scene.control.TextArea;

public class ThreadManager extends Thread {
    private int lowerBound;
    private Integer upperBound;
    private volatile boolean isPaused = false; // Use volatile for thread visibility
    private SharedData sharedObject;
    private int currentPrimeNumber;
    private TextArea primeNumbersArea;

    public ThreadManager(SharedData sharedObject, TextArea primeArea, int lb, Integer ub) {
        this.sharedObject = sharedObject;
        lowerBound = lb;
        upperBound = ub;
        primeNumbersArea = primeArea;
        currentPrimeNumber = lowerBound > 1 ? lowerBound - 1 : 1; // Initialize correctly
    }

    public void run() {
        // Use a single logic flow with a check inside the loop
        while (true) {
            try {
                // Check for pause condition
                if (isPaused) {
                    synchronized (sharedObject) { // Synchronize on the shared object
                        sharedObject.pause();
                    }
                }

                if (upperBound != null && currentPrimeNumber >= upperBound) {
                    break; // Stop if the upper bound is reached
                }

                // Sleep to control speed and allow UI updates
                Thread.sleep(500); 

                final int primeValue = getNextPrimeNumber();
                Platform.runLater(() -> primeNumbersArea.appendText(" %d".formatted(primeValue))); // Update UI on FX thread

            } catch (InterruptedException e) {
                // Handle interruption if needed
                break;
            }
        }
    }

    // ... other methods remain the same, some removed as they are now in SharedData or not needed ...

    public void setIsPaused(boolean isPaused){
        this.isPaused = isPaused;
    }

    public int getLowerBound() {
        return lowerBound;
    }

    public void setLowerBound(int lowerBound) {
        this.lowerBound = lowerBound;
    }

    public Integer getUpperBound() { // Changed return type to Integer
        return upperBound;
    }

    public void setUpperBound(Integer upperBound) { // Changed parameter type to Integer
        this.upperBound = upperBound;
    }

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
}
