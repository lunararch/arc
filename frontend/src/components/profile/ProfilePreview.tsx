import { Avatar, Box, Card, CardContent, Stack, Typography } from '@mui/material';
import type { ProfileCustomization } from '../../types/achievementStore.ts';

interface ProfilePreviewProps {
    displayName: string;
    username: string;
    avatarUrl: string;
    bio: string;
    customization?: ProfileCustomization;
}

export const ProfilePreview = ({
    displayName,
    username,
    avatarUrl,
    bio,
    customization,
}: ProfilePreviewProps) => {
    return (
        <Card sx={{
            background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.1) 0%, rgba(255, 135, 192, 0.1) 100%)',
            backdropFilter: 'blur(10px)',
            bgcolor: 'rgba(255, 255, 255, 0.05)',
            border: '1px solid',
            borderColor: 'rgba(192, 132, 252, 0.3)',
            boxShadow: '0 8px 32px 0 rgba(31, 38, 135, 0.37)',
        }}>
            <CardContent sx={{ p: 4 }}>
                <Typography variant="h6" gutterBottom sx={{ color: 'text.secondary', mb: 2 }}>
                    Preview
                </Typography>
                <Stack direction={{ xs: 'column', md: 'row' }} spacing={4} alignItems="flex-start">
                    <Box sx={{ position: 'relative', flexShrink: 0 }}>
                        {avatarUrl ? (
                            <Avatar
                                src={avatarUrl}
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
                                {username ? username[0].toUpperCase() : '?'}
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
                    <Box sx={{ flex: 1, minWidth: 0 }}>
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
                                {displayName || username || 'Username'}
                            </Typography>
                            <Typography
                                variant="body1"
                                sx={{
                                    color: 'primary.light',
                                    fontWeight: 500,
                                    mb: 2,
                                }}
                            >
                                @{username || 'username'}
                            </Typography>
                            <Typography
                                variant="body1"
                                sx={{
                                    color: 'text.primary',
                                    fontStyle: bio ? 'normal' : 'italic',
                                    opacity: bio ? 1 : 0.6,
                                    whiteSpace: 'pre-wrap',
                                }}
                            >
                                {bio || 'No bio set'}
                            </Typography>
                        </Box>
                    </Box>
                </Stack>
            </CardContent>
        </Card>
    );
};
