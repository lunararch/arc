import {
    Alert,
    Box,
    Button,
    Card,
    CardContent,
    Chip,
    Paper,
    Skeleton,
    Table,
    TableBody,
    TableCell,
    TableContainer,
    TableHead,
    TableRow,
    Typography,
} from '@mui/material';
import {Receipt} from '@mui/icons-material';
import {usePurchaseHistory} from '../../hooks';
import type {Purchase} from '../../types/shop';

const getStatusColor = (status: Purchase['status']) => {
    switch (status) {
        case 'COMPLETED':
            return 'success';
        case 'PENDING':
            return 'warning';
        case 'FAILED':
            return 'error';
        case 'REFUNDED':
            return 'info';
        default:
            return 'default';
    }
};

const formatPrice = (amount: number, currency: string) => {
    return new Intl.NumberFormat('en-EU', {
        style: 'currency',
        currency: currency || 'EUR',
    }).format(amount);
};

const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
    });
};

export const PurchaseHistoryPage = () => {
    const {data: purchases, isLoading, error, refetch} = usePurchaseHistory();

    if (isLoading) {
        return (
            <Box>
                <Box sx={{display: 'flex', alignItems: 'center', gap: 2, mb: 2}}>
                    <Receipt sx={{fontSize: 40}}/>
                    <Typography variant="h2">Purchase History</Typography>
                </Box>
                <Card>
                    <CardContent>
                        {[1, 2, 3].map((i) => (
                            <Skeleton key={i} variant="rectangular" height={60} sx={{mb: 1}}/>
                        ))}
                    </CardContent>
                </Card>
            </Box>
        );
    }

    if (error) {
        return (
            <Box>
                <Box sx={{display: 'flex', alignItems: 'center', gap: 2, mb: 2}}>
                    <Receipt sx={{fontSize: 40}}/>
                    <Typography variant="h2">Purchase History</Typography>
                </Box>
                <Alert severity="error" sx={{mt: 2}}>
                    Failed to load purchase history: {error.message}
                </Alert>
                <Button variant="contained" onClick={() => refetch()} sx={{mt: 2}}>
                    Try Again
                </Button>
            </Box>
        );
    }

    return (
        <Box>
            <Box sx={{display: 'flex', alignItems: 'center', gap: 2, mb: 2}}>
                <Receipt sx={{fontSize: 40}}/>
                <Typography variant="h2">Purchase History</Typography>
            </Box>
            <Typography variant="body1" color="text.secondary" sx={{mb: 4}}>
                Your transaction history
            </Typography>

            {(!purchases || purchases.length === 0) ? (
                <Card sx={{textAlign: 'center', py: 8}}>
                    <CardContent>
                        <Typography variant="h1" sx={{mb: 2, opacity: 0.5}}>
                            🧾
                        </Typography>
                        <Typography variant="h5" color="text.secondary" gutterBottom>
                            No purchases yet
                        </Typography>
                        <Typography color="text.disabled" sx={{mb: 3}}>
                            Your purchase history will appear here after you buy games
                        </Typography>
                        <Button
                            variant="contained"
                            onClick={() => {
                                window.dispatchEvent(new CustomEvent('navigate', {detail: 'store'}));
                            }}
                        >
                            Browse Store
                        </Button>
                    </CardContent>
                </Card>
            ) : (
                <TableContainer component={Paper}>
                    <Table>
                        <TableHead>
                            <TableRow>
                                <TableCell>Game</TableCell>
                                <TableCell>Amount</TableCell>
                                <TableCell>Status</TableCell>
                                <TableCell>Date</TableCell>
                                <TableCell>Completed</TableCell>
                            </TableRow>
                        </TableHead>
                        <TableBody>
                            {purchases.map((purchase) => (
                                <TableRow key={purchase.purchaseId}>
                                    <TableCell>
                                        <Typography fontWeight="medium">
                                            {purchase.gameName}
                                        </Typography>
                                    </TableCell>
                                    <TableCell>
                                        {formatPrice(purchase.amount, purchase.currency)}
                                    </TableCell>
                                    <TableCell>
                                        <Chip
                                            label={purchase.status}
                                            color={getStatusColor(purchase.status)}
                                            size="small"
                                        />
                                    </TableCell>
                                    <TableCell>
                                        {formatDate(purchase.createdAt)}
                                    </TableCell>
                                    <TableCell>
                                        {purchase.completedAt
                                            ? formatDate(purchase.completedAt)
                                            : '-'}
                                    </TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </TableContainer>
            )}
        </Box>
    );
};

export default PurchaseHistoryPage;
