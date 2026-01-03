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
    Stack,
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
                                    {profile.isFriend && (
                                        <Chip
                                            label="✓ Friends"
                                            color="success"
                                            size="small"
                                            sx={{
                                                mb: 2,
                                                background: 'linear-gradient(135deg, #22C55E 0%, #16A34A 100%)',
                                                color: 'white',
                                                fontWeight: 600,
                                                boxShadow: '0 2px 8px rgba(34, 197, 94, 0.3)',
                                            }}
                                        />
                                    )}
                                    {profile.canViewBio ? (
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
                                    ) : (
                                        renderPrivateField('Bio')
                                    )}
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
                            {onBack && (
                                <Button
                                    variant="outlined"
                                    onClick={onBack}
                                    sx={{
                                        borderColor: 'rgba(192, 132, 252, 0.5)',
                                        color: 'primary.light',
                                        '&:hover': {
                                            borderColor: 'primary.main',
                                            bgcolor: 'rgba(192, 132, 252, 0.1)',
                                        }
                                    }}
                                >
                                    ← Back
                                </Button>
                            )}
                            {profile.isFriend ? (
                                <Button
                                    variant="outlined"
                                    color="error"
                                    startIcon={<PersonRemove/>}
                                    onClick={handleRemoveFriend}
                                    disabled={removeFriend.isPending}
                                    sx={{
                                        borderRadius: 2,
                                        fontWeight: 600,
                                        '&:hover': {
                                            transform: 'translateY(-2px)',
                                            boxShadow: '0 4px 15px rgba(239, 68, 68, 0.3)',
                                        },
                                        transition: 'all 0.2s ease',
                                    }}
                                >
                                    {removeFriend.isPending ? 'Removing...' : 'Remove Friend'}
                                </Button>
                            ) : isPending ? (
                                <Chip 
                                    label="Request Pending" 
                                    sx={{
                                        background: 'linear-gradient(135deg, rgba(59, 130, 246, 0.2) 0%, rgba(96, 165, 250, 0.15) 100%)',
                                        border: '1px solid rgba(59, 130, 246, 0.4)',
                                        color: '#60A5FA',
                                        fontWeight: 600,
                                    }}
                                />
                            ) : (
                                <Button
                                    variant="contained"
                                    startIcon={<PersonAdd/>}
                                    onClick={handleAddFriend}
                                    disabled={sendFriendRequest.isPending}
                                    sx={{
                                        background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
                                        color: 'white',
                                        fontWeight: 600,
                                        px: 3,
                                        borderRadius: 2,
                                        '&:hover': {
                                            background: 'linear-gradient(135deg, #7C3AED 0%, #D63384 100%)',
                                            transform: 'translateY(-2px)',
                                            boxShadow: '0 4px 20px rgba(192, 132, 252, 0.4)',
                                        },
                                        transition: 'all 0.2s ease',
                                    }}
                                >
                                    {sendFriendRequest.isPending ? 'Sending...' : 'Add Friend'}
                                </Button>
                            )}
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
                        <FavoriteGamesSection profileId={profileId} isOwnProfile={false}/>
                    </Box>
                </Box>

                {profile.canViewAchievements ? (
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
                ) : (
                    <Card sx={{
                        maxWidth: 1000,
                        mx: 'auto',
                        mt: 3,
                        background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.08) 0%, rgba(255, 135, 192, 0.06) 100%)',
                        backdropFilter: 'blur(12px)',
                        border: '1px solid rgba(192, 132, 252, 0.2)',
                    }}>
                        <CardContent sx={{ p: 3 }}>
                            <Box sx={{display: 'flex', alignItems: 'center', gap: 1.5, color: 'text.disabled'}}>
                                <Lock sx={{ color: 'rgba(192, 132, 252, 0.6)' }}/>
                                <Typography variant="body1">Achievements are private</Typography>
                            </Box>
                        </CardContent>
                    </Card>
                )}

                {profile.canViewStatistics ? (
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
                ) : (
                    <Card sx={{
                        maxWidth: 1000,
                        mx: 'auto',
                        mt: 3,
                        mb: 3,
                        background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.08) 0%, rgba(255, 135, 192, 0.06) 100%)',
                        backdropFilter: 'blur(12px)',
                        border: '1px solid rgba(192, 132, 252, 0.2)',
                    }}>
                        <CardContent sx={{ p: 3 }}>
                            <Box sx={{display: 'flex', alignItems: 'center', gap: 1.5, color: 'text.disabled'}}>
                                <Lock sx={{ color: 'rgba(192, 132, 252, 0.6)' }}/>
                                <Typography variant="body1">Statistics are private</Typography>
                            </Box>
                        </CardContent>
                    </Card>
                )}
            </Box>
        </Box>
    );
};
