package com.casinotracker.native_app.repository;

import android.content.Context;
import android.content.res.AssetManager;
import com.casinotracker.native_app.model.Casino;
import com.casinotracker.native_app.model.Timer;
import com.casinotracker.native_app.util.PreferencesManager;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.*;

/**
 * Repository for managing casino data.
 * Handles loading from assets, merging with saved data, and CRUD operations.
 */
public class CasinoRepository {
    private final Context context;
    private final PreferencesManager prefs;
    private final Gson gson;
    private List<Casino> casinos;
    private boolean isLoaded = false;

    public interface OnDataChangedListener {
        void onDataChanged(List<Casino> casinos);
    }

    private OnDataChangedListener listener;

    public CasinoRepository(Context context) {
        this.context = context;
        this.prefs = new PreferencesManager(context);
        this.gson = new Gson();
        this.casinos = new ArrayList<>();
    }

    public void setOnDataChangedListener(OnDataChangedListener listener) {
        this.listener = listener;
    }

    /**
     * Load casinos - merging saved data with defaults from assets.
     */
    public void loadCasinos() {
        List<Casino> defaults = loadDefaultsFromAssets();
        List<Casino> saved = prefs.loadCasinos();
        Set<String> deletedIds = prefs.getDeletedIds();

        if (saved != null && !saved.isEmpty()) {
            // Merge saved data with defaults
            Map<String, Casino> savedMap = new HashMap<>();
            for (Casino c : saved) {
                c.ensureId();
                c.initializeTimers();
                savedMap.put(c.getId(), c);
                // Also map by name for matching
                if (c.getName() != null) {
                    savedMap.put(c.getName(), c);
                }
            }

            casinos = new ArrayList<>(saved);

            // Add any NEW defaults not in saved data
            for (Casino def : defaults) {
                String defId = def.getName() != null ? def.getName() : def.getId();

                // Skip if deleted
                if (deletedIds.contains(defId)) {
                    continue;
                }

                // Skip if already in saved
                if (savedMap.containsKey(defId)) {
                    continue;
                }

                // Add new default
                def.ensureId();
                def.initializeTimers();
                casinos.add(def);
            }
        } else {
            // First load - use defaults, filtering out deleted
            casinos = new ArrayList<>();
            for (Casino def : defaults) {
                String defId = def.getName() != null ? def.getName() : def.getId();
                if (!deletedIds.contains(defId)) {
                    def.ensureId();
                    def.initializeTimers();
                    casinos.add(def);
                }
            }
        }

        isLoaded = true;
        notifyChanged();
    }

