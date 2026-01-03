import {useEffect, useState} from 'react';
import {
    Alert,
    Avatar,
    Box,
    Button,
    Card,
    CardContent,
    CircularProgress,
    Divider,
    FormControlLabel,
    Stack,
    Switch,
    TextField,
    Typography,
} from '@mui/material';
import {Lock, Public} from '@mui/icons-material';
import {
    useCustomization,
    useMyAchievementsByGame,
    useMyStatistics,
    usePrivacySettings,
    useProfile,
    useUpdatePrivacySettings,
    useUpdateProfile
} from '../../hooks';
import {GameAchievementsSection} from './GameAchievementsSection';
import {PlayerStatsSection} from './PlayerStatsSection';
import {NotificationSettingsSection} from './NotificationSettingsSection';
import {FavoriteGamesSection} from './FavoriteGamesSection';
import {ProfilePreview} from './ProfilePreview';
import type {PrivacySettings} from '../../types/profile';

export const ProfileView = () => {
    const {data: profile, isLoading, error} = useProfile();
    const {mutateAsync: updateProfile, isPending: saving} = useUpdateProfile();
    const {data: stats, isLoading: statsLoading, error: statsError} = useMyStatistics();
    const {
        data: achievementsByGame,
        isLoading: achievementsLoading,
        error: achievementsError
    } = useMyAchievementsByGame();
    const {data: customization} = useCustomization();
    const {data: privacySettings} = usePrivacySettings();
    const {mutateAsync: updatePrivacySettings} = useUpdatePrivacySettings();
    const [isEditing, setIsEditing] = useState(false);
    const [editData, setEditData] = useState({displayName: '', avatarUrl: '', bio: ''});
    const [privacyData, setPrivacyData] = useState<PrivacySettings>({
        bioPublic: true,
        statisticsPublic: true,
        achievementsPublic: true,
    });
    const [blurBackground, setBlurBackground] = useState(() => {
        const saved = localStorage.getItem('profile-blur-background');
        return saved !== null ? saved === 'true' : true;
    });

    useEffect(() => {
        if (privacySettings) {
            setPrivacyData(privacySettings);
        }
    }, [privacySettings]);

    const toggleBlur = () => {
        const newValue = !blurBackground;
        setBlurBackground(newValue);
        localStorage.setItem('profile-blur-background', String(newValue));
    };

    if (isLoading) {
        return (
            <Box sx={{display: 'flex', justifyContent: 'center', py: 4}}>
                <CircularProgress/>
            </Box>
        );
    }

    if (error) {
        return (
            <Alert severity="error">
                <Typography variant="h6">Error</Typography>
                <Typography>{error.message}</Typography>
            </Alert>
        );
    }

    if (!profile) return null;

    if (isEditing) {
        return (
            <Box sx={{ maxWidth: 1000, mx: 'auto' }}>
                <Box sx={{ mb: 3 }}>
                    <ProfilePreview
                        displayName={editData.displayName}
                        username={profile?.username || ''}
                        avatarUrl={editData.avatarUrl}
                        bio={editData.bio}
                        customization={customization}
                    />
                </Box>

                <Card>
                    <CardContent sx={{ p: 4 }}>
                        <Typography variant="h5" gutterBottom>
                            Edit Profile
                        </Typography>
                        <Stack spacing={3} sx={{ mt: 3 }}>
                            <TextField
                                label="Display Name"
                                fullWidth
                                value={editData.displayName}
                                onChange={(e) => setEditData({ ...editData, displayName: e.target.value })}
                            />
                            <TextField
                                label="Avatar URL"
                                fullWidth
                                value={editData.avatarUrl}
                                onChange={(e) => setEditData({ ...editData, avatarUrl: e.target.value })}
                            />
                            <TextField
                                label="Bio"
                                fullWidth
                                multiline
                                rows={4}
                                value={editData.bio}
                                onChange={(e) => setEditData({ ...editData, bio: e.target.value })}
                            />

                            <Divider sx={{ mt: 2, mb: 2 }}>
                                <Typography variant="caption" color="text.secondary">
                                    Privacy Settings
                                </Typography>
                            </Divider>

                            <Box
                                sx={{
                                    p: 2,
                                    borderRadius: 2,
                                    bgcolor: 'rgba(255, 255, 255, 0.02)',
                                    border: '1px solid',
                                    borderColor: 'rgba(255, 255, 255, 0.05)',
                                }}
                            >
                                <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 2 }}>
                                    <Box sx={{ flex: '1 1 calc(33.333% - 16px)', minWidth: '200px', maxWidth: 'calc(33.333% - 16px)' }}>
                                        <Box
                                            sx={{
                                                p: 1.5,
                                                borderRadius: 2,
                                                bgcolor: privacyData.bioPublic ? 'rgba(192, 132, 252, 0.08)' : 'transparent',
                                                border: '1px solid',
                                                borderColor: privacyData.bioPublic ? 'rgba(192, 132, 252, 0.3)' : 'rgba(255, 255, 255, 0.1)',
                                                transition: 'all 0.2s ease',
                                                '&:hover': {
                                                    bgcolor: privacyData.bioPublic ? 'rgba(192, 132, 252, 0.12)' : 'rgba(255, 255, 255, 0.05)',
                                                },
                                            }}
                                        >
                                            <FormControlLabel
                                                sx={{ m: 0, width: '100%' }}
                                                control={
                                                    <Switch
                                                        checked={privacyData.bioPublic}
                                                        onChange={(e) => setPrivacyData({ ...privacyData, bioPublic: e.target.checked })}
                                                        sx={{
                                                            '& .MuiSwitch-switchBase.Mui-checked': {
                                                                color: '#C084FC',
                                                            },
                                                            '& .MuiSwitch-switchBase.Mui-checked + .MuiSwitch-track': {
                                                                backgroundColor: '#C084FC',
                                                            },
                                                        }}
                                                    />
                                                }
                                                label={
                                                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5, flex: 1 }}>
                                                        <Box
                                                            sx={{
                                                                display: 'flex',
                                                                alignItems: 'center',
                                                                justifyContent: 'center',
                                                                width: 32,
                                                                height: 32,
                                                                borderRadius: 1.5,
                                                                bgcolor: privacyData.bioPublic ? 'rgba(192, 132, 252, 0.2)' : 'rgba(255, 255, 255, 0.05)',
                                                                color: privacyData.bioPublic ? '#C084FC' : 'text.secondary',
                                                                transition: 'all 0.2s ease',
                                                            }}
                                                        >
                                                            {privacyData.bioPublic ? <Public fontSize="small" /> : <Lock fontSize="small" />}
                                                        </Box>
                                                        <Typography variant="body2" sx={{ fontWeight: privacyData.bioPublic ? 500 : 400 }}>
                                                            Bio {privacyData.bioPublic ? '(Everyone)' : '(Friends only)'}
                                                        </Typography>
                                                    </Box>
                                                }
                                            />
                                        </Box>
                                    </Box>
                                    <Box sx={{ flex: '1 1 calc(33.333% - 16px)', minWidth: '200px', maxWidth: 'calc(33.333% - 16px)' }}>
                                        <Box
                                            sx={{
                                                p: 1.5,
                                                borderRadius: 2,
                                                bgcolor: privacyData.statisticsPublic ? 'rgba(192, 132, 252, 0.08)' : 'transparent',
                                                border: '1px solid',
                                                borderColor: privacyData.statisticsPublic ? 'rgba(192, 132, 252, 0.3)' : 'rgba(255, 255, 255, 0.1)',
                                                transition: 'all 0.2s ease',
                                                '&:hover': {
                                                    bgcolor: privacyData.statisticsPublic ? 'rgba(192, 132, 252, 0.12)' : 'rgba(255, 255, 255, 0.05)',
                                                },
                                            }}
                                        >
                                            <FormControlLabel
                                                sx={{ m: 0, width: '100%' }}
                                                control={
                                                    <Switch
                                                        checked={privacyData.statisticsPublic}
                                                        onChange={(e) => setPrivacyData({ ...privacyData, statisticsPublic: e.target.checked })}
                                                        sx={{
                                                            '& .MuiSwitch-switchBase.Mui-checked': {
                                                                color: '#C084FC',
                                                            },
                                                            '& .MuiSwitch-switchBase.Mui-checked + .MuiSwitch-track': {
                                                                backgroundColor: '#C084FC',
                                                            },
                                                        }}
                                                    />
                                                }
                                                label={
                                                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5, flex: 1 }}>
                                                        <Box
                                                            sx={{
                                                                display: 'flex',
                                                                alignItems: 'center',
                                                                justifyContent: 'center',
                                                                width: 32,
                                                                height: 32,
                                                                borderRadius: 1.5,
                                                                bgcolor: privacyData.statisticsPublic ? 'rgba(192, 132, 252, 0.2)' : 'rgba(255, 255, 255, 0.05)',
                                                                color: privacyData.statisticsPublic ? '#C084FC' : 'text.secondary',
                                                                transition: 'all 0.2s ease',
                                                            }}
                                                        >
                                                            {privacyData.statisticsPublic ? <Public fontSize="small" /> : <Lock fontSize="small" />}
                                                        </Box>
                                                        <Typography variant="body2" sx={{ fontWeight: privacyData.statisticsPublic ? 500 : 400 }}>
                                                            Statistics {privacyData.statisticsPublic ? '(Everyone)' : '(Friends only)'}
                                                        </Typography>
                                                    </Box>
                                                }
                                            />
                                        </Box>
                                    </Box>
                                    <Box sx={{ flex: '1 1 calc(33.333% - 16px)', minWidth: '200px', maxWidth: 'calc(33.333% - 16px)' }}>
                                        <Box
                                            sx={{
                                                p: 1.5,
                                                borderRadius: 2,
                                                bgcolor: privacyData.achievementsPublic ? 'rgba(192, 132, 252, 0.08)' : 'transparent',
                                                border: '1px solid',
                                                borderColor: privacyData.achievementsPublic ? 'rgba(192, 132, 252, 0.3)' : 'rgba(255, 255, 255, 0.1)',
                                                transition: 'all 0.2s ease',
                                                '&:hover': {
                                                    bgcolor: privacyData.achievementsPublic ? 'rgba(192, 132, 252, 0.12)' : 'rgba(255, 255, 255, 0.05)',
                                                },
                                            }}
                                        >
                                            <FormControlLabel
                                                sx={{ m: 0, width: '100%' }}
                                                control={
                                                    <Switch
                                                        checked={privacyData.achievementsPublic}
                                                        onChange={(e) => setPrivacyData({ ...privacyData, achievementsPublic: e.target.checked })}
                                                        sx={{
                                                            '& .MuiSwitch-switchBase.Mui-checked': {
                                                                color: '#C084FC',
                                                            },
                                                            '& .MuiSwitch-switchBase.Mui-checked + .MuiSwitch-track': {
                                                                backgroundColor: '#C084FC',
                                                            },
                                                        }}
                                                    />
                                                }
                                                label={
                                                    <Box sx={{ display: 'flex', alignItems: 'center', gap: 1.5, flex: 1 }}>
                                                        <Box
                                                            sx={{
                                                                display: 'flex',
                                                                alignItems: 'center',
                                                                justifyContent: 'center',
                                                                width: 32,
                                                                height: 32,
                                                                borderRadius: 1.5,
                                                                bgcolor: privacyData.achievementsPublic ? 'rgba(192, 132, 252, 0.2)' : 'rgba(255, 255, 255, 0.05)',
                                                                color: privacyData.achievementsPublic ? '#C084FC' : 'text.secondary',
                                                                transition: 'all 0.2s ease',
                                                            }}
                                                        >
                                                            {privacyData.achievementsPublic ? <Public fontSize="small" /> : <Lock fontSize="small" />}
                                                        </Box>
                                                        <Typography variant="body2" sx={{ fontWeight: privacyData.achievementsPublic ? 500 : 400 }}>
                                                            Achievements {privacyData.achievementsPublic ? '(Everyone)' : '(Friends only)'}
                                                        </Typography>
                                                    </Box>
                                                }
                                            />
                                        </Box>
                                    </Box>
                                </Box>
                            </Box>

                            <Divider sx={{ mt: 2, mb: 2 }}>
                                <Typography variant="caption" color="text.secondary">
                                    Notification Settings
                                </Typography>
                            </Divider>

                            <NotificationSettingsSection />

                            <Stack direction="row" spacing={2} justifyContent="flex-end">
                                <Button onClick={() => setIsEditing(false)} disabled={saving}>
                                    Cancel
                                </Button>
                                <Button
                                    variant="contained"
                                    onClick={async () => {
                                        await updateProfile(editData);
                                        await updatePrivacySettings(privacyData);
                                        setIsEditing(false);
                                    }}
                                    disabled={saving}
                                >
                                    {saving ? 'Saving...' : 'Save'}
                                </Button>
                            </Stack>
                        </Stack>
                    </CardContent>
                </Card>
            </Box>
        );
    }

    return (
        <Box sx={{
            minHeight: 'calc(100vh - 64px)',
            position: 'relative',
        }}>
            {customization?.backgroundItem?.assetUrl && (
                <>
                    {customization.backgroundItem.assetUrl.endsWith('.mp4') ? (
                        <Box
                            component="video"
                            autoPlay
                            loop
                            muted
                            playsInline
                            src={customization.backgroundItem.assetUrl}
                            sx={{
                                position: 'fixed',
                                top: '64px',
                                left: 0,
                                width: '100%',
                                height: 'calc(100vh - 64px)',
                                objectFit: 'cover',
                                zIndex: 0,
                            }}
                        />
                    ) : (
                        <Box
                            sx={{
                                position: 'fixed',
                                top: '64px',
                                left: 0,
                                width: '100%',
                                height: 'calc(100vh - 64px)',
                                backgroundImage: `url('${customization.backgroundItem.assetUrl}')`,
                                backgroundSize: 'cover',
                                backgroundPosition: 'center',
                                zIndex: 0,
                            }}
                        />
                    )}
                    {blurBackground && (
                        <Box
                            sx={{
                                position: 'fixed',
                                top: '64px',
                                left: 0,
                                width: '100%',
                                height: 'calc(100vh - 64px)',
                                backgroundColor: 'rgba(0, 0, 0, 0.35)',
                                backdropFilter: 'blur(8px)',
                                zIndex: 1,
                            }}
                        />
                    )}
                </>
            )}

            <Box sx={{position: 'relative', zIndex: 2}}>
                <Card sx={{
                    maxWidth: 1000,
                    mx: 'auto',
                    background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.1) 0%, rgba(255, 135, 192, 0.1) 100%)',
                    backdropFilter: 'blur(10px)',
                    bgcolor: 'rgba(255, 255, 255, 0.05)',
                    border: '1px solid',
                    borderColor: 'rgba(192, 132, 252, 0.3)',
                    boxShadow: '0 8px 32px 0 rgba(31, 38, 135, 0.37)',
                }}>
                    <CardContent sx={{p: 4}}>
                        <Stack direction={{xs: 'column', md: 'row'}} spacing={4} alignItems="flex-start" sx={{mb: 4}}>
                            <Box sx={{position: 'relative', flexShrink: 0}}>
                                {profile.avatarUrl ? (
                                    <Avatar 
                                        src={profile.avatarUrl} 
                                        sx={{
                                            width: 120, 
                                            height: 120, 
                                            borderRadius: 3,
                                            border: '3px solid',
                                            borderColor: 'primary.main',
                                            boxShadow: '0 4px 20px rgba(192, 132, 252, 0.5)',
                                        }}
                                    />
                                ) : (
                                    <Avatar sx={{
                                        width: 120,
                                        height: 120,
                                        fontSize: '3rem',
                                        bgcolor: 'primary.main',
                                        borderRadius: 3,
                                        border: '3px solid',
                                        borderColor: 'primary.light',
                                        boxShadow: '0 4px 20px rgba(192, 132, 252, 0.5)',
                                    }}>
                                        {profile.username[0].toUpperCase()}
                                    </Avatar>
                                )}
                                {customization?.frameItem?.assetUrl && (
                                    <Box
                                        component="img"
                                        src={customization.frameItem.assetUrl}
                                        sx={{
                                            position: 'absolute',
                                            top: -15,
                                            left: -15,
                                            width: 150,
                                            height: 150,
                                            pointerEvents: 'none',
                                        }}
                                    />
                                )}
                            </Box>
                            <Box sx={{flex: 1, minWidth: 0}}>
                                <Box sx={{
                                    bgcolor: 'rgba(192, 132, 252, 0.15)',
                                    borderRadius: 2,
                                    p: 2.5,
                                    border: '1px solid',
                                    borderColor: 'rgba(192, 132, 252, 0.3)',
                                }}>
                                    <Typography 
                                        variant="h3" 
                                        sx={{
                                            background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
                                            backgroundClip: 'text',
                                            WebkitBackgroundClip: 'text',
                                            WebkitTextFillColor: 'transparent',
                                            fontWeight: 700,
                                            mb: 0.5,
                                        }}
                                    >
                                        {profile.displayName || profile.username}
                                    </Typography>
                                    <Typography 
                                        variant="body1" 
                                        sx={{
                                            color: 'primary.light',
                                            fontWeight: 500,
                                            mb: 2,
                                        }}
                                    >
                                        @{profile.username}
                                    </Typography>
                                    <Typography 
                                        variant="body1" 
                                        sx={{
                                            color: 'text.primary',
                                            fontStyle: profile.bio ? 'normal' : 'italic',
                                            opacity: profile.bio ? 1 : 0.6,
                                            whiteSpace: 'pre-wrap',
                                        }}
                                    >
                                        {profile.bio || 'No bio set'}
                                    </Typography>
                                </Box>
                            </Box>
                        </Stack>

                        <Box sx={{mt: 4, display: 'flex', justifyContent: 'flex-end', gap: 2, flexWrap: 'wrap'}}>
                            {customization?.backgroundItem && (
                                <Button
                                    variant="outlined"
                                    onClick={toggleBlur}
                                    sx={{
                                        borderColor: 'primary.main',
                                        color: 'primary.main',
                                        '&:hover': {
                                            borderColor: 'primary.light',
                                            bgcolor: 'rgba(192, 132, 252, 0.1)',
                                        }
                                    }}
                                >
                                    {blurBackground ? '🔲 Disable Blur' : '✨ Enable Blur'}
                                </Button>
                            )}
                            <Button
                                variant="contained"
                                onClick={() => {
                                    setEditData({
                                        displayName: profile.displayName || '',
                                        avatarUrl: profile.avatarUrl || '',
                                        bio: profile.bio || '',
                                    });
                                    setIsEditing(true);
                                }}
                                sx={{
                                    background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
                                    color: 'white',
                                    fontWeight: 600,
                                    px: 3,
                                    '&:hover': {
                                        background: 'linear-gradient(135deg, #7C3AED 0%, #D63384 100%)',
                                        transform: 'translateY(-2px)',
                                        boxShadow: '0 4px 20px rgba(192, 132, 252, 0.4)',
                                    },
                                    transition: 'all 0.2s ease',
                                }}
                            >
                                ✏️ Edit Profile
                            </Button>
                        </Box>
                    </CardContent>
                </Card>

                <Box sx={{maxWidth: 1000, mx: 'auto', mt: 3}}>
                    <Box sx={{
                        background: 'linear-gradient(135deg, rgba(255, 135, 192, 0.1) 0%, rgba(192, 132, 252, 0.1) 100%)',
                        backdropFilter: 'blur(10px)',
                        bgcolor: 'rgba(255, 255, 255, 0.05)',
                        border: '1px solid',
                        borderColor: 'rgba(255, 135, 192, 0.3)',
                        borderRadius: 2,
                        p: 0.5,
                    }}>
                        <FavoriteGamesSection profileId={profile.id} isOwnProfile={true}/>
                    </Box>
                </Box>

                <Box sx={{maxWidth: 1000, mx: 'auto', mt: 3}}>
                    <Box sx={{
                        background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.1) 0%, rgba(255, 176, 32, 0.1) 100%)',
                        backdropFilter: 'blur(10px)',
                        bgcolor: 'rgba(255, 255, 255, 0.05)',
                        border: '1px solid',
                        borderColor: 'rgba(255, 176, 32, 0.3)',
                        borderRadius: 2,
                        p: 0.5,
                    }}>
                        <GameAchievementsSection
                            achievementsByGame={achievementsByGame}
                            isLoading={achievementsLoading}
                            error={achievementsError}
                        />
                    </Box>
                </Box>

                <Box sx={{maxWidth: 1000, mx: 'auto', mt: 3, mb: 3}}>
                    <Box sx={{
                        background: 'linear-gradient(135deg, rgba(40, 167, 69, 0.1) 0%, rgba(192, 132, 252, 0.1) 100%)',
                        backdropFilter: 'blur(10px)',
                        bgcolor: 'rgba(255, 255, 255, 0.05)',
                        border: '1px solid',
                        borderColor: 'rgba(40, 167, 69, 0.3)',
                        borderRadius: 2,
                        p: 0.5,
                    }}>
                        <PlayerStatsSection
                            stats={stats}
                            isLoading={statsLoading}
                            error={statsError}
                        />
                    </Box>
                </Box>
            </Box>
        </Box>
    );
};
