import React, { useState, useMemo, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { useCasinoData } from './hooks/useCasinoData';
import Header from './components/Header';
import DashboardStats from './components/DashboardStats';
import QuickActions from './components/QuickActions';
import CasinoCard from './components/CasinoCard';
import CasinoForm from './components/CasinoForm';
import SortControls from './components/SortControls';
import AnalyticsChart from './components/AnalyticsChart';
import './index.css';
import './App.css';

import { initializeNotifications } from './utils/notifications';
import { LocalNotifications } from '@capacitor/local-notifications';

function App() {
  const {
    casinos,
    isLoaded,
    handleCollect,
    handleReset,
    handleSaveCasino,
    handleDelete
  } = useCasinoData();

  const [isFormOpen, setIsFormOpen] = useState(false);
  const [editingCasino, setEditingCasino] = useState(null);
  const [sortMode, setSortMode] = useState('longest-wait');
  const [speedRunMode, setSpeedRunMode] = useState(false);

  // Listen for Native Reset Event & Notifications
  useEffect(() => {
    // 1. Initialize Notifications
    initializeNotifications();

    // 2. Handle Notification Click (Deep Link)
    const handleNotificationClick = async (event) => {
      const { notification } = event;
      const casinoId = notification.extra?.casinoId;
      console.log("Notification clicked for casino:", casinoId);

      if (casinoId) {
        // Wait for casinos to load if necessary, but here we depend on 'casinos' state which might be stale in closure?
        // Actually, best to just use a ref or depend on casinos change if we need to find it directly.
        // Simplified: Just open the form or highlight. 
        // Since we don't have easy access to the latest 'casinos' inside this closure without adding it to dependency (re-binding listener),
        // let's just emit a custom event or use a state update if valid.

        // NOTE: For now, we will just try to setEditing if we can find it in the current closure or rely on a lookup helper?
        // Re-binding overly frequent is bad.
        // Alternative: Just set a "pendingDeepLink" state and handle it in a separate effect.
      }
    };

    // Better approach for Deep Link:
    // We need to find the casino in the list.
    // Let's just listen; proper heavy lifting might require a ref to 'casinos' or context.
    const notifListener = LocalNotifications.addListener('localNotificationActionPerformed', (action) => {
      const casinoId = action.notification.extra?.casinoId;
      if (casinoId) {
        // Dispatch a custom event so we can handle it where "casinos" is accessible or just effect hook it
        window.dispatchEvent(new CustomEvent('casino-deep-link', { detail: { casinoId } }));
      }
    });

    const handleNativeReset = () => {
      alert("Native Reset Button Clicked! (Select a casino to reset)");
    };

    window.addEventListener('native-reset-click', handleNativeReset);

    // cleanup
    return () => {
      window.removeEventListener('native-reset-click', handleNativeReset);
      notifListener.then(handle => handle.remove());
    };
  }, []);

  // Effect to handle Deep Link Event when casinos are loaded
  useEffect(() => {
    const handleDeepLink = (e) => {
      if (!isLoaded) return; // Can't do much yet
      const casinoId = e.detail.casinoId;
      const target = casinos.find(c => c.id === casinoId || c.name === casinoId);
      if (target) {
        setEditingCasino(target);
        setIsFormOpen(true);
      }
    };

    window.addEventListener('casino-deep-link', handleDeepLink);
    return () => window.removeEventListener('casino-deep-link', handleDeepLink);
  }, [casinos, isLoaded]);

  // Sorting Logic

  // Sorting Logic
  const sortedCasinos = useMemo(() => {
    let list = casinos.filter(c => !c.hidden);

    if (speedRunMode) {
      list = list.filter(c => c.tier === 'A' || c.tier === 'B');
    }

    if (sortMode === 'alphabetical') {
      return list.sort((a, b) => a.name.localeCompare(b.name));
    }

    if (sortMode === 'tier') {
      const tiers = { 'A': 1, 'B': 2, 'C': 3, 'D': 4, 'F': 5, 'New': 0 };
      return list.sort((a, b) => {
        const tA = tiers[a.tier] || 99;
        const tB = tiers[b.tier] || 99;
        return tA - tB;
      });
    }

    // Default: Longest Wait
    return list.sort((a, b) => {
      if (a.lastCollected === null && b.lastCollected !== null) return -1;
      if (a.lastCollected !== null && b.lastCollected === null) return 1;
      if (a.lastCollected === null && b.lastCollected === null) return 0;
      return a.lastCollected - b.lastCollected;
    });

  }, [casinos, sortMode, speedRunMode]);

  // Handlers
  const openAddForm = () => {
    setEditingCasino(null);
    setIsFormOpen(true);
  };

  const handleEdit = (casino) => {
    setEditingCasino(casino);
    setIsFormOpen(true);
  };

  const handleLaunchTop5 = () => {
    let list = [...casinos];
    list.sort((a, b) => {
      if (a.lastCollected === null && b.lastCollected !== null) return -1;
      if (a.lastCollected !== null && b.lastCollected === null) return 1;
      if (a.lastCollected === null && b.lastCollected === null) return 0;
      return a.lastCollected - b.lastCollected;
    });

    const top5 = list.slice(0, 5);
    if (top5.length === 0) {
      alert("No casinos found to launch.");
      return;
    }
    if (!window.confirm(`Launch these 5?\n\n${top5.map(c => c.name).join('\n')}`)) {
      return;
    }
    top5.forEach(c => {
      if (c.url) window.open(c.url, '_blank');
    });
  };

  if (!isLoaded) return <div className="loading-screen">Loading Tracker...</div>;

  return (
    <div className="app-container">
      <div className="content-width">
        <Header onAddClick={openAddForm} />

        <QuickActions onLaunchTop5={handleLaunchTop5} />

        <DashboardStats casinos={casinos} />

        <AnalyticsChart casinos={casinos} />

        <div className="toolbar">
          <SortControls currentSort={sortMode} onSortChange={setSortMode} />
          <div className="speed-run-toggle" onClick={() => setSpeedRunMode(!speedRunMode)}>
            <div className={`toggle-pill ${speedRunMode ? 'active' : ''}`}>
              {speedRunMode ? 'Speed Run ON' : 'Speed Run OFF'}
            </div>
          </div>
        </div>

        <motion.div layout className="casino-grid">
          <AnimatePresence>
            {sortedCasinos.map((casino) => (
              <CasinoCard
                key={casino.id || casino.name}
                casino={casino}
                onCollect={handleCollect}
                onEdit={handleEdit}
                onDelete={handleDelete}
                onReset={handleReset}
              />
            ))}
          </AnimatePresence>
        </motion.div>

        <CasinoForm
          isOpen={isFormOpen}
          onClose={() => setIsFormOpen(false)}
          onSave={handleSaveCasino}
          initialData={editingCasino}
        />
      </div>
    </div>
  );
}

export default App;