    /**
     * Load default casino data from assets/casino_data.json
     */
    private List<Casino> loadDefaultsFromAssets() {
        try {
            AssetManager assets = context.getAssets();
            InputStream is = assets.open("casino_data.json");
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();

            Type type = new TypeToken<List<Casino>>() {
            }.getType();
            List<Casino> result = gson.fromJson(sb.toString(), type);
            return result != null ? result : new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Get all casinos (visible only).
     */
    public List<Casino> getCasinos() {
        List<Casino> visible = new ArrayList<>();
        for (Casino c : casinos) {
            if (!c.isHidden()) {
                visible.add(c);
            }
        }
        return visible;
    }

    /**
     * Get all casinos including hidden.
     */
    public List<Casino> getAllCasinos() {
        return new ArrayList<>(casinos);
    }

    /**
     * Find a casino by ID or name.
     */
    public Casino findCasino(String idOrName) {
        for (Casino c : casinos) {
            if (idOrName.equals(c.getId()) || idOrName.equals(c.getName())) {
                return c;
            }
        }
        return null;
    }

    /**
     * Collect a bonus for a specific timer.
     */
    public void collect(String casinoId, String timerId, Long customTimestamp) {
        Casino casino = findCasino(casinoId);
        if (casino == null)
            return;

        long timestamp = customTimestamp != null ? customTimestamp : System.currentTimeMillis();

        for (Timer t : casino.getTimers()) {
            if (t.getId().equals(timerId)) {
                t.setLastCollected(timestamp);
                break;
            }
        }

        // Update main lastCollected if it's the default timer
        if ("default".equals(timerId)) {
            casino.setLastCollected(timestamp);
        }

        // Add to history
        casino.getHistory().add(timestamp);

        save();
    }

    /**
     * Reset a timer (set lastCollected to null).
     */
    public void reset(String casinoId, String timerId) {
        Casino casino = findCasino(casinoId);
        if (casino == null)
            return;

        for (Timer t : casino.getTimers()) {
            if (t.getId().equals(timerId)) {
                t.setLastCollected(null);
                break;
            }
        }

        if ("default".equals(timerId)) {
            casino.setLastCollected(null);
        }

        save();
    }

    /**
     * Save or update a casino.
     */
    public void saveCasino(Casino casino) {
        casino.ensureId();
        casino.initializeTimers();

        // Find existing by ID
        int existingIndex = -1;
        for (int i = 0; i < casinos.size(); i++) {
            Casino c = casinos.get(i);
            if (casino.getId().equals(c.getId()) || casino.getId().equals(c.getName())) {
                existingIndex = i;
                break;
            }
        }

        if (existingIndex >= 0) {
            casinos.set(existingIndex, casino);
        } else {
            casinos.add(casino);
        }

        save();
    }

    /**
     * Delete a casino by ID.
     */
    public void deleteCasino(String id) {
        Casino toRemove = null;
        for (Casino c : casinos) {
            if (id.equals(c.getId()) || id.equals(c.getName())) {
                toRemove = c;
                break;
            }
        }

        if (toRemove != null) {
            casinos.remove(toRemove);
            // Track deleted ID to prevent re-adding from defaults
            prefs.addDeletedId(id);
            if (toRemove.getName() != null) {
                prefs.addDeletedId(toRemove.getName());
            }
            save();
        }
    }

    /**
     * Save current state to SharedPreferences.
     */
    private void save() {
        prefs.saveCasinos(casinos);
        notifyChanged();
    }

    private void notifyChanged() {
        if (listener != null) {
            listener.onDataChanged(getCasinos());
        }
    }

    /**
     * Check if data is loaded.
     */
    public boolean isLoaded() {
        return isLoaded;
    }

    /**
     * Get sorted casinos based on mode.
     */
    public List<Casino> getSortedCasinos(String sortMode, boolean speedRunOnly) {
        List<Casino> list = new ArrayList<>();

        for (Casino c : casinos) {
            if (c.isHidden())
                continue;

            if (speedRunOnly) {
                String tier = c.getTier();
                if (!"A".equals(tier) && !"B".equals(tier)) {
                    continue;
                }
            }

            list.add(c);
        }

        switch (sortMode) {
            case "alphabetical":
                Collections.sort(list, (a, b) -> {
                    String nameA = a.getName() != null ? a.getName() : "";
                    String nameB = b.getName() != null ? b.getName() : "";
                    return nameA.compareToIgnoreCase(nameB);
                });
                break;

            case "tier":
                Collections.sort(list, (a, b) -> {
                    int tierA = getTierOrder(a.getTier());
                    int tierB = getTierOrder(b.getTier());
                    return Integer.compare(tierA, tierB);
                });
                break;

            case "longest-wait":
            default:
                Collections.sort(list, (a, b) -> {
                    Long lastA = a.getLastCollected();
                    Long lastB = b.getLastCollected();

                    // Null (never collected) comes first
                    if (lastA == null && lastB != null)
                        return -1;
                    if (lastA != null && lastB == null)
                        return 1;
                    if (lastA == null && lastB == null)
                        return 0;

                    return Long.compare(lastA, lastB);
                });
                break;
        }

        return list;
    }

    private int getTierOrder(String tier) {
        if (tier == null)
            return 99;
        switch (tier) {
            case "New":
                return 0;
            case "A":
                return 1;
            case "B":
                return 2;
            case "C":
                return 3;
            case "D":
                return 4;
            case "F":
                return 5;
            default:
                return 99;
        }
    }

    /**
     * Export data as JSON string.
     */
    public String exportData() {
        return prefs.exportData();
    }

    /**
     * Import data from JSON string.
     */
    public boolean importData(String json) {
        boolean success = prefs.importData(json);
        if (success) {
            loadCasinos();
        }
        return success;
    }
}
