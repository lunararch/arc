import {Box, Button, Typography} from '@mui/material';

interface EmptyStateProps {
    icon: string;
    title: string;
    description?: string;
    actionLabel?: string;
    onAction?: () => void;
}

export function EmptyState({icon, title, description, actionLabel, onAction}: EmptyStateProps) {
    return (
        <Box
            sx={{
                textAlign: 'center',
                py: 10,
                background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.05) 0%, rgba(255, 135, 192, 0.03) 100%)',
                backdropFilter: 'blur(8px)',
                border: '1px solid rgba(192, 132, 252, 0.15)',
                borderRadius: 3,
            }}
        >
            <Typography variant="h3" sx={{mb: 2, opacity: 0.6}}>
                {icon}
            </Typography>
            <Typography variant="h5" color="text.secondary" gutterBottom>
                {title}
            </Typography>
            {description && (
                <Typography color="text.disabled" sx={{mb: actionLabel ? 3 : 0}}>
                    {description}
                </Typography>
            )}
            {actionLabel && onAction && (
                <Button
                    variant="contained"
                    onClick={onAction}
                    sx={{
                        background: 'linear-gradient(135deg, #C084FC 0%, #9333EA 100%)',
                        px: 4,
                    }}
                >
                    {actionLabel}
                </Button>
            )}
        </Box>
    );
}
