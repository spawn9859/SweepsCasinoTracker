package com.casinotracker.native_app.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single timer within a casino.
 * Each casino can have multiple timers for different bonus types.
 */
public class Timer {
    private String id;
    private String name;
    private String frequency;
    private Long lastCollected;

    public Timer() {
        this.id = "default";
        this.name = "Daily Bonus";
        this.frequency = "24hr";
        this.lastCollected = null;
    }

    public Timer(String id, String name, String frequency) {
        this.id = id;
        this.name = name;
        this.frequency = frequency;
        this.lastCollected = null;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public Long getLastCollected() {
        return lastCollected;
    }

    public void setLastCollected(Long lastCollected) {
        this.lastCollected = lastCollected;
    }

    /**
     * Creates a copy of this timer
     */
    public Timer copy() {
        Timer copy = new Timer(this.id, this.name, this.frequency);
        copy.setLastCollected(this.lastCollected);
        return copy;
    }
}
