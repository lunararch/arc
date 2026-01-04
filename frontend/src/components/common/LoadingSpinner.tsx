import {Box, CircularProgress, Typography} from '@mui/material';

interface LoadingSpinnerProps {
    message?: string;
    size?: number;
    py?: number;
}

export function LoadingSpinner({message, size = 40, py = 4}: LoadingSpinnerProps) {
    return (
        <Box sx={{display: 'flex', justifyContent: 'center', alignItems: 'center', py, gap: 2}}>
            <CircularProgress size={size}/>
            {message && <Typography>{message}</Typography>}
        </Box>
    );
}
