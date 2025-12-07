package com.example;

import javafx.concurrent.Task;

public class FibonacciGeneratorTask extends Task<Long> { // Changed to Long for larger Fibonacci numbers

    private final Long limit; // Use Long wrapper to allow null for indefinite search
    private volatile boolean paused = false;
    private volatile boolean stopped = false;
    private long termsGenerated = 0;

    public FibonacciGeneratorTask(Long limit) {
        this.limit = limit;
    }
    
    public long getTermsGenerated() {
        return termsGenerated;
    }

    @Override
    protected Long call() throws Exception {
        updateMessage("Starting Fibonacci generation...");

        long a = 0;
        long b = 1;

        // Start from term 3 (0 and 1 already set)
        while (!stopped && (limit == null || termsGenerated < limit)) {

            // --- PAUSE LOGIC ---
            synchronized (this) {
                while (paused) {
                    updateValue("PAUSED"); // Update value to signal pause state to controller
                    wait(); // Wait until resume() notifies
                }
            }
            // --- END PAUSE LOGIC ---
            
            if (stopped) {
                break;
            }

            long result = a + b;
            
            // Check for overflow (since the numbers get huge quickly)
            if (result < a || result < b) {
                updateMessage("OVERFLOW: Fibonacci sequence exceeded long capacity.");
                stopped = true;
                break;
            }

            a = b;
            b = result;
            termsGenerated++;

            updateMessage(String.valueOf(result));

            if (limit != null) {
                updateProgress(termsGenerated, limit);
            }

            Thread.sleep(100); // simulate long-running work
            
            if (isCancelled()) {
                break;
            }
        }

        if (stopped || isCancelled()) {
            updateMessage("Generation stopped after " + termsGenerated + " terms.");
        } else {
            updateMessage("Fibonacci generation complete!");
        }
        
        return b;
    }

    // Task 3: Pause Implementation
    public synchronized void pause() {
        paused = true;
    }

    // Task 3: Resume Implementation (Renamed from resumeTask)
    public synchronized void resume() {
        paused = false;
        notify();
    }
    
    // Task 3: Stop Implementation (Added)
    public void stopGeneration() {
        stopped = true;
        if (paused) {
            resume();
        }
        cancel();
    }
}