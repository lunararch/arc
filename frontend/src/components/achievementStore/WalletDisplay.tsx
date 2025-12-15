import {Box, Chip, Tooltip, Typography} from '@mui/material';
import {AccountBalanceWallet} from '@mui/icons-material';
import {useWallet} from '../../hooks';

interface WalletDisplayProps {
    variant?: 'compact' | 'full';
}

export function WalletDisplay({variant = 'compact'}: WalletDisplayProps) {
    const {data: wallet, isLoading} = useWallet();

    if (isLoading) {
        return (
            <Chip
                icon={<AccountBalanceWallet/>}
                label="..."
                size="small"
                sx={{bgcolor: 'warning.light'}}
            />
        );
    }

    if (!wallet) {
        return null;
    }

    if (variant === 'compact') {
        return (
            <Tooltip title={`Credits: ${wallet.balance}`}>
                <Chip
                    icon={<AccountBalanceWallet/>}
                    label={
                        <Box sx={{display: 'flex', alignItems: 'center', gap: 0.5}}>
                            <span>{wallet.balance}</span>
                            <span>⭐</span>
                        </Box>
                    }
                    size="small"
                    sx={{
                        bgcolor: 'warning.main',
                        color: 'warning.contrastText',
                        fontWeight: 'bold',
                        '& .MuiChip-icon': {
                            color: 'warning.contrastText',
                        },
                    }}
                />
            </Tooltip>
        );
    }

    return (
        <Box
            sx={{
                display: 'flex',
                alignItems: 'center',
                gap: 1,
                p: 1,
                borderRadius: 1,
                bgcolor: 'warning.light',
            }}
        >
            <AccountBalanceWallet color="warning"/>
            <Box>
                <Typography variant="caption" color="text.secondary">
                    Your Balance
                </Typography>
                <Typography variant="h6" fontWeight="bold" color="warning.dark">
                    {wallet.balance} ⭐
                </Typography>
            </Box>
        </Box>
    );
}
