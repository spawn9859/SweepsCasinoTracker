export const parseFrequencyToMs = (freq) => {
    if (!freq) return 24 * 60 * 60 * 1000;
    const lower = freq.toLowerCase();
    let hours = 24;

    if (lower.includes('day') || lower.includes('24hr')) hours = 24;
    else if (lower.includes('6hr')) hours = 6;
    else if (lower.includes('1hr') || lower.includes('hour')) hours = 1;
    else {
        const match = lower.match(/(\d+)/);
        if (match) hours = parseInt(match[0], 10);
    }
    return hours * 60 * 60 * 1000;
};
