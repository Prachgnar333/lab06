package com.example;

import javafx.concurrent.Task;

public class PrimeGeneratorTask extends Task<Long> { // Changed to Long for larger numbers

    private final long start;
    private final Long end; // Use Long wrapper to allow null for indefinite search
    private volatile boolean paused = false;
    private volatile boolean stopped = false; // Flag to check if generation should stop
    private long currentNumber;

    public PrimeGeneratorTask(long start, Long end) {
        this.start = start;
        this.end = end;
        this.currentNumber = start;
    }

    @Override
    protected Long call() throws Exception {
        updateMessage("Starting prime number generation...");

        long count = 0;
        long current = currentNumber;
        
        // Loop while the task hasn't been stopped and bounds (if set) haven't been exceeded
        while (!stopped && (end == null || current <= end)) {

            // --- PAUSE LOGIC ---
            synchronized (this) {
                while (paused) {
                    updateValue("PAUSED"); // Update value to signal pause state to controller
                    wait(); // Wait until resume() notifies
                }
            }
            // --- END PAUSE LOGIC ---

            if (stopped) {
                break; // Exit loop immediately if stop was requested while paused
            }

            if (isPrime(current)) {
                count++;
                updateMessage(String.valueOf(current));
            }
            
            // Increment and check for bounds
            current++;
            if (end != null) {
                updateProgress(current, end);
            }

            // Simulate work time
            Thread.sleep(100);

            if (isCancelled()) {
                break; // Standard JavaFX Task cancellation check
            }
        }

        if (stopped) {
            updateMessage("Generation stopped by user.");
            return count;
        } else {
            updateMessage("Prime generation complete!");
            return count;
        }
    }

    private boolean isPrime(long n) {
        if (n <= 1) return false;
        // Check divisibility only up to the square root
        for (long i = 2; i * i <= n; i++) {
            if (n % i == 0) return false;
        }
        return true;
    }

    // Task 3: Pause Implementation
    public synchronized void pause() {
        paused = true;
    }

    // Task 3: Resume Implementation (Renamed from resumeTask)
    public synchronized void resume() {
        paused = false;
        notify(); // Wake up the waiting thread
    }
    
    // Task 3: Stop Implementation (Added)
    public void stopGeneration() {
        stopped = true;
        // If the task is currently paused, we must resume it so it can break out of the loop
        if (paused) {
            resume();
        }
        cancel();
    }
}