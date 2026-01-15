import React, { useMemo } from 'react';
import { parseFrequencyToMs } from '../utils/timeUtils';
import { parseBonus } from '../utils/formatUtils';

const DashboardStats = ({ casinos }) => {
    const stats = useMemo(() => {
        const now = Date.now();
        const startOfDay = new Date();
        startOfDay.setHours(0, 0, 0, 0);
        const startOfDayMs = startOfDay.getTime();

        let collectedToday = 0;
        let remainingAvailable = 0;

        casinos.filter(c => !c.hidden).forEach(c => {
            // Collected Today
            if (c.lastCollected && c.lastCollected >= startOfDayMs) {
                collectedToday += parseBonus(c.bonus);
            }

            // Remaining Available
            let isReady = true;
            if (c.lastCollected) {
                const freqMs = parseFrequencyToMs(c.frequency);
                const nextAvailable = c.lastCollected + freqMs;

                if (now < nextAvailable) {
                    isReady = false;
                }
            }

            if (isReady) {
                remainingAvailable += parseBonus(c.bonus);
            }
        });

        return {
            collectedToday: collectedToday.toFixed(2),
            remainingAvailable: remainingAvailable.toFixed(2)
        };
    }, [casinos]);

    return (
        <div className="dashboard-sticky">
            <div className="stat-item">
                <span className="stat-label">Collected Today</span>
                <span className="stat-value highlight">${stats.collectedToday}</span>
            </div>
            <div className="stat-item">
                <span className="stat-label">Available</span>
                <span className="stat-value">${stats.remainingAvailable}</span>
            </div>
        </div>
    );
};

export default DashboardStats;
