import React, { useState, useEffect } from 'react';
import { X, Save, Plus, Trash2 } from 'lucide-react';
import { motion, AnimatePresence } from 'framer-motion';
import './CasinoForm.css';

const CasinoForm = ({ isOpen, onClose, onSave, initialData }) => {
    const [formData, setFormData] = useState({
        name: '',
        url: '',
        tier: 'D',
        bonus: '',
        collection_path: '',
        id: null,
        timers: []
    });

    useEffect(() => {
        if (initialData) {
            setFormData({
                ...initialData,
                timers: initialData.timers && initialData.timers.length > 0
                    ? initialData.timers
                    : [{ id: 'default', name: 'Daily Bonus', frequency: initialData.frequency || '24hr', lastCollected: initialData.lastCollected }]
            });
        } else {
            setFormData({
                name: '',
                url: '',
                tier: 'D',
                bonus: '',
                collection_path: '',
                id: null,
                timers: [{ id: Date.now().toString(), name: 'Daily Bonus', frequency: '24hr', lastCollected: null }]
            });
        }
    }, [initialData, isOpen]);

    const handleChange = (e) => {
        const { name, value } = e.target;
        setFormData(prev => ({ ...prev, [name]: value }));
    };

    const handleTimerChange = (index, field, value) => {
        const newTimers = [...formData.timers];
        newTimers[index] = { ...newTimers[index], [field]: value };
        setFormData(prev => ({ ...prev, timers: newTimers }));
    };

    const addTimer = () => {
        setFormData(prev => ({
            ...prev,
            timers: [...prev.timers, { id: Date.now().toString(), name: 'Bonus', frequency: '24hr', lastCollected: null }]
        }));
    };

    const removeTimer = (index) => {
        if (formData.timers.length <= 1) return; // Prevent deleting last timer
        const newTimers = formData.timers.filter((_, i) => i !== index);
        setFormData(prev => ({ ...prev, timers: newTimers }));
    };

    const handleSubmit = (e) => {
        e.preventDefault();
        onSave(formData);
        onClose();
    };

    return (
        <AnimatePresence>
            {isOpen && (
                <div className="modal-overlay">
                    <motion.div
                        className="modal-container glass-panel"
                        initial={{ opacity: 0, scale: 0.95, y: 20 }}
                        animate={{ opacity: 1, scale: 1, y: 0 }}
                        exit={{ opacity: 0, scale: 0.95, y: 20 }}
                        transition={{ duration: 0.2 }}
                    >
                        <div className="modal-header">
                            <h2>{initialData ? 'Edit Casino' : 'Add New Casino'}</h2>
                            <button onClick={onClose} className="close-btn" aria-label="Close">
                                <X size={20} />
                            </button>
                        </div>

                        <form onSubmit={handleSubmit} className="modal-form">
                            <div className="form-group">
                                <label>Casino Name</label>
                                <input
                                    type="text"
                                    name="name"
                                    value={formData.name}
                                    onChange={handleChange}
                                    required
                                    className="glass-input"
                                    placeholder="e.g. CrownCoins"
                                />
                            </div>

                            <div className="form-group">
                                <label>URL</label>
                                <input
                                    type="url"
                                    name="url"
                                    value={formData.url}
                                    onChange={handleChange}
                                    required
                                    className="glass-input"
                                    placeholder="https://..."
                                />
                            </div>

                            <div className="form-row">
                                <div className="form-group">
                                    <label>Tier</label>
                                    <select
                                        name="tier"
                                        value={formData.tier}
                                        onChange={handleChange}
                                        className="glass-input"
                                    >
                                        <option value="A">Tier A (Gold)</option>
                                        <option value="B">Tier B (Silver)</option>
                                        <option value="C">Tier C</option>
                                        <option value="D">Tier D</option>
                                        <option value="F">Tier F</option>
                                        <option value="New">New</option>
                                    </select>
                                </div>

                                <div className="form-group">
                                    <label>Bonus Amount (Est.)</label>
                                    <input
                                        type="text"
                                        name="bonus"
                                        value={formData.bonus}
                                        onChange={handleChange}
                                        className="glass-input"
                                        placeholder="$1.00"
                                    />
                                </div>
                            </div>

                            <div className="form-group">
                                <label>Collection Path / Notes</label>
                                <input
                                    type="text"
                                    name="collection_path"
                                    value={formData.collection_path}
                                    onChange={handleChange}
                                    className="glass-input"
                                    placeholder="e.g. Profile -> Daily Bonus"
                                />
                            </div>

                            <div className="timers-section">
                                <div className="timers-header">
                                    <label>Timers</label>
                                    <button type="button" onClick={addTimer} className="icon-btn small-action" title="Add Timer">
                                        <Plus size={16} />
                                    </button>
                                </div>
                                <div className="timers-list-edit">
                                    {formData.timers.map((timer, index) => (
                                        <div key={timer.id || index} className="timer-edit-row">
                                            <input
                                                type="text"
                                                placeholder="Name (e.g. Daily)"
                                                value={timer.name}
                                                onChange={(e) => handleTimerChange(index, 'name', e.target.value)}
                                                className="glass-input small"
                                            />
                                            <input
                                                type="text"
                                                placeholder="Freq (e.g. 24hr)"
                                                value={timer.frequency}
                                                onChange={(e) => handleTimerChange(index, 'frequency', e.target.value)}
                                                className="glass-input small"
                                            />
                                            {formData.timers.length > 1 && (
                                                <button type="button" onClick={() => removeTimer(index)} className="icon-btn delete">
                                                    <Trash2 size={16} />
                                                </button>
                                            )}
                                        </div>
                                    ))}
                                </div>
                            </div>

                            <div className="modal-footer">
                                <button type="button" onClick={onClose} className="glass-button secondary">
                                    Cancel
                                </button>
                                <button type="submit" className="glass-button primary">
                                    <Save size={18} />
                                    Save Casino
                                </button>
                            </div>
                        </form>
                    </motion.div>
                </div>
            )}
        </AnimatePresence>
    );
};

export default CasinoForm;
