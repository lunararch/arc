import React, { useState } from 'react';
import { api } from '../../services/api';
import './GameRegistrationForm.css';

interface GameFormData {
    name: string;
    description: string;
    version: string;
    iconUrl: string;
    gameUrl: string;
    achievements?: string[];
}

export const GameRegistrationForm: React.FC = () => {
    const [formData, setFormData] = useState<GameFormData>({
        name: '',
        description: '',
        version: '',
        iconUrl: '',
        gameUrl: ''
    });
    const [achievementsFile, setAchievementsFile] = useState<File | null>(null);
    const [loading, setLoading] = useState(false);
    const [message, setMessage] = useState<{ type: 'success' | 'error', text: string } | null>(null);

    const handleInputChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        const { name, value } = e.target;
        setFormData(prev => ({ ...prev, [name]: value }));
    };

    const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const file = e.target.files?.[0];
        if (file) {
            if (file.type !== 'application/json') {
                setMessage({ type: 'error', text: 'Please upload a JSON file' });
                return;
            }
            setAchievementsFile(file);
            setMessage(null);
        }
    };

    const parseAchievementsFile = async (file: File): Promise<string[]> => {
        return new Promise((resolve, reject) => {
            const reader = new FileReader();
            reader.onload = (e) => {
                try {
                    const json = JSON.parse(e.target?.result as string);
                    if (Array.isArray(json)) {
                        resolve(json.map(a => typeof a === 'string' ? a : JSON.stringify(a)));
                    } else if (typeof json === 'object' && json !== null && 'achievements' in json && Array.isArray(json.achievements)) {
                        resolve(json.achievements.map((a: unknown) => typeof a === 'string' ? a : JSON.stringify(a)));
                    } else {
                        reject(new Error('Invalid achievements format. Expected an array or object with "achievements" property'));
                    }
                } catch (error) {
                    reject(new Error('Invalid JSON file', error as Error));
                }
            };
            reader.onerror = () => reject(new Error('Failed to read file'));
            reader.readAsText(file);
        });
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        setLoading(true);
        setMessage(null);

        try {
            if (!formData.name || !formData.description || !formData.version || !formData.gameUrl) {
                throw new Error('Please fill in all required fields');
            }

            let achievements: string[] | undefined;
            if (achievementsFile) {
                achievements = await parseAchievementsFile(achievementsFile);
            }

            await api.registerGame({
                ...formData,
                achievements
            });

            setMessage({ type: 'success', text: `Game "${formData.name}" registered successfully!` });
            
            setFormData({
                name: '',
                description: '',
                version: '',
                iconUrl: '',
                gameUrl: ''
            });
            setAchievementsFile(null);
            
            const fileInput = document.getElementById('achievements-file') as HTMLInputElement;
            if (fileInput) fileInput.value = '';

        } catch (err) {
            const errorMessage = err instanceof Error ? err.message : 'Failed to register game';
            setMessage({ type: 'error', text: errorMessage });
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="game-registration-form">
            <div className="form-header">
                <h2>Register New Game</h2>
                <p className="form-subtitle">Add a new game to the platform catalog</p>
            </div>

            {message && (
                <div className={`alert alert-${message.type}`}>
                    {message.type === 'success' ? '✓' : '⚠'} {message.text}
                </div>
            )}

            <form onSubmit={handleSubmit}>
                <div className="form-group">
                    <label htmlFor="name">Game Name *</label>
                    <input
                        type="text"
                        id="name"
                        name="name"
                        value={formData.name}
                        onChange={handleInputChange}
                        placeholder="Enter game name"
                        required
                    />
                </div>

                <div className="form-group">
                    <label htmlFor="description">Description *</label>
                    <textarea
                        id="description"
                        name="description"
                        value={formData.description}
                        onChange={handleInputChange}
                        placeholder="Describe the game"
                        rows={4}
                        required
                    />
                </div>

                <div className="form-row">
                    <div className="form-group">
                        <label htmlFor="version">Version *</label>
                        <input
                            type="text"
                            id="version"
                            name="version"
                            value={formData.version}
                            onChange={handleInputChange}
                            placeholder="e.g., 1.0.0"
                            required
                        />
                    </div>

                    <div className="form-group">
                        <label htmlFor="iconUrl">Icon URL</label>
                        <input
                            type="url"
                            id="iconUrl"
                            name="iconUrl"
                            value={formData.iconUrl}
                            onChange={handleInputChange}
                            placeholder="https://example.com/icon.png"
                        />
                    </div>
                </div>

                <div className="form-group">
                    <label htmlFor="gameUrl">Game URL *</label>
                    <input
                        type="url"
                        id="gameUrl"
                        name="gameUrl"
                        value={formData.gameUrl}
                        onChange={handleInputChange}
                        placeholder="https://example.com/game"
                        required
                    />
                </div>

                <div className="form-group">
                    <label htmlFor="achievements-file">Achievements (JSON file)</label>
                    <div className="file-input-wrapper">
                        <input
                            type="file"
                            id="achievements-file"
                            accept=".json"
                            onChange={handleFileChange}
                        />
                        {achievementsFile && (
                            <span className="file-name">📄 {achievementsFile.name}</span>
                        )}
                    </div>
                    <small className="form-help">
                        Upload a JSON file with achievements. Format: <code>["achievement1", "achievement2"]</code> or 
                        <code>{`{"achievements": [...]}`}</code>
                    </small>
                </div>

                <div className="form-actions">
                    <button type="submit" className="btn-primary" disabled={loading}>
                        {loading ? 'Registering...' : '✓ Register Game'}
                    </button>
                </div>
            </form>
        </div>
    );
};
