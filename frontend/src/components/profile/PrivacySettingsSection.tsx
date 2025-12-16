import {useEffect, useState} from 'react';
import {
    Alert,
    Box,
    Button,
    Card,
    CardContent,
    CircularProgress,
    Divider,
    Stack,
    Switch,
    Typography,
} from '@mui/material';
import {Lock, Public} from '@mui/icons-material';
import {usePrivacySettings, useUpdatePrivacySettings} from '../../hooks/useProfile';
import type {PrivacySettings} from '../../types/profile';

interface PrivacySettingRowProps {
    label: string;
    description: string;
    value: boolean;
    onChange: (value: boolean) => void;
}

function PrivacySettingRow({label, description, value, onChange}: PrivacySettingRowProps) {
    return (
        <Box sx={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            py: 1.5,
        }}>
            <Box sx={{flex: 1}}>
                <Typography variant="subtitle1" fontWeight={500}>
                    {label}
                </Typography>
                <Typography variant="body2" color="text.secondary">
                    {description}
                </Typography>
            </Box>
            <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                <Box sx={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: 0.5,
                    color: value ? 'success.main' : 'warning.main',
                }}>
                    {value ? <Public fontSize="small"/> : <Lock fontSize="small"/>}
                    <Typography variant="caption">
                        {value ? 'Everyone' : 'Friends only'}
                    </Typography>
                </Box>
                <Switch
                    checked={value}
                    onChange={(e) => onChange(e.target.checked)}
                    color="primary"
                />
            </Box>
        </Box>
    );
}

export function PrivacySettingsSection() {
    const {data: settings, isLoading, error} = usePrivacySettings();
    const {mutateAsync: updateSettings, isPending: saving} = useUpdatePrivacySettings();
    const [localSettings, setLocalSettings] = useState<PrivacySettings | null>(null);
    const [hasChanges, setHasChanges] = useState(false);
    const [saveError, setSaveError] = useState<string | null>(null);
    const [saveSuccess, setSaveSuccess] = useState(false);

    useEffect(() => {
        if (settings) {
            setLocalSettings(settings);
        }
    }, [settings]);

    useEffect(() => {
        if (settings && localSettings) {
            const changed = Object.keys(settings).some(
                key => settings[key as keyof PrivacySettings] !== localSettings[key as keyof PrivacySettings]
            );
            setHasChanges(changed);
        }
    }, [settings, localSettings]);

    const handleChange = (key: keyof PrivacySettings) => (value: boolean) => {
        if (localSettings) {
            setLocalSettings({...localSettings, [key]: value});
            setSaveSuccess(false);
            setSaveError(null);
        }
    };

    const handleSave = async () => {
        if (localSettings) {
            try {
                await updateSettings(localSettings);
                setHasChanges(false);
                setSaveSuccess(true);
                setSaveError(null);
            } catch (err) {
                setSaveError('Failed to save privacy settings');
                console.error('Failed to save privacy settings:', err);
            }
        }
    };

    const handleReset = () => {
        if (settings) {
            setLocalSettings(settings);
            setHasChanges(false);
            setSaveSuccess(false);
            setSaveError(null);
        }
    };

    if (isLoading) {
        return (
            <Card sx={{mt: 3}}>
                <CardContent>
                    <Box sx={{display: 'flex', justifyContent: 'center', py: 2}}>
                        <CircularProgress size={24}/>
                    </Box>
                </CardContent>
            </Card>
        );
    }

    if (error) {
        return (
            <Card sx={{mt: 3}}>
                <CardContent>
                    <Alert severity="error">Failed to load privacy settings</Alert>
                </CardContent>
            </Card>
        );
    }

    if (!localSettings) return null;

    return (
        <Card sx={{mt: 3}}>
            <CardContent sx={{p: 3}}>
                <Typography variant="h6" gutterBottom sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                    <Lock/> Privacy Settings
                </Typography>
                <Typography variant="body2" color="text.secondary" sx={{mb: 2}}>
                    Control who can see different parts of your profile. When set to "Everyone", anyone can see the
                    information.
                    When set to "Friends only", only your friends can see it.
                </Typography>

                <Divider sx={{mb: 2}}/>

                <Stack divider={<Divider/>}>
                    <PrivacySettingRow
                        label="Bio"
                        description="Your biography/about section"
                        value={localSettings.bioPublic}
                        onChange={handleChange('bioPublic')}
                    />
                    <PrivacySettingRow
                        label="Game Statistics"
                        description="Your wins, losses, and game performance data"
                        value={localSettings.statisticsPublic}
                        onChange={handleChange('statisticsPublic')}
                    />
                    <PrivacySettingRow
                        label="Achievements"
                        description="Your unlocked achievements and progress"
                        value={localSettings.achievementsPublic}
                        onChange={handleChange('achievementsPublic')}
                    />
                </Stack>

                {saveError && (
                    <Alert severity="error" sx={{mt: 2}}>
                        {saveError}
                    </Alert>
                )}

                {saveSuccess && (
                    <Alert severity="success" sx={{mt: 2}}>
                        Privacy settings saved successfully!
                    </Alert>
                )}

                {hasChanges && (
                    <Box sx={{mt: 3, display: 'flex', gap: 2, justifyContent: 'flex-end'}}>
                        <Button onClick={handleReset} disabled={saving}>
                            Cancel
                        </Button>
                        <Button
                            variant="contained"
                            onClick={handleSave}
                            disabled={saving}
                        >
                            {saving ? 'Saving...' : 'Save Changes'}
                        </Button>
                    </Box>
                )}
            </CardContent>
        </Card>
    );
}
