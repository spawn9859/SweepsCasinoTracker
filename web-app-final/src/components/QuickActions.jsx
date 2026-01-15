import React from 'react';
import { Play } from 'lucide-react';

const QuickActions = ({ onLaunchTop5 }) => {
    return (
        <div className="quick-actions" style={{ marginBottom: '1rem', display: 'flex', gap: '1rem' }}>
            <button
                className="glass-button secondary-action"
                onClick={onLaunchTop5}
                style={{
                    width: '100%',
                    justifyContent: 'center',
                    background: 'rgba(251, 191, 36, 0.1)',
                    border: '1px solid rgba(251, 191, 36, 0.3)',
                    color: '#fbbf24'
                }}
            >
                <Play size={20} />
                Launch Top 5 (Speed Run)
            </button>
        </div>
    );
};

export default QuickActions;
