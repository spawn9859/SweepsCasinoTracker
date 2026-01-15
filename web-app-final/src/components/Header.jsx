import React from 'react';
import { Plus, Trophy } from 'lucide-react';

const Header = ({ onAddClick }) => {
    return (
        <header className="app-header">
            <div className="header-branding">
                <div className="logo-icon"><Trophy size={24} color="#fbbf24" /></div>
                <div>
                    <h1>Bonus Tracker</h1>
                    <p className="subtitle">Daily Claims Dashboard</p>
                </div>
            </div>
            <button className="glass-button primary-action" onClick={onAddClick}>
                <Plus size={20} />
                Add Casino
            </button>
        </header>
    );
};

export default Header;
