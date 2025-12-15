import {
    Alert,
    Box,
    Card,
    CardContent,
    Chip,
    CircularProgress,
    Paper,
    Table,
    TableBody,
    TableCell,
    TableContainer,
    TableHead,
    TableRow,
    Typography,
} from '@mui/material';
import {
    AdminPanelSettings,
    CardGiftcard,
    EmojiEvents,
    ShoppingCart,
    TrendingDown,
    TrendingUp,
} from '@mui/icons-material';
import {useTransactions, useWallet} from '../../hooks';
import type {CreditTransaction, CreditTransactionType} from '../../types/achievementStore';
import React from "react";

const TRANSACTION_TYPE_CONFIG: Record<CreditTransactionType, {
    label: string;
    icon: React.ReactNode;
    color: 'success' | 'error' | 'warning' | 'info'
}> = {
    ACHIEVEMENT_REWARD: {label: 'Achievement', icon: <EmojiEvents/>, color: 'success'},
    STORE_PURCHASE: {label: 'Purchase', icon: <ShoppingCart/>, color: 'error'},
    REFUND: {label: 'Refund', icon: <TrendingUp/>, color: 'success'},
    ADMIN_GRANT: {label: 'Admin Grant', icon: <AdminPanelSettings/>, color: 'success'},
    ADMIN_DEDUCT: {label: 'Admin Deduct', icon: <AdminPanelSettings/>, color: 'error'},
    BONUS: {label: 'Bonus', icon: <CardGiftcard/>, color: 'warning'},
};

export function TransactionHistoryPage() {
    const {data: transactions, isLoading, error} = useTransactions(100);
    const {data: wallet} = useWallet();

    if (isLoading) {
        return (
            <Box sx={{display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: 400}}>
                <CircularProgress/>
            </Box>
        );
    }

    if (error) {
        return (
            <Alert severity="error" sx={{m: 2}}>
                Failed to load transaction history. Please try again later.
            </Alert>
        );
    }

    return (
        <Box sx={{p: 3}}>
            <Box sx={{mb: 3}}>
                <Typography variant="h4" sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                    📊 Transaction History
                </Typography>
                <Typography variant="body2" color="text.secondary">
                    Track your credit earnings and spending
                </Typography>
            </Box>

            {wallet && (
                <Box sx={{display: 'flex', gap: 2, mb: 4, flexWrap: 'wrap'}}>
                    <Card sx={{minWidth: 150}}>
                        <CardContent sx={{py: 1.5}}>
                            <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                                <TrendingUp color="success"/>
                                <Box>
                                    <Typography variant="caption" color="text.secondary">
                                        Total Earned
                                    </Typography>
                                    <Typography variant="h6" color="success.main">
                                        +{wallet.totalEarned}
                                    </Typography>
                                </Box>
                            </Box>
                        </CardContent>
                    </Card>
                    <Card sx={{minWidth: 150}}>
                        <CardContent sx={{py: 1.5}}>
                            <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                                <TrendingDown color="error"/>
                                <Box>
                                    <Typography variant="caption" color="text.secondary">
                                        Total Spent
                                    </Typography>
                                    <Typography variant="h6" color="error.main">
                                        -{wallet.totalSpent}
                                    </Typography>
                                </Box>
                            </Box>
                        </CardContent>
                    </Card>
                    <Card sx={{minWidth: 150}}>
                        <CardContent sx={{py: 1.5}}>
                            <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                                <Box
                                    sx={{
                                        width: 24,
                                        height: 24,
                                        borderRadius: '50%',
                                        bgcolor: 'warning.main',
                                        display: 'flex',
                                        alignItems: 'center',
                                        justifyContent: 'center',
                                        fontSize: '0.8rem',
                                    }}
                                >
                                    ⭐
                                </Box>
                                <Box>
                                    <Typography variant="caption" color="text.secondary">
                                        Current Balance
                                    </Typography>
                                    <Typography variant="h6" color="warning.main">
                                        {wallet.balance}
                                    </Typography>
                                </Box>
                            </Box>
                        </CardContent>
                    </Card>
                </Box>
            )}

            {!transactions || transactions.length === 0 ? (
                <Box sx={{textAlign: 'center', py: 6}}>
                    <Typography variant="h6" color="text.secondary">
                        No transactions yet
                    </Typography>
                    <Typography color="text.secondary">
                        Earn achievements to get credits!
                    </Typography>
                </Box>
            ) : (
                <TableContainer component={Paper}>
                    <Table>
                        <TableHead>
                            <TableRow>
                                <TableCell>Date</TableCell>
                                <TableCell>Type</TableCell>
                                <TableCell>Description</TableCell>
                                <TableCell align="right">Amount</TableCell>
                                <TableCell align="right">Balance After</TableCell>
                            </TableRow>
                        </TableHead>
                        <TableBody>
                            {transactions.map((tx) => (
                                <TransactionRow key={tx.id} transaction={tx}/>
                            ))}
                        </TableBody>
                    </Table>
                </TableContainer>
            )}
        </Box>
    );
}

function TransactionRow({transaction}: { transaction: CreditTransaction }) {
    const config = TRANSACTION_TYPE_CONFIG[transaction.type];
    const isPositive = transaction.amount > 0;

    return (
        <TableRow>
            <TableCell>
                <Typography variant="body2">
                    {new Date(transaction.createdAt).toLocaleDateString()}
                </Typography>
                <Typography variant="caption" color="text.secondary">
                    {new Date(transaction.createdAt).toLocaleTimeString()}
                </Typography>
            </TableCell>
            <TableCell>
                <Chip
                    icon={config.icon as React.ReactElement}
                    label={config.label}
                    size="small"
                    color={config.color}
                    variant="outlined"
                />
            </TableCell>
            <TableCell>
                <Typography variant="body2">{transaction.description}</Typography>
            </TableCell>
            <TableCell align="right">
                <Typography
                    variant="body2"
                    fontWeight="bold"
                    color={isPositive ? 'success.main' : 'error.main'}
                >
                    {isPositive ? '+' : ''}{transaction.amount}
                </Typography>
            </TableCell>
            <TableCell align="right">
                <Typography variant="body2">{transaction.balanceAfter}</Typography>
            </TableCell>
        </TableRow>
    );
}
