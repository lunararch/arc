import {useState} from 'react';
import {Alert, Box, Button, Card, CardContent, Snackbar, TextField, Typography,} from '@mui/material';
import {AdminPanelSettings} from '@mui/icons-material';
import {achievementStoreApi} from '../../services/achievementStoreApi';
import {useQueryClient} from '@tanstack/react-query';

export function AdminCreditsPanel() {
    const [amount, setAmount] = useState('1000');
    const [reason, setReason] = useState('Testing grant');
    const [loading, setLoading] = useState(false);
    const [snackbar, setSnackbar] = useState<{ open: boolean; message: string; severity: 'success' | 'error' }>({
        open: false,
        message: '',
        severity: 'success',
    });
    const queryClient = useQueryClient();

    const handleGrantCredits = async () => {
        setLoading(true);
        try {
            await achievementStoreApi.grantCredits(parseInt(amount), reason);
            setSnackbar({
                open: true,
                message: `Successfully granted ${amount} credits!`,
                severity: 'success',
            });
            queryClient.invalidateQueries({queryKey: ['wallet']});
        } catch (error) {
            setSnackbar({
                open: true,
                message: 'Failed to grant credits',
                severity: 'error',
            });
        } finally {
            setLoading(false);
        }
    };

    return (
        <>
            <Card sx={{mb: 3, bgcolor: 'warning.dark', borderLeft: 4, borderColor: 'warning.main'}}>
                <CardContent>
                    <Box sx={{display: 'flex', alignItems: 'center', gap: 1, mb: 2}}>
                        <AdminPanelSettings/>
                        <Typography variant="h6">Admin: Grant Credits</Typography>
                    </Box>
                    <Typography variant="body2" color="text.secondary" sx={{mb: 2}}>
                        This panel is for testing purposes. Grant yourself credits to test purchases in the store.
                    </Typography>
                    <Box sx={{display: 'flex', gap: 2, flexWrap: 'wrap', alignItems: 'flex-end'}}>
                        <TextField
                            label="Amount"
                            type="number"
                            value={amount}
                            onChange={(e) => setAmount(e.target.value)}
                            size="small"
                            sx={{width: 150}}
                        />
                        <TextField
                            label="Reason"
                            value={reason}
                            onChange={(e) => setReason(e.target.value)}
                            size="small"
                            sx={{flexGrow: 1, minWidth: 200}}
                        />
                        <Button
                            variant="contained"
                            color="warning"
                            onClick={handleGrantCredits}
                            disabled={loading || !amount || parseInt(amount) <= 0}
                        >
                            {loading ? 'Granting...' : 'Grant Credits'}
                        </Button>
                    </Box>
                </CardContent>
            </Card>

            <Snackbar
                open={snackbar.open}
                autoHideDuration={4000}
                onClose={() => setSnackbar({...snackbar, open: false})}
            >
                <Alert severity={snackbar.severity} onClose={() => setSnackbar({...snackbar, open: false})}>
                    {snackbar.message}
                </Alert>
            </Snackbar>
        </>
    );
}
