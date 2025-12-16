import {useState} from 'react';
import {Avatar, Box, Button, CircularProgress, Popover, Stack, Typography,} from '@mui/material';
import {Person, PersonAdd} from '@mui/icons-material';
import {usePublicProfile} from '../../hooks/useProfile';
import {useSendFriendRequest} from '../../hooks';
import {friendsApi} from '../../services/friendsApi';
import {useQuery} from '@tanstack/react-query';

interface UserProfilePopupProps {
    profileId: string;
    anchorEl: HTMLElement | null;
    onClose: () => void;
    onViewProfile: (profileId: string) => void;
}

export function UserProfilePopup({profileId, anchorEl, onClose, onViewProfile}: UserProfilePopupProps) {
    const open = Boolean(anchorEl);
    const {data: profile, isLoading, error} = usePublicProfile(profileId);
    const {data: friendshipStatus} = useQuery({
        queryKey: ['friendshipStatus', profileId],
        queryFn: () => friendsApi.getFriendshipStatus(profileId),
        enabled: open && !!profileId,
        retry: false,
    });
    const sendFriendRequest = useSendFriendRequest();
    const [requestSent, setRequestSent] = useState(false);

    const handleViewProfile = () => {
        onViewProfile(profileId);
        onClose();
    };

    const handleAddFriend = async () => {
        try {
            await sendFriendRequest.mutateAsync(profileId);
            setRequestSent(true);
        } catch (error) {
            console.error('Failed to send friend request:', error);
        }
    };

    const isFriend = profile?.isFriend || false;
    const isOwnProfile = profile?.isOwnProfile || false;
    const isPending = friendshipStatus?.status === 'PENDING';
    const showAddFriend = !isOwnProfile && !isFriend && !isPending && !requestSent;

    return (
        <Popover
            open={open}
            anchorEl={anchorEl}
            onClose={onClose}
            anchorOrigin={{
                vertical: 'bottom',
                horizontal: 'center',
            }}
            transformOrigin={{
                vertical: 'top',
                horizontal: 'center',
            }}
            slotProps={{
                paper: {
                    sx: {
                        p: 2,
                        minWidth: 250,
                        borderRadius: 2,
                    }
                }
            }}
        >
            {isLoading ? (
                <Box sx={{display: 'flex', justifyContent: 'center', p: 2}}>
                    <CircularProgress size={24}/>
                </Box>
            ) : error ? (
                <Typography color="error">Failed to load profile</Typography>
            ) : profile ? (
                <Stack spacing={2} alignItems="center">
                    <Avatar
                        src={profile.avatarUrl || undefined}
                        sx={{
                            width: 80,
                            height: 80,
                            fontSize: '2rem',
                            bgcolor: 'primary.main',
                        }}
                    >
                        {profile.username?.[0]?.toUpperCase() || 'U'}
                    </Avatar>

                    <Box sx={{textAlign: 'center'}}>
                        <Typography variant="h6" fontWeight={600}>
                            {profile.displayName || profile.username}
                        </Typography>
                        <Typography variant="body2" color="text.secondary">
                            @{profile.username}
                        </Typography>
                    </Box>

                    {isFriend && (
                        <Typography variant="caption" color="success.main" sx={{
                            display: 'flex',
                            alignItems: 'center',
                            gap: 0.5,
                        }}>
                            ✓ Friends
                        </Typography>
                    )}

                    {(isPending || requestSent) && (
                        <Typography variant="caption" color="info.main">
                            Friend request pending
                        </Typography>
                    )}

                    <Stack direction="row" spacing={1} sx={{width: '100%'}}>
                        <Button
                            variant="contained"
                            fullWidth
                            startIcon={<Person/>}
                            onClick={handleViewProfile}
                        >
                            View Profile
                        </Button>
                    </Stack>

                    {showAddFriend && (
                        <Button
                            variant="outlined"
                            fullWidth
                            startIcon={<PersonAdd/>}
                            onClick={handleAddFriend}
                            disabled={sendFriendRequest.isPending}
                        >
                            {sendFriendRequest.isPending ? 'Sending...' : 'Add Friend'}
                        </Button>
                    )}
                </Stack>
            ) : null}
        </Popover>
    );
}

export default UserProfilePopup;
