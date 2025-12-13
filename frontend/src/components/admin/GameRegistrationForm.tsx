import React, {useState} from 'react';
import {Alert, Box, Button, Card, CardContent, Grid, Stack, TextField, Typography,} from '@mui/material';
import {api} from '../../services/api';

interface GameFormData {
    name: string;
    description: string;
    version: string;
    iconUrl: string;
    gameUrl: string;
    achievements?: string[];
}

export const GameRegistrationForm = () => {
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
        const {name, value} = e.target;
        setFormData(prev => ({...prev, [name]: value}));
    };

    const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const file = e.target.files?.[0];
        if (file) {
            if (file.type !== 'application/json') {
                setMessage({type: 'error', text: 'Please upload a JSON file'});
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
                    reject(new Error('Invalid JSON file'));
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

            setMessage({type: 'success', text: `Game "${formData.name}" registered successfully!`});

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
            setMessage({type: 'error', text: errorMessage});
        } finally {
            setLoading(false);
        }
    };

    return (
        <Card sx={{maxWidth: 800, mx: 'auto'}}>
            <CardContent sx={{p: 4}}>
                <Box sx={{mb: 3}}>
                    <Typography variant="h5" gutterBottom>
                        Register New Game
                    </Typography>
                    <Typography variant="body2" color="text.secondary">
                        Add a new game to the platform catalog
                    </Typography>
                </Box>

                {message && (
                    <Alert severity={message.type} sx={{mb: 3}}>
                        {message.text}
                    </Alert>
                )}

                <form onSubmit={handleSubmit}>
                    <Stack spacing={3}>
                        <TextField
                            label="Game Name"
                            name="name"
                            value={formData.name}
                            onChange={handleInputChange}
                            required
                            fullWidth
                        />

                        <TextField
                            label="Description"
                            name="description"
                            value={formData.description}
                            onChange={handleInputChange}
                            multiline
                            rows={4}
                            required
                            fullWidth
                        />

                        <Grid container spacing={2}>
                            <Grid size={{xs: 12, sm: 6}}>
                                <TextField
                                    label="Version"
                                    name="version"
                                    value={formData.version}
                                    onChange={handleInputChange}
                                    placeholder="e.g., 1.0.0"
                                    required
                                    fullWidth
                                />
                            </Grid>
                            <Grid size={{xs: 12, sm: 6}}>
                                <TextField
                                    label="Icon URL"
                                    name="iconUrl"
                                    type="url"
                                    value={formData.iconUrl}
                                    onChange={handleInputChange}
                                    placeholder="https://example.com/icon.png"
                                    fullWidth
                                />
                            </Grid>
                        </Grid>

                        <TextField
                            label="Game URL"
                            name="gameUrl"
                            type="url"
                            value={formData.gameUrl}
                            onChange={handleInputChange}
                            placeholder="https://example.com/game"
                            required
                            fullWidth
                        />

                        <Box>
                            <Typography variant="body2" gutterBottom>
                                Achievements (JSON file)
                            </Typography>
                            <Button variant="outlined" component="label" fullWidth>
                                {achievementsFile ? `📄 ${achievementsFile.name}` : 'Upload Achievements File'}
                                <input
                                    id="achievements-file"
                                    type="file"
                                    accept=".json"
                                    onChange={handleFileChange}
                                    hidden
                                />
                            </Button>
                            <Typography variant="caption" color="text.secondary" sx={{mt: 1, display: 'block'}}>
                                Upload a JSON file with achievements. Format: <code>["achievement1",
                                "achievement2"]</code> or{' '}
                                <code>{`{"achievements": [...]}`}</code>
                            </Typography>
                        </Box>

                        <Button type="submit" variant="contained" size="large" disabled={loading} fullWidth>
                            {loading ? 'Registering...' : '✓ Register Game'}
                        </Button>
                    </Stack>
                </form>
            </CardContent>
        </Card>
    );
};