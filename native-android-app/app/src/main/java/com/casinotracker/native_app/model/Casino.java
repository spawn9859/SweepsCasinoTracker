package com.casinotracker.native_app.model;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a casino with bonus tracking information.
 * Maps to the JSON structure from casino_data.json.
 */
public class Casino {
    private String id;
    private String name;
    private String url;
    private String tier;
    private String bonus;

    @SerializedName("collection_path")
    private String collectionPath;

    @SerializedName("recommended_game")
    private String recommendedGame;

    private String frequency;

    @SerializedName("min_redemption")
    private String minRedemption;

    private Long lastCollected;
    private List<Timer> timers;
    private List<Long> history;
    private boolean hidden;
    private boolean notifyOnReady = true; // Default to true - notify when ready

    public Casino() {
        this.id = UUID.randomUUID().toString();
        this.timers = new ArrayList<>();
        this.history = new ArrayList<>();
        this.hidden = false;
        this.notifyOnReady = true;
    }

    /**
     * Initialize timers from frequency if not already set.
     * Called after loading from JSON to ensure timers array exists.
     */
    public void initializeTimers() {
        if (timers == null || timers.isEmpty()) {
            timers = new ArrayList<>();
            Timer defaultTimer = new Timer("default", "Daily Bonus",
                    frequency != null ? frequency : "24hr");
            defaultTimer.setLastCollected(lastCollected);
            timers.add(defaultTimer);
        }
    }

    /**
     * Ensures the casino has an ID (uses name as fallback).
     */
    public void ensureId() {
        if (id == null || id.isEmpty()) {
            id = name != null ? name : UUID.randomUUID().toString();
        }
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

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getTier() {
        return tier;
    }

    public void setTier(String tier) {
        this.tier = tier;
    }

    public String getBonus() {
        return bonus;
    }

    public void setBonus(String bonus) {
        this.bonus = bonus;
    }

    public String getCollectionPath() {
        return collectionPath;
    }

    public void setCollectionPath(String collectionPath) {
        this.collectionPath = collectionPath;
    }

    public String getRecommendedGame() {
        return recommendedGame;
    }

    public void setRecommendedGame(String recommendedGame) {
        this.recommendedGame = recommendedGame;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public String getMinRedemption() {
        return minRedemption;
    }

    public void setMinRedemption(String minRedemption) {
        this.minRedemption = minRedemption;
    }

    public Long getLastCollected() {
        return lastCollected;
    }

    public void setLastCollected(Long lastCollected) {
        this.lastCollected = lastCollected;
    }

    public List<Timer> getTimers() {
        if (timers == null) {
            timers = new ArrayList<>();
        }
        return timers;
    }

    public void setTimers(List<Timer> timers) {
        this.timers = timers;
    }

    public List<Long> getHistory() {
        if (history == null) {
            history = new ArrayList<>();
        }
        return history;
    }

    public void setHistory(List<Long> history) {
        this.history = history;
    }

    public boolean isHidden() {
        return hidden;
    }

    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    public boolean isNotifyOnReady() {
        return notifyOnReady;
    }

    public void setNotifyOnReady(boolean notifyOnReady) {
        this.notifyOnReady = notifyOnReady;
    }

    /**
     * Creates a deep copy of this casino
     */
    public Casino copy() {
        Casino copy = new Casino();
        copy.setId(this.id);
        copy.setName(this.name);
        copy.setUrl(this.url);
        copy.setTier(this.tier);
        copy.setBonus(this.bonus);
        copy.setCollectionPath(this.collectionPath);
        copy.setRecommendedGame(this.recommendedGame);
        copy.setFrequency(this.frequency);
        copy.setMinRedemption(this.minRedemption);
        copy.setLastCollected(this.lastCollected);
        copy.setHidden(this.hidden);
        copy.setNotifyOnReady(this.notifyOnReady);

        List<Timer> timersCopy = new ArrayList<>();
        for (Timer t : getTimers()) {
            timersCopy.add(t.copy());
        }
        copy.setTimers(timersCopy);

        copy.setHistory(new ArrayList<>(getHistory()));

        return copy;
    }
}
