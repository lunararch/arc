import {useState} from 'react';
import {
    Alert,
    Avatar,
    Box,
    Button,
    Chip,
    CircularProgress,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle,
    IconButton,
    List,
    ListItem,
    ListItemAvatar,
    ListItemSecondaryAction,
    ListItemText,
    Typography,
} from '@mui/material';
import {Check, Close, PersonAdd} from '@mui/icons-material';
import {useCancelInvite, useFriends, useLobbyInvites, useSendInvite} from '../../hooks';
import type {Lobby, LobbyInvite} from '../../types/lobby';
import type {FriendWithProfile} from '../../types/friends';

interface InviteFriendDialogProps {
    open: boolean;
    onClose: () => void;
    lobby: Lobby;
}

export default function InviteFriendDialog({open, onClose, lobby}: InviteFriendDialogProps) {
    const {data: friends, isLoading: friendsLoading} = useFriends();
    const {data: pendingInvites, isLoading: invitesLoading} = useLobbyInvites(lobby.lobbyId);
    const sendInviteMutation = useSendInvite(lobby.lobbyId);
    const cancelInviteMutation = useCancelInvite(lobby.lobbyId);

    const [invitingId, setInvitingId] = useState<string | null>(null);

    const isLoading = friendsLoading || invitesLoading;

    const availableFriends = friends?.filter(
        (f: FriendWithProfile) => !lobby.participantIds.includes(f.friend.id)
    ) || [];

    const getPendingInvite = (friendId: string): LobbyInvite | undefined => {
        return pendingInvites?.find(
            (invite: LobbyInvite) => invite.inviteeId === friendId && invite.status === 'PENDING'
        );
    };

    const handleInvite = async (friendId: string) => {
        setInvitingId(friendId);
        try {
            await sendInviteMutation.mutateAsync(friendId);
        } catch (error) {
            console.error('Failed to send invite:', error);
        } finally {
            setInvitingId(null);
        }
    };

    const handleCancelInvite = async (inviteId: string) => {
        try {
            await cancelInviteMutation.mutateAsync(inviteId);
        } catch (error) {
            console.error('Failed to cancel invite:', error);
        }
    };

    const isFull = lobby.currentPlayers >= lobby.maxPlayers;

    return (
        <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
            <DialogTitle>
                <Box display="flex" alignItems="center" justifyContent="space-between">
                    <Box display="flex" alignItems="center" gap={1}>
                        <PersonAdd/>
                        <span>Invite Friends to Lobby</span>
                    </Box>
                    <IconButton onClick={onClose} size="small">
                        <Close/>
                    </IconButton>
                </Box>
            </DialogTitle>

            <DialogContent dividers>
                {isFull && (
                    <Alert severity="warning" sx={{mb: 2}}>
                        The lobby is full. You cannot invite more players.
                    </Alert>
                )}

                {isLoading ? (
                    <Box display="flex" justifyContent="center" py={4}>
                        <CircularProgress/>
                    </Box>
                ) : availableFriends.length === 0 ? (
                    <Typography color="text.secondary" textAlign="center" py={4}>
                        No friends available to invite. They might already be in the lobby.
                    </Typography>
                ) : (
                    <List>
                        {availableFriends.map((friendData: FriendWithProfile) => {
                            const friend = friendData.friend;
                            const pendingInvite = getPendingInvite(friend.id);
                            const isInviting = invitingId === friend.id;

                            return (
                                <ListItem key={friend.id} divider>
                                    <ListItemAvatar>
                                        <Avatar src={friend.avatarUrl || undefined}>
                                            {friend.displayName?.[0] || friend.username?.[0] || '?'}
                                        </Avatar>
                                    </ListItemAvatar>
                                    <ListItemText
                                        primary={friend.displayName || friend.username}
                                        secondary={friend.username}
                                    />
                                    <ListItemSecondaryAction>
                                        {pendingInvite ? (
                                            <Chip
                                                label="Invited"
                                                color="info"
                                                size="small"
                                                icon={<Check/>}
                                                onDelete={() => handleCancelInvite(pendingInvite.id)}
                                            />
                                        ) : (
                                            <Button
                                                variant="contained"
                                                size="small"
                                                startIcon={isInviting ? <CircularProgress size={16}/> : <PersonAdd/>}
                                                onClick={() => handleInvite(friend.id)}
                                                disabled={isInviting || isFull}
                                            >
                                                Invite
                                            </Button>
                                        )}
                                    </ListItemSecondaryAction>
                                </ListItem>
                            );
                        })}
                    </List>
                )}

                {pendingInvites && pendingInvites.length > 0 && (
                    <Box mt={2}>
                        <Typography variant="subtitle2" color="text.secondary" gutterBottom>
                            Pending Invites ({pendingInvites.length})
                        </Typography>
                        <Box display="flex" gap={1} flexWrap="wrap">
                            {pendingInvites.map((invite: LobbyInvite) => (
                                <Chip
                                    key={invite.id}
                                    label={invite.inviteeDisplayName || invite.inviteeUsername}
                                    size="small"
                                    color="primary"
                                    variant="outlined"
                                    onDelete={() => handleCancelInvite(invite.id)}
                                />
                            ))}
                        </Box>
                    </Box>
                )}
            </DialogContent>

            <DialogActions>
                <Button onClick={onClose}>Close</Button>
            </DialogActions>
        </Dialog>
    );
}
