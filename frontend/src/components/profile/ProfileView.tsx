import {useState} from 'react';
import {
    Alert,
    Avatar,
    Box,
    Button,
    Card,
    CardContent,
    CircularProgress,
    Divider,
    Grid,
    Stack,
    TextField,
    Typography,
} from '@mui/material';
import {useProfile, useUpdateProfile, useMyStatistics, useMyAchievementsByGame} from '../../hooks';
import { GameAchievementsSection } from './GameAchievementsSection';
import { PlayerStatsSection } from './PlayerStatsSection';

export const ProfileView = () => {
    const {data: profile, isLoading, error} = useProfile();
    const {mutateAsync: updateProfile, isPending: saving} = useUpdateProfile();
    const {data: stats, isLoading: statsLoading, error: statsError} = useMyStatistics();
    const {data: achievementsByGame, isLoading: achievementsLoading, error: achievementsError} = useMyAchievementsByGame();
    const [isEditing, setIsEditing] = useState(false);
    const [editData, setEditData] = useState({displayName: '', avatarUrl: '', bio: ''});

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
            <Card sx={{maxWidth: 800, mx: 'auto'}}>
                <CardContent sx={{p: 4}}>
                    <Typography variant="h5" gutterBottom>
                        Edit Profile
                    </Typography>
                    <Stack spacing={3} sx={{mt: 3}}>
                        <TextField
                            label="Display Name"
                            fullWidth
                            value={editData.displayName}
                            onChange={(e) => setEditData({...editData, displayName: e.target.value})}
                        />
                        <TextField
                            label="Avatar URL"
                            fullWidth
                            value={editData.avatarUrl}
                            onChange={(e) => setEditData({...editData, avatarUrl: e.target.value})}
                        />
                        <TextField
                            label="Bio"
                            fullWidth
                            multiline
                            rows={4}
                            value={editData.bio}
                            onChange={(e) => setEditData({...editData, bio: e.target.value})}
                        />
                        <Stack direction="row" spacing={2} justifyContent="flex-end">
                            <Button onClick={() => setIsEditing(false)} disabled={saving}>
                                Cancel
                            </Button>
                            <Button
                                variant="contained"
                                onClick={async () => {
                                    await updateProfile(editData);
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
        );
    }

    return (
    <>
        <Card sx={{maxWidth: 800, mx: 'auto'}}>
            <CardContent sx={{p: 4}}>
                <Stack direction={{xs: 'column', sm: 'row'}} spacing={3} alignItems="center" sx={{mb: 4}}>
                    {profile.avatarUrl ? (
                        <Avatar src={profile.avatarUrl} sx={{width: 100, height: 100}}/>
                    ) : (
                        <Avatar sx={{width: 100, height: 100, fontSize: '2.5rem', bgcolor: 'primary.main'}}>
                            {profile.username[0].toUpperCase()}
                        </Avatar>
                    )}
                    <Box sx={{textAlign: {xs: 'center', sm: 'left'}}}>
                        <Typography variant="h4">{profile.displayName || profile.username}</Typography>
                        <Typography variant="body1" color="text.secondary">
                            @{profile.username}
                        </Typography>
                    </Box>
                </Stack>

                <Divider sx={{mb: 3}}/>

                <Grid container spacing={2}>
                    <Grid size={{xs: 12, sm: 6}}>
                        <Typography variant="caption" color="text.secondary">
                            Username
                        </Typography>
                        <Typography variant="body1">{profile.username}</Typography>
                    </Grid>
                    <Grid size={{xs: 12, sm: 6}}>
                        <Typography variant="caption" color="text.secondary">
                            Email
                        </Typography>
                        <Typography variant="body1">{profile.email}</Typography>
                    </Grid>
                    {profile.firstName && (
                        <Grid size={{xs: 12, sm: 6}}>
                            <Typography variant="caption" color="text.secondary">
                                First Name
                            </Typography>
                            <Typography variant="body1">{profile.firstName}</Typography>
                        </Grid>
                    )}
                    {profile.lastName && (
                        <Grid size={{xs: 12, sm: 6}}>
                            <Typography variant="caption" color="text.secondary">
                                Last Name
                            </Typography>
                            <Typography variant="body1">{profile.lastName}</Typography>
                        </Grid>
                    )}
                    <Grid size={{xs: 12, sm: 6}}>
                        <Typography variant="caption" color="text.secondary">
                            Display Name
                        </Typography>
                        <Typography variant="body1">{profile.displayName || profile.username}</Typography>
                    </Grid>
                    <Grid size={{xs: 12, sm: 6}}>
                        <Typography variant="caption" color="text.secondary">
                            Avatar URL
                        </Typography>
                        <Typography variant="body1">{profile.avatarUrl || 'Not set'}</Typography>
                    </Grid>
                    <Grid size={{xs: 12}}>
                        <Typography variant="caption" color="text.secondary">
                            Bio
                        </Typography>
                        <Typography variant="body1">{profile.bio || 'No bio'}</Typography>
                    </Grid>
                </Grid>

                <Box sx={{mt: 4, display: 'flex', justifyContent: 'flex-end'}}>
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
                    >
                        Edit Profile
                    </Button>
                </Box>
            </CardContent>
        </Card>
        
        {/* Achievements Section - Steam-like display */}
        <Box sx={{ maxWidth: 800, mx: 'auto', mt: 3 }}>
            <GameAchievementsSection 
                achievementsByGame={achievementsByGame} 
                isLoading={achievementsLoading} 
                error={achievementsError} 
            />
        </Box>
        
        {/* Statistics Section */}
        <Box sx={{ maxWidth: 800, mx: 'auto' }}>
            <PlayerStatsSection 
                stats={stats} 
                isLoading={statsLoading} 
                error={statsError} 
            />
        </Box>
    </>
    );
};
