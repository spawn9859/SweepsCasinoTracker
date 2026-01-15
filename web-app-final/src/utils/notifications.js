import { LocalNotifications } from '@capacitor/local-notifications';

// --- Constants ---
const CHANNEL_ID = 'high_priority_bonuses';
const CHANNEL_NAME = 'High Priority Bonuses';

// --- Helper: Parse Frequency to Hours ---
// Duplicate logic from CasinoCard to ensure consistency, 
// or ideally this should be a shared utility. For now keeping it self-contained or importing if possible.
// Since CasinoCard has it locally defined, I'll redefine it here for safety to avoid react component imports in potential non-react contexts (though this is a hook utility).
const parseFrequencyToHours = (freq) => {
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

// --- Core Functions ---

/**
 * Initialize notifications: request permissions and create channel.
 */
export const initializeNotifications = async () => {
    try {
        const permStatus = await LocalNotifications.checkPermissions();

        if (permStatus.display !== 'granted') {
            const request = await LocalNotifications.requestPermissions();
            if (request.display !== 'granted') {
                console.warn('Notification permissions denied.');
                return;
            }
        }

        // Create Channel (Android Only)
        await LocalNotifications.createChannel({
            id: CHANNEL_ID,
            name: CHANNEL_NAME,
            description: 'Notifications for ready casino bonuses',
            importance: 5, // Max importance
            visibility: 1, // Public
            vibration: true,
        });

    } catch (error) {
        console.error('Error initializing notifications:', error);
    }
};

/**
 * Schedule a notification for a specific casino timer.
 * @param {Object} casino - The casino object
 * @param {Object} timer - The timer object (id, frequency, lastCollected)
 */
export const scheduleBonusNotification = async (casino, timer) => {
    if (!timer.lastCollected) return;

    const freqHours = parseFrequencyToHours(timer.frequency);
    const readyTime = timer.lastCollected + (freqHours * 60 * 60 * 1000);
    const now = Date.now();

    // If already ready, don't schedule (or schedule distinct "missed" one? For now, standard logic: only future)
    if (readyTime <= now) return;

    const notifId = generateNotificationId(casino.id || casino.name, timer.id);

    try {
        // Cancel any existing for this timer to avoid dupes
        await cancelBonusNotification(casino.id || casino.name, timer.id);

        await LocalNotifications.schedule({
            notifications: [
                {
                    title: `${casino.name} Bonus Ready!`,
                    body: `Collect your ${casino.bonus || 'bonus'} now.`,
                    id: notifId,
                    schedule: { at: new Date(readyTime) },
                    channelId: CHANNEL_ID,
                    smallIcon: 'ic_stat_notification', // Ensure this resource exists or use default
                    extra: {
                        casinoId: casino.id || casino.name,
                        timerId: timer.id
                    }
                }
            ]
        });
        console.log(`Scheduled notification for ${casino.name} at ${new Date(readyTime).toLocaleTimeString()}`);
    } catch (error) {
        console.error('Error scheduling notification:', error);
    }
};

/**
 * Cancel a notification for a specific casino timer.
 */
export const cancelBonusNotification = async (casinoId, timerId) => {
    const notifId = generateNotificationId(casinoId, timerId);
    try {
        await LocalNotifications.cancel({ notifications: [{ id: notifId }] });
    } catch (error) {
        // Prepare for instance where it doesn't exist? Plugin usually handles gracefully.
        console.error('Error cancelling notification:', error);
    }
};

// --- Internal Helper ---
// Generate a unique 32-bit integer ID from strings for Android notification compatibility
const generateNotificationId = (casinoId, timerId) => {
    const str = `${casinoId}-${timerId}`;
    let hash = 0;
    for (let i = 0; i < str.length; i++) {
        const char = str.charCodeAt(i);
        hash = ((hash << 5) - hash) + char;
        hash = hash & hash; // Convert to 32bit integer
    }
    return Math.abs(hash); // Notifications IDs usually positive int
};
