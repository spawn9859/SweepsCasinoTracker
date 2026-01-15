import React, { useState, useEffect } from 'react';
import { motion } from 'framer-motion';
import { ExternalLink, Edit2, Trash2, RotateCcw, CheckCircle, Clock } from 'lucide-react';
import './CasinoCard.css';

const parseFrequency = (freq) => {
    if (!freq) return 24;
    const lower = freq.toLowerCase();
    if (lower.includes('day') || lower.includes('24hr')) return 24;
    if (lower.includes('6hr')) return 6;
    if (lower.includes('1hr') || lower.includes('hour')) return 1;

    if (lower.includes('min')) {
        const match = lower.match(/(\d+)/);
        if (match) return parseInt(match[0], 10) / 60;
    }
    if (lower.includes('sec')) {
        const match = lower.match(/(\d+)/);
        if (match) return parseInt(match[0], 10) / 3600;
    }

    const match = lower.match(/(\d+(\.\d+)?)/);
    if (match) return parseFloat(match[0]);
    return 24;
};

const formatTimeRemaining = (ms) => {
    if (ms <= 0) return 'Ready';
    const totalSeconds = ms / 1000;
    const hours = Math.floor(totalSeconds / 3600);
    const minutes = Math.floor((totalSeconds % 3600) / 60);
    return `${hours}h ${minutes}m`;
};

// Sub-component for individual timers
const TimerItem = ({ timer, onCollect, onReset }) => {
    const [timeLeft, setTimeLeft] = useState(null);
    const [isReady, setIsReady] = useState(true);

    useEffect(() => {
        const checkStatus = () => {
            if (!timer.lastCollected) {
                setIsReady(true);
                setTimeLeft(0);
                return;
            }
            const now = Date.now();
            const freqHours = parseFrequency(timer.frequency);
            const nextAvailable = timer.lastCollected + (freqHours * 60 * 60 * 1000);

            if (now >= nextAvailable) {
                setIsReady(true);
                setTimeLeft(0);
            } else {
                setIsReady(false);
                setTimeLeft(nextAvailable - now);
            }
        };
        checkStatus();
        const interval = setInterval(checkStatus, 60000);
        return () => clearInterval(interval);
    }, [timer.lastCollected, timer.frequency]);

    const handleCustomCollect = (e) => {
        e.stopPropagation();
        const hoursAgo = prompt("How many hours ago did you collect this? (0 for now)");
        if (hoursAgo === null) return; // Cancelled
        const hours = parseFloat(hoursAgo);
        if (isNaN(hours)) return;

        const timestamp = Date.now() - (hours * 60 * 60 * 1000);
        onCollect(timer.id, timestamp);
    };

    return (
        <div className="timer-item">
            <div className="timer-info">
                <span className="timer-name">{timer.name}</span>
                <span className="timer-freq">({timer.frequency})</span>
            </div>
            <div className="timer-actions">
                {/* Custom Offset Collect (Clock Icon) */}
                {isReady && (
                    <button
                        className="icon-btn small-action"
                        onClick={handleCustomCollect}
                        title="Custom Time Collect"
                    >
                        <Clock size={14} />
                    </button>
                )}

                <button
                    className={`action-btn compact ${isReady ? 'btn-ready' : 'btn-reset'}`}
                    onClick={(e) => {
                        e.stopPropagation();
                        if (isReady) onCollect(timer.id);
                        else onReset(timer.id);
                    }}
                >
                    {isReady ? (
                        <>
                            <CheckCircle size={14} />
                            <span>Collect</span>
                        </>
                    ) : (
                        <>
                            <RotateCcw size={14} />
                            <span>{formatTimeRemaining(timeLeft)}</span>
                        </>
                    )}
                </button>
            </div>
        </div>
    );
};

const CasinoCard = ({ casino, onCollect, onEdit, onDelete, onReset }) => {
    const getTierColorClass = (tier) => {
        if (tier === 'A') return 'tier-gold';
        if (tier === 'B') return 'tier-silver';
        if (tier === 'New') return 'tier-new';
        return 'tier-standard';
    };

    // Safely get timers, defaulting to migrated structure if somehow missing
    const timers = casino.timers || [{ id: 'default', name: 'Daily', frequency: casino.frequency || '24hr', lastCollected: casino.lastCollected }];

    return (
        <motion.div
            layout
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, scale: 0.9 }}
            transition={{ duration: 0.3 }}
            className={`casino-card glass-panel`}
        >
            <div className="card-content-wrapper">
                <div className="card-top-row">
                    <div className="card-identity">
                        <h3 className="card-name">{casino.name}</h3>
                        <span className={`tier-badge ${getTierColorClass(casino.tier)}`}>{casino.tier}</span>
                    </div>
                    <div className="card-actions-mini">
                        <button onClick={() => onEdit(casino)} className="icon-btn" title="Edit">
                            <Edit2 size={14} />
                        </button>
                        <button onClick={() => onDelete(casino.id || casino.name)} className="icon-btn delete" title="Delete">
                            <Trash2 size={14} />
                        </button>
                    </div>
                </div>

                <div className="bonus-pill">
                    {casino.bonus}
                </div>

                {casino.collection_path && (
                    <div className="collection-instruction-box">
                        <span className="instruction-label">PATH:</span>
                        <span className="instruction-text">{casino.collection_path}</span>
                    </div>
                )}

                <div className="card-footer-actions">
                    <a href={casino.url} target="_blank" rel="noopener noreferrer" className="glass-button visit-btn" style={{ flex: 0 }}>
                        <ExternalLink size={16} />
                    </a>

                    <div className="timers-container">
                        {timers.map(timer => (
                            <TimerItem
                                key={timer.id}
                                timer={timer}
                                onCollect={(timerId, timestamp) => onCollect(casino.id || casino.name, timerId, timestamp)}
                                onReset={(timerId) => onReset(casino.id || casino.name, timerId)}
                            />
                        ))}
                    </div>
                </div>
            </div>
        </motion.div >
    );
};

export default CasinoCard;
