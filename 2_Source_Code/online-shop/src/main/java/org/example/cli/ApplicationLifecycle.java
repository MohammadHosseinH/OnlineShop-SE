package org.example.cli;

/**
 * Tells whether the terminal application should keep running; any menu option may stop it.
 */
public class ApplicationLifecycle {

    private boolean running = true;

    public boolean isRunning() {
        return running;
    }

    public void stop() {
        this.running = false;
    }
}
