import { useState, useEffect } from 'react';
import initialData from '../data/casino_data.json';
import { scheduleBonusNotification, cancelBonusNotification } from '../utils/notifications';

export const useCasinoData = () => {
    const [casinos, setCasinos] = useState([]);
    const [isLoaded, setIsLoaded] = useState(false);

    // Load data
    useEffect(() => {
        const savedData = localStorage.getItem('casinoTrackerData');
        const savedDeleted = localStorage.getItem('deletedCasinos');
        const deletedIds = savedDeleted ? JSON.parse(savedDeleted) : [];

        let loadedCasinos = [];

        if (savedData) {
            const parsedSaved = JSON.parse(savedData);

            // Merge saved data with initial data
            const mergedSaved = parsedSaved.map(saved => {
                const defaultItem = initialData.find(d => d.name === saved.name);
                let finalItem = saved;

                if (defaultItem) {
                    finalItem = {
                        ...defaultItem,
                        ...saved,
                        id: saved.id || saved.name
                    };
                }
                // Migration: Ensure 'timers' array exists
                if (!finalItem.timers) {
                    finalItem.timers = [{
                        id: 'default',
                        name: 'Daily Bonus',
                        frequency: finalItem.frequency || '24hr',
                        lastCollected: finalItem.lastCollected
                    }];
                }
                return finalItem;
            });

            loadedCasinos = mergedSaved;

            // Check for NEW defaults
            initialData.forEach(def => {
                const defId = def.name;
                if (deletedIds.includes(defId)) return;

                if (!loadedCasinos.find(c => c.name === def.name || (c.hidden && c.name === def.name))) {
                    loadedCasinos.push({
                        ...def,
                        lastCollected: null,
                        id: def.name,
                        timers: [{ id: 'default', name: 'Daily Bonus', frequency: def.frequency || '24hr', lastCollected: null }]
                    });
                }
            });

        } else {
            // First load: Filter out deleted defaults
            loadedCasinos = initialData
                .filter(c => !deletedIds.includes(c.name))
                .map(c => ({
                    ...c,
                    id: c.name,
                    timers: [{ id: 'default', name: 'Daily Bonus', frequency: c.frequency || '24hr', lastCollected: null }]
                }));
        }

        setCasinos(loadedCasinos);
        setIsLoaded(true);
    }, []);

    // Save changes
    const saveToStorage = (updatedList) => {
        setCasinos(updatedList);
        localStorage.setItem('casinoTrackerData', JSON.stringify(updatedList));
    };

    const saveDeleted = (id) => {
        const savedDeleted = localStorage.getItem('deletedCasinos');
        const deletedIds = savedDeleted ? JSON.parse(savedDeleted) : [];
        if (!deletedIds.includes(id)) {
            const updatedDeleted = [...deletedIds, id];
            localStorage.setItem('deletedCasinos', JSON.stringify(updatedDeleted));
        }
    };

    // Actions
    const handleCollect = (casinoId, timerId = 'default', customTimestamp = null) => {
        const now = customTimestamp || Date.now();
        const updated = casinos.map(c => {
            if (c.id === casinoId || c.name === casinoId) {
                const updatedTimers = (c.timers || []).map(t => {
                    if (t.id === timerId) {
                        return { ...t, lastCollected: now };
                    }
                    return t;
                });

                let newLastCollected = c.lastCollected;
                if (timerId === 'default') {
                    newLastCollected = now;
                }

                const prevHistory = c.history || [];
                const history = [...prevHistory, now];

                // Notification Logic
                if (timerId !== 'default' || (timerId === 'default' && updatedTimers.length === 1)) {
                    // Find the updated timer object
                    const scheduledTimer = updatedTimers.find(t => t.id === timerId);
                    // Schedule notification
                    scheduleBonusNotification(c, scheduledTimer);
                }

                return { ...c, lastCollected: newLastCollected, timers: updatedTimers, history };
            }
            return c;
        });
        saveToStorage(updated);
    };

    const handleReset = (casinoId, timerId = 'default') => {
        if (!window.confirm("Reset this timer?")) return;
        const updated = casinos.map(c => {
            if (c.id === casinoId || c.name === casinoId) {
                const updatedTimers = (c.timers || []).map(t => {
                    if (t.id === timerId) {
                        return { ...t, lastCollected: null };
                    }
                    return t;
                });

                let newLastCollected = c.lastCollected;
                if (timerId === 'default') newLastCollected = null;

                // Cancel Notification
                cancelBonusNotification(casinoId, timerId);

                return { ...c, lastCollected: newLastCollected, timers: updatedTimers };
            }
            return c;
        });
        saveToStorage(updated);
    };

    const handleSaveCasino = (casinoData) => {
        let updatedList;
        if (casinoData.id) {
            updatedList = casinos.map(c => (c.id === casinoData.id || c.name === casinoData.id) ? { ...c, ...casinoData } : c);
        } else {
            const newCasino = {
                ...casinoData,
                id: Date.now().toString(),
                lastCollected: null,
                timers: [{ id: 'default', name: 'Daily Bonus', frequency: casinoData.frequency || '24hr', lastCollected: null }]
            };
            updatedList = [...casinos, newCasino];
        }
        saveToStorage(updatedList);
    };

    const handleDelete = (id) => {
        if (window.confirm('Delete this casino?')) {
            const updatedList = casinos.filter(c => c.id !== id && c.name !== id);
            saveToStorage(updatedList);
            // Cancel all notifications for this casino
            const casinoToDelete = casinos.find(c => c.id === id || c.name === id);
            if (casinoToDelete && casinoToDelete.timers) {
                casinoToDelete.timers.forEach(t => cancelBonusNotification(id, t.id));
            }
            saveDeleted(id);
        }
    };

    return {
        casinos,
        isLoaded,
        handleCollect,
        handleReset,
        handleSaveCasino,
        handleDelete
    };
};
