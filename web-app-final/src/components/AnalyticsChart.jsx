import React, { useMemo } from 'react';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, Cell } from 'recharts';

const AnalyticsChart = ({ casinos }) => {
    const data = useMemo(() => {
        // 1. Flatten all history
        const allEvents = [];
        casinos.forEach(c => {
            if (c.history && Array.isArray(c.history)) {
                c.history.forEach(ts => {
                    allEvents.push({ ts, bonus: c.bonus });
                });
            } else if (c.lastCollected) {
                // Fallback for legacy data (only has lastCollected)
                // Only count if it was "today"? No, we can't infer past history from lastCollected alone except the single point.
                // We'll mostly rely on new 'history' field.
                // But we can include 'lastCollected' if it's not in history (transition period)
                // Simplified: just rely on history.
            }
        });

        // 2. Aggregate by day for current month
        const now = new Date();
        const currentMonth = now.getMonth();
        const currentYear = now.getFullYear();

        const daysInMonth = new Date(currentYear, currentMonth + 1, 0).getDate();
        const dailyTotals = new Array(daysInMonth).fill(0);

        allEvents.forEach(e => {
            const date = new Date(e.ts);
            if (date.getMonth() === currentMonth && date.getFullYear() === currentYear) {
                const day = date.getDate(); // 1-31

                // Parse bonus
                const bonusStr = e.bonus || "$0";
                const val = parseFloat(bonusStr.replace('$', '').replace(',', '')) || 0;

                dailyTotals[day - 1] += val;
            }
        });

        // 3. Format for Recharts
        return dailyTotals.map((total, idx) => ({
            day: idx + 1,
            amount: parseFloat(total.toFixed(2))
        }));
    }, [casinos]);

    // Styling logic for "today"
    const currentDay = new Date().getDate();

    return (
        <div className="analytics-container" style={{
            background: 'rgba(15, 23, 42, 0.6)',
            backdropFilter: 'blur(12px)',
            borderRadius: '1rem',
            padding: '1.5rem',
            marginBottom: '1rem',
            border: '1px solid rgba(255, 255, 255, 0.1)'
        }}>
            <h3 style={{ color: '#fff', margin: '0 0 1rem 0', fontSize: '1.1rem', fontWeight: '500' }}>
                Monthly Harvest ({new Date().toLocaleString('default', { month: 'long' })})
            </h3>

            <div style={{ height: 200, width: '100%' }}>
                <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={data}>
                        <XAxis
                            dataKey="day"
                            tick={{ fill: '#94a3b8', fontSize: 12 }}
                            axisLine={false}
                            tickLine={false}
                            interval={2} // Show every 3rd day to avoid clutter
                        />
                        <Tooltip
                            contentStyle={{ background: '#1e293b', border: 'none', borderRadius: '8px', color: '#fff' }}
                            itemStyle={{ color: '#fbbf24' }}
                            formatter={(value) => [`$${value}`, 'Collected']}
                            labelFormatter={(label) => `Day ${label}`}
                        />
                        <Bar dataKey="amount" radius={[4, 4, 0, 0]}>
                            {data.map((entry, index) => (
                                <Cell
                                    key={`cell-${index}`}
                                    fill={entry.day === currentDay ? '#fbbf24' : '#475569'}
                                />
                            ))}
                        </Bar>
                    </BarChart>
                </ResponsiveContainer>
            </div>

            <div className="analytics-footer" style={{ display: 'flex', justifyContent: 'space-between', marginTop: '0.5rem', color: '#94a3b8', fontSize: '0.9rem' }}>
                <span>Total: ${data.reduce((acc, curr) => acc + curr.amount, 0).toFixed(2)}</span>
                <span>Peak: ${Math.max(...data.map(d => d.amount)).toFixed(2)}</span>
            </div>
        </div>
    );
};

export default AnalyticsChart;
