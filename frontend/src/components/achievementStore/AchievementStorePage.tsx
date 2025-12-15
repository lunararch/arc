import {useState} from 'react';
import {
    Alert,
    Avatar,
    Box,
    Button,
    Card,
    CardContent,
    Chip,
    CircularProgress,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle,
    Grid,
    Snackbar,
    Tab,
    Tabs,
    Tooltip,
    Typography,
} from '@mui/material';
import {CheckCircle, LocalOffer, ShoppingCart, Star,} from '@mui/icons-material';
import {alpha} from '@mui/material/styles';
import {useEquipItem, usePurchaseItem, useStoreItems, useUnequipItem, useWallet,} from '../../hooks';
import type {StoreItem, StoreItemCategory} from '../../types/achievementStore';
import {getCategoryIcon, STORE_CATEGORIES} from '../../types/achievementStore';
import {AdminCreditsPanel} from './AdminCreditsPanel';
import {useAuth} from '../../context/AuthContext';

export function AchievementStorePage() {
    const {isAdmin} = useAuth();
    const [selectedCategory, setSelectedCategory] = useState<StoreItemCategory | 'all'>('all');
    const [selectedItem, setSelectedItem] = useState<StoreItem | null>(null);
    const [purchaseDialogOpen, setPurchaseDialogOpen] = useState(false);
    const [snackbar, setSnackbar] = useState<{ open: boolean; message: string; severity: 'success' | 'error' }>({
        open: false,
        message: '',
        severity: 'success',
    });

    const {data: items, isLoading: itemsLoading, error: itemsError} = useStoreItems();
    const {data: wallet, isLoading: walletLoading} = useWallet();
    const purchaseMutation = usePurchaseItem();
    const equipMutation = useEquipItem();
    const unequipMutation = useUnequipItem();

    const filteredItems = items?.filter(item =>
        selectedCategory === 'all' || item.category === selectedCategory
    ) ?? [];

    const groupedItems = STORE_CATEGORIES.reduce((acc, cat) => {
        acc[cat.id] = filteredItems.filter(item => item.category === cat.id);
        return acc;
    }, {} as Record<StoreItemCategory, StoreItem[]>);

    const handlePurchase = async () => {
        if (!selectedItem) return;

        try {
            const result = await purchaseMutation.mutateAsync(selectedItem.id);
            if (result.success) {
                setSnackbar({
                    open: true,
                    message: `Successfully purchased ${selectedItem.name} for ${selectedItem.price} credits!`,
                    severity: 'success',
                });
            } else {
                setSnackbar({
                    open: true,
                    message: result.message || 'Purchase failed',
                    severity: 'error',
                });
            }
        } catch (error) {
            setSnackbar({
                open: true,
                message: 'Failed to complete purchase',
                severity: 'error',
            });
        }
        setPurchaseDialogOpen(false);
    };

    const handleEquip = async (item: StoreItem) => {
        try {
            if (item.equipped) {
                await unequipMutation.mutateAsync(item.category);
                setSnackbar({
                    open: true,
                    message: `Unequipped ${item.name}`,
                    severity: 'success',
                });
            } else {
                await equipMutation.mutateAsync(item.id);
                setSnackbar({
                    open: true,
                    message: `Equipped ${item.name}`,
                    severity: 'success',
                });
            }
        } catch (error) {
            setSnackbar({
                open: true,
                message: 'Failed to update equipment',
                severity: 'error',
            });
        }
    };

    if (itemsLoading || walletLoading) {
        return (
            <Box sx={{display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: 400}}>
                <CircularProgress/>
            </Box>
        );
    }

    if (itemsError) {
        return (
            <Alert severity="error" sx={{m: 2}}>
                Failed to load store items. Please try again later.
            </Alert>
        );
    }

    return (
        <Box sx={{p: 3}}>
            {isAdmin() && <AdminCreditsPanel/>}

            <Box sx={{display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3}}>
                <Box>
                    <Typography variant="h4" sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                        🏪 Achievement Store
                    </Typography>
                    <Typography variant="body2" color="text.secondary">
                        Spend your hard-earned achievement credits on platform customizations
                    </Typography>
                </Box>

                <Card sx={{minWidth: 200}}>
                    <CardContent sx={{py: 1.5, px: 2, '&:last-child': {pb: 1.5}}}>
                        <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                            <Star sx={{color: 'warning.main'}}/>
                            <Box>
                                <Typography variant="caption" color="text.secondary">
                                    Your Balance
                                </Typography>
                                <Typography variant="h5" fontWeight="bold" color="warning.main">
                                    {wallet?.balance ?? 0} credits
                                </Typography>
                            </Box>
                        </Box>
                    </CardContent>
                </Card>
            </Box>

            <Tabs
                value={selectedCategory}
                onChange={(_, newValue) => setSelectedCategory(newValue)}
                variant="scrollable"
                scrollButtons="auto"
                sx={{mb: 2, borderBottom: 1, borderColor: 'divider'}}
            >
                <Tab value="all" label="All Items"/>
                {STORE_CATEGORIES.map(cat => (
                    <Tab
                        key={cat.id}
                        value={cat.id}
                        label={
                            <Box sx={{display: 'flex', alignItems: 'center', gap: 0.5}}>
                                <span>{cat.icon}</span>
                                <span>{cat.label}</span>
                            </Box>
                        }
                    />
                ))}
            </Tabs>

            {selectedCategory === 'all' ? (
                STORE_CATEGORIES.map(cat => {
                    const categoryItems = groupedItems[cat.id];
                    if (!categoryItems || categoryItems.length === 0) return null;

                    return (
                        <Box key={cat.id} sx={{mb: 4}}>
                            <Typography variant="h6" sx={{mb: 2, display: 'flex', alignItems: 'center', gap: 1}}>
                                <span>{cat.icon}</span> {cat.label}
                            </Typography>
                            <Grid container spacing={2}>
                                {categoryItems.map(item => (
                                    <Grid size={{xs: 12, sm: 6, md: 4, lg: 3}} key={item.id}>
                                        <StoreItemCard
                                            item={item}
                                            walletBalance={wallet?.balance ?? 0}
                                            onPurchase={() => {
                                                setSelectedItem(item);
                                                setPurchaseDialogOpen(true);
                                            }}
                                            onEquip={() => handleEquip(item)}
                                        />
                                    </Grid>
                                ))}
                            </Grid>
                        </Box>
                    );
                })
            ) : (
                <Grid container spacing={2}>
                    {filteredItems.map(item => (
                        <Grid size={{xs: 12, sm: 6, md: 4, lg: 3}} key={item.id}>
                            <StoreItemCard
                                item={item}
                                walletBalance={wallet?.balance ?? 0}
                                onPurchase={() => {
                                    setSelectedItem(item);
                                    setPurchaseDialogOpen(true);
                                }}
                                onEquip={() => handleEquip(item)}
                            />
                        </Grid>
                    ))}
                </Grid>
            )}

            <Dialog open={purchaseDialogOpen} onClose={() => setPurchaseDialogOpen(false)}>
                <DialogTitle>Confirm Purchase</DialogTitle>
                <DialogContent>
                    {selectedItem && (
                        <Box sx={{textAlign: 'center', py: 2}}>
                            <Typography variant="h6">{selectedItem.name}</Typography>
                            <Typography color="text.secondary" sx={{mb: 2}}>
                                {selectedItem.description}
                            </Typography>
                            <Chip
                                icon={<Star/>}
                                label={`${selectedItem.price} credits`}
                                color="warning"
                                sx={{mb: 2}}
                            />
                            <Typography variant="body2">
                                Your balance after purchase: {(wallet?.balance ?? 0) - selectedItem.price} credits
                            </Typography>
                        </Box>
                    )}
                </DialogContent>
                <DialogActions>
                    <Button onClick={() => setPurchaseDialogOpen(false)}>Cancel</Button>
                    <Button
                        variant="contained"
                        onClick={handlePurchase}
                        disabled={purchaseMutation.isPending || (wallet?.balance ?? 0) < (selectedItem?.price ?? 0)}
                        startIcon={purchaseMutation.isPending ? <CircularProgress size={16}/> : <ShoppingCart/>}
                    >
                        Purchase
                    </Button>
                </DialogActions>
            </Dialog>

            <Snackbar
                open={snackbar.open}
                autoHideDuration={4000}
                onClose={() => setSnackbar({...snackbar, open: false})}
            >
                <Alert severity={snackbar.severity} onClose={() => setSnackbar({...snackbar, open: false})}>
                    {snackbar.message}
                </Alert>
            </Snackbar>
        </Box>
    );
}

