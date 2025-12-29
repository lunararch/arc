import {
    Avatar,
    Box,
    Button,
    Card,
    CardContent,
    Chip,
    CircularProgress,
    List,
    ListItem,
    ListItemAvatar,
    ListItemText,
    Stack,
    Typography,
} from '@mui/material';
import {Check, Close, SportsEsports} from '@mui/icons-material';
import {useAcceptInvite, useDeclineInvite, useMyPendingInvites} from '../../hooks';
import type {LobbyInvite} from '../../types/lobby';

interface PendingLobbyInvitesProps {
    onAccepted?: (lobbyId: string) => void;
}

export default function PendingLobbyInvites({onAccepted}: PendingLobbyInvitesProps) {
    const {data: invites, isLoading} = useMyPendingInvites();
    const acceptMutation = useAcceptInvite(onAccepted);
    const declineMutation = useDeclineInvite();

    if (isLoading) {
        return (
            <Box display="flex" justifyContent="center" py={2}>
                <CircularProgress size={24}/>
            </Box>
        );
    }

    if (!invites || invites.length === 0) {
        return null;
    }

    const formatTime = (dateString: string) => {
        const date = new Date(dateString);
        const now = new Date();
        const diffMs = now.getTime() - date.getTime();
        const diffMins = Math.floor(diffMs / 60000);

        if (diffMins < 1) return 'Just now';
        if (diffMins < 60) return `${diffMins}m ago`;
        const diffHours = Math.floor(diffMins / 60);
        if (diffHours < 24) return `${diffHours}h ago`;
        return date.toLocaleDateString();
    };

    return (
        <Card>
            <CardContent>
                <Stack direction="row" alignItems="center" spacing={1} mb={2}>
                    <SportsEsports color="primary"/>
                    <Typography variant="h6">
                        Game Invites
                    </Typography>
                    <Chip label={invites.length} size="small" color="primary"/>
                </Stack>

                <List disablePadding>
                    {invites.map((invite: LobbyInvite) => (
                        <ListItem
                            key={invite.id}
                            divider
                            sx={{px: 0, py: 1.5}}
                        >
                            <ListItemAvatar>
                                <Avatar src={invite.senderAvatarUrl || undefined}>
                                    {invite.senderDisplayName?.[0] || invite.senderUsername?.[0] || '?'}
                                </Avatar>
                            </ListItemAvatar>
                            <ListItemText
                                primary={
                                    <Typography variant="body1">
                                        <strong>{invite.senderDisplayName || invite.senderUsername}</strong>
                                        {' invited you to play '}
                                        <strong>{invite.gameName}</strong>
                                    </Typography>
                                }
                                secondary={
                                    <Stack direction="row" spacing={1} alignItems="center" mt={0.5}>
                                        <Typography variant="caption" color="text.secondary">
                                            Lobby: {invite.lobbyName}
                                        </Typography>
                                        <Typography variant="caption" color="text.secondary">
                                            • {formatTime(invite.createdAt)}
                                        </Typography>
                                    </Stack>
                                }
                            />
                            <Stack direction="row" spacing={1}>
                                <Button
                                    variant="contained"
                                    size="small"
                                    color="success"
                                    startIcon={acceptMutation.isPending ? <CircularProgress size={16}/> : <Check/>}
                                    onClick={() => acceptMutation.mutate(invite.id)}
                                    disabled={acceptMutation.isPending || declineMutation.isPending}
                                >
                                    Accept
                                </Button>
                                <Button
                                    variant="outlined"
                                    size="small"
                                    color="error"
                                    startIcon={declineMutation.isPending ? <CircularProgress size={16}/> : <Close/>}
                                    onClick={() => declineMutation.mutate(invite.id)}
                                    disabled={acceptMutation.isPending || declineMutation.isPending}
                                >
                                    Decline
                                </Button>
                            </Stack>
                        </ListItem>
                    ))}
                </List>
            </CardContent>
        </Card>
    );
}
