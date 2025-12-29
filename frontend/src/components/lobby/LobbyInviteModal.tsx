import {Avatar, Backdrop, Box, Button, CircularProgress, Modal, Paper, Stack, Typography,} from '@mui/material';
import {Check, Close, SportsEsports} from '@mui/icons-material';
import type {LobbyInvite} from '../../types/lobby';

interface LobbyInviteModalProps {
    invite: LobbyInvite | null;
    onAccept: () => void;
    onDecline: () => void;
    isAccepting: boolean;
    isDeclining: boolean;
}

export default function LobbyInviteModal({
                                             invite,
                                             onAccept,
                                             onDecline,
                                             isAccepting,
                                             isDeclining,
                                         }: LobbyInviteModalProps) {
    if (!invite) return null;

    const isLoading = isAccepting || isDeclining;

    return (
        <Modal
            open={!!invite}
            onClose={() => {
            }}
            closeAfterTransition
            disableEscapeKeyDown
            slots={{backdrop: Backdrop}}
            slotProps={{
                backdrop: {
                    sx: {
                        backgroundColor: 'rgba(0, 0, 0, 0.8)',
                    },
                },
            }}
        >
            <Paper
                sx={{
                    position: 'absolute',
                    top: '50%',
                    left: '50%',
                    transform: 'translate(-50%, -50%)',
                    width: {xs: '90%', sm: 450},
                    maxWidth: 500,
                    p: 4,
                    borderRadius: 3,
                    textAlign: 'center',
                    outline: 'none',
                }}
            >
                <Box sx={{mb: 3}}>
                    <SportsEsports
                        sx={{
                            fontSize: 64,
                            color: 'primary.main',
                            mb: 2,
                        }}
                    />
                    <Typography variant="h5" fontWeight={600} gutterBottom>
                        Game Invite!
                    </Typography>
                </Box>

                <Stack spacing={2} alignItems="center" sx={{mb: 4}}>
                    <Avatar
                        src={invite.senderAvatarUrl || undefined}
                        sx={{width: 80, height: 80, fontSize: '2rem'}}
                    >
                        {invite.senderDisplayName?.[0] || invite.senderUsername?.[0] || '?'}
                    </Avatar>

                    <Box>
                        <Typography variant="h6" fontWeight={600}>
                            {invite.senderDisplayName || invite.senderUsername}
                        </Typography>
                        <Typography color="text.secondary">
                            invited you to play
                        </Typography>
                    </Box>

                    <Box
                        sx={{
                            bgcolor: 'primary.main',
                            color: 'primary.contrastText',
                            px: 3,
                            py: 1,
                            borderRadius: 2,
                        }}
                    >
                        <Typography variant="h6" fontWeight={600}>
                            {invite.gameName}
                        </Typography>
                    </Box>

                    <Typography variant="body2" color="text.secondary">
                        Lobby: {invite.lobbyName}
                    </Typography>
                </Stack>

                <Stack direction="row" spacing={2} justifyContent="center">
                    <Button
                        variant="outlined"
                        size="large"
                        color="error"
                        startIcon={isDeclining ? <CircularProgress size={20}/> : <Close/>}
                        onClick={onDecline}
                        disabled={isLoading}
                        sx={{minWidth: 140, py: 1.5}}
                    >
                        Decline
                    </Button>
                    <Button
                        variant="contained"
                        size="large"
                        color="success"
                        startIcon={isAccepting ? <CircularProgress size={20} color="inherit"/> : <Check/>}
                        onClick={onAccept}
                        disabled={isLoading}
                        sx={{minWidth: 140, py: 1.5}}
                    >
                        Accept
                    </Button>
                </Stack>
            </Paper>
        </Modal>
    );
}