interface StoreItemCardProps {
    item: StoreItem;
    walletBalance: number;
    onPurchase: () => void;
    onEquip: () => void;
}

function StoreItemCard({item, walletBalance, onPurchase, onEquip}: StoreItemCardProps) {
    const canAfford = walletBalance >= item.price;

    return (
        <Card
            sx={{
                height: '100%',
                display: 'flex',
                flexDirection: 'column',
                position: 'relative',
                transition: 'transform 0.2s, box-shadow 0.2s',
                '&:hover': {
                    transform: 'translateY(-4px)',
                    boxShadow: 4,
                },
                ...(item.equipped && {
                    border: 2,
                    borderColor: 'success.main',
                }),
            }}
        >
            {item.owned && (
                <Chip
                    size="small"
                    icon={<CheckCircle/>}
                    label={item.equipped ? 'Equipped' : 'Owned'}
                    color={item.equipped ? 'success' : 'default'}
                    sx={{
                        position: 'absolute',
                        top: 8,
                        right: 8,
                        zIndex: 1,
                    }}
                />
            )}

            <Box
                sx={{
                    height: 120,
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    bgcolor: alpha('#000', 0.1),
                    position: 'relative',
                    overflow: 'hidden',
                }}
            >
                {item.previewUrl ? (
                    item.previewUrl.endsWith('.mp4') ? (
                        <Box
                            component="video"
                            autoPlay
                            loop
                            muted
                            playsInline
                            src={item.previewUrl}
                            sx={{
                                maxWidth: '100%',
                                maxHeight: '100%',
                                objectFit: 'contain',
                            }}
                        />
                    ) : (
                        <Box
                            component="img"
                            src={item.previewUrl}
                            alt={item.name}
                            sx={{
                                maxWidth: '100%',
                                maxHeight: '100%',
                                objectFit: 'contain',
                            }}
                            onError={(e) => {
                                (e.target as HTMLImageElement).style.display = 'none';
                            }}
                        />
                    )
                ) : item.cssValue && item.category === 'THEME' ? (
                    <Box
                        sx={{
                            width: '100%',
                            height: '100%',
                            background: item.cssValue,
                        }}
                    />
                ) : item.cssValue && item.category === 'PROFILE_BORDER' ? (
                    <Avatar
                        sx={{
                            width: 64,
                            height: 64,
                            border: item.cssValue,
                        }}
                    >
                        👤
                    </Avatar>
                ) : (
                    <Typography variant="h2">
                        {getCategoryIcon(item.category)}
                    </Typography>
                )}
            </Box>

            <CardContent sx={{flexGrow: 1, display: 'flex', flexDirection: 'column'}}>
                <Typography variant="subtitle1" fontWeight="bold" gutterBottom>
                    {item.name}
                </Typography>
                <Typography variant="body2" color="text.secondary" sx={{mb: 2, flexGrow: 1}}>
                    {item.description}
                </Typography>

                <Box sx={{display: 'flex', alignItems: 'center', justifyContent: 'space-between'}}>
                    <Chip
                        icon={<LocalOffer/>}
                        label={`${item.price}`}
                        size="small"
                        color={canAfford || item.owned ? 'default' : 'error'}
                    />

                    {item.owned ? (
                        <Button
                            size="small"
                            variant={item.equipped ? 'outlined' : 'contained'}
                            onClick={onEquip}
                        >
                            {item.equipped ? 'Unequip' : 'Equip'}
                        </Button>
                    ) : (
                        <Tooltip title={canAfford ? '' : 'Not enough credits'}>
                            <span>
                                <Button
                                    size="small"
                                    variant="contained"
                                    disabled={!canAfford}
                                    onClick={onPurchase}
                                    startIcon={<ShoppingCart/>}
                                >
                                    Buy
                                </Button>
                            </span>
                        </Tooltip>
                    )}
                </Box>
            </CardContent>
        </Card>
    );
}
