import {useState} from 'react';
import {
    Alert,
    Avatar,
    Box,
    Button,
    Card,
    CardContent,
    Chip,
    CircularProgress,
    Divider,
    FormControlLabel,
    Grid,
    Stack,
    Switch,
    Typography,
} from '@mui/material';
import {Lock, PersonAdd, PersonRemove} from '@mui/icons-material';
import {
    useFriends,
    useProfileAchievementsByGame,
    useProfileCustomization,
    useProfileStatistics,
    usePublicProfile,
    useRemoveFriend,
    useSendFriendRequest
} from '../../hooks';
import {GameAchievementsSection} from './GameAchievementsSection';
import {PlayerStatsSection} from './PlayerStatsSection';
import {FavoriteGamesSection} from './FavoriteGamesSection';
import {friendsApi} from '../../services/friendsApi';
import {useQuery} from '@tanstack/react-query';

interface PublicProfileViewProps {
    profileId: string;
    onBack?: () => void;
}

export const PublicProfileView = ({profileId, onBack}: PublicProfileViewProps) => {
    const {data: profile, isLoading, error} = usePublicProfile(profileId);
    const {data: customization} = useProfileCustomization(profileId);
    const [blurBackground, setBlurBackground] = useState(() => {
        const saved = localStorage.getItem('public-profile-blur-background');
        return saved !== null ? saved === 'true' : true;
    });
    const {data: stats, isLoading: statsLoading, error: statsError} = useProfileStatistics(
        profile?.canViewStatistics ? profileId : null
    );
    const {
        data: achievementsByGame,
        isLoading: achievementsLoading,
        error: achievementsError
    } = useProfileAchievementsByGame(
        profile?.canViewAchievements ? profileId : null
    );
    const {data: friends = []} = useFriends();

    const friendship = friends.find(f => f.friend.id === profileId);

    const sendFriendRequest = useSendFriendRequest();
    const removeFriend = useRemoveFriend();

    const {data: friendshipStatus} = useQuery({
        queryKey: ['friendshipStatus', profileId],
        queryFn: () => friendsApi.getFriendshipStatus(profileId),
        enabled: !!profileId && !profile?.isOwnProfile,
        retry: false,
    });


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

    if (profile.isOwnProfile) {
        return (
            <Box sx={{textAlign: 'center', py: 4}}>
                <Typography variant="body1" color="text.secondary" sx={{mb: 2}}>
                    This is your own profile.
                </Typography>
                <Button variant="contained" onClick={onBack}>
                    Go to My Profile
                </Button>
            </Box>
        );
    }

    const handleAddFriend = async () => {
        try {
            await sendFriendRequest.mutateAsync(profileId);
        } catch (error) {
            console.error('Failed to send friend request:', error);
        }
    };

    const handleRemoveFriend = async () => {
        if (friendship?.friendshipId) {
            try {
                await removeFriend.mutateAsync(friendship.friendshipId);
            } catch (error) {
                console.error('Failed to remove friend:', error);
            }
        }
    };

    const isPending = friendshipStatus?.status === 'PENDING';

    const toggleBlur = () => {
        const newValue = !blurBackground;
        setBlurBackground(newValue);
        localStorage.setItem('public-profile-blur-background', String(newValue));
    };

    const renderPrivateField = (label: string) => (
        <Box sx={{display: 'flex', alignItems: 'center', gap: 1, color: 'text.disabled'}}>
            <Lock fontSize="small"/>
            <Typography variant="body2">{label} is private</Typography>
        </Box>
    );

    const isVideo = customization?.backgroundItem?.assetUrl?.endsWith('.mp4') ||
        customization?.backgroundItem?.assetUrl?.endsWith('.webm');

    return (
        <Box sx={{minHeight: 'calc(100vh - 64px)', position: 'relative'}}>
            {customization?.backgroundItem?.assetUrl && (
                <>
                    {isVideo ? (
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
                <Box sx={{display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2}}>
                    {onBack && (
                        <Button onClick={onBack}>
                            ← Back
                        </Button>
                    )}
                    {customization?.backgroundItem?.assetUrl && (
                        <FormControlLabel
                            control={
                                <Switch
                                    checked={blurBackground}
                                    onChange={toggleBlur}
                                    size="small"
                                />
                            }
                            label="Blur Background"
                            sx={{color: 'text.secondary'}}
                        />
                    )}
                </Box>

                <Card sx={{maxWidth: 800, mx: 'auto'}}>
                    <CardContent sx={{p: 4}}>
                        <Stack direction={{xs: 'column', sm: 'row'}} spacing={3} alignItems="center" sx={{mb: 4}}>
                            <Box sx={{position: 'relative'}}>
                                <Avatar
                                    src={profile.avatarUrl || undefined}
                                    sx={{
                                        width: 100,
                                        height: 100,
                                        fontSize: '2.5rem',
                                        bgcolor: 'primary.main',
                                        borderRadius: 1
                                    }}
                                >
                                    {profile.username[0].toUpperCase()}
                                </Avatar>
                                {customization?.frameItem?.assetUrl && (
                                    <Box
                                        component="img"
                                        src={customization.frameItem.assetUrl}
                                        alt="Avatar frame"
                                        sx={{
                                            position: 'absolute',
                                            top: -10,
                                            left: -10,
                                            width: 120,
                                            height: 120,
                                            pointerEvents: 'none',
                                        }}
                                    />
                                )}
                            </Box>
                            <Box sx={{textAlign: {xs: 'center', sm: 'left'}, flexGrow: 1}}>
                                <Typography variant="h4">{profile.displayName || profile.username}</Typography>
                                <Typography variant="body1" color="text.secondary">
                                    @{profile.username}
                                </Typography>
                                {profile.isFriend && (
                                    <Chip
                                        label="✓ Friends"
                                        color="success"
                                        size="small"
                                        sx={{mt: 1}}
                                    />
                                )}
                            </Box>
                            <Box>
                                {profile.isFriend ? (
                                    <Button
                                        variant="outlined"
                                        color="error"
                                        startIcon={<PersonRemove/>}
                                        onClick={handleRemoveFriend}
                                        disabled={removeFriend.isPending}
                                    >
                                        {removeFriend.isPending ? 'Removing...' : 'Remove Friend'}
                                    </Button>
                                ) : isPending ? (
                                    <Chip label="Request Pending" color="info"/>
                                ) : (
                                    <Button
                                        variant="contained"
                                        startIcon={<PersonAdd/>}
                                        onClick={handleAddFriend}
                                        disabled={sendFriendRequest.isPending}
                                    >
                                        {sendFriendRequest.isPending ? 'Sending...' : 'Add Friend'}
                                    </Button>
                                )}
                            </Box>
                        </Stack>

                        <Divider sx={{mb: 3}}/>

                        <Grid container spacing={2}>
                            <Grid size={{xs: 12}}>
                                {profile.canViewBio ? (
                                    <Typography variant="body1">{profile.bio || 'No bio'}</Typography>
                                ) : (
                                    renderPrivateField('Bio')
                                )}
                            </Grid>
                        </Grid>
                    </CardContent>
                </Card>

                <Box sx={{maxWidth: 800, mx: 'auto', mt: 3}}>
                    <FavoriteGamesSection profileId={profileId} isOwnProfile={false}/>
                </Box>

                {profile.canViewAchievements ? (
                    <Box sx={{maxWidth: 800, mx: 'auto', mt: 3}}>
                        <GameAchievementsSection
                            achievementsByGame={achievementsByGame}
                            isLoading={achievementsLoading}
                            error={achievementsError}
                        />
                    </Box>
                ) : (
                    <Card sx={{maxWidth: 800, mx: 'auto', mt: 3}}>
                        <CardContent>
                            <Box sx={{display: 'flex', alignItems: 'center', gap: 1, color: 'text.disabled'}}>
                                <Lock/>
                                <Typography>Achievements are private</Typography>
                            </Box>
                        </CardContent>
                    </Card>
                )}

                {profile.canViewStatistics ? (
                    <Box sx={{maxWidth: 800, mx: 'auto'}}>
                        <PlayerStatsSection
                            stats={stats}
                            isLoading={statsLoading}
                            error={statsError}
                        />
                    </Box>
                ) : (
                    <Card sx={{maxWidth: 800, mx: 'auto', mt: 3}}>
                        <CardContent>
                            <Box sx={{display: 'flex', alignItems: 'center', gap: 1, color: 'text.disabled'}}>
                                <Lock/>
                                <Typography>Statistics are private</Typography>
                            </Box>
                        </CardContent>
                    </Card>
                )}
            </Box>
        </Box>
    );
};
