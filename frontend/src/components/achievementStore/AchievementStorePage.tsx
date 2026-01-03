import {useState} from 'react';
import {
    Alert,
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

            <Box sx={{
                display: 'flex', 
                justifyContent: 'space-between', 
                alignItems: 'center', 
                mb: 4,
                pb: 3,
                borderBottom: '1px solid rgba(255, 176, 32, 0.15)',
            }}>
                <Box>
                    <Typography 
                        variant="h4" 
                        sx={{
                            display: 'flex', 
                            alignItems: 'center', 
                            gap: 1,
                            background: 'linear-gradient(135deg, #F59E0B 0%, #C084FC 100%)',
                            backgroundClip: 'text',
                            WebkitBackgroundClip: 'text',
                            WebkitTextFillColor: 'transparent',
                            fontWeight: 700,
                        }}
                    >
                        🏪 Achievement Store
                    </Typography>
                    <Typography variant="body2" color="text.secondary" sx={{ mt: 1 }}>
                        Spend your hard-earned achievement credits on platform customizations
                    </Typography>
                </Box>

                <Card sx={{
                    minWidth: 200,
                    background: 'linear-gradient(135deg, rgba(245, 158, 11, 0.1) 0%, rgba(192, 132, 252, 0.08) 100%)',
                    border: '1px solid rgba(245, 158, 11, 0.3)',
                }}>
                    <CardContent sx={{py: 1.5, px: 2, '&:last-child': {pb: 1.5}}}>
                        <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                            <Box sx={{
                                width: 40,
                                height: 40,
                                borderRadius: 2,
                                background: 'linear-gradient(135deg, #F59E0B 0%, #D97706 100%)',
                                display: 'flex',
                                alignItems: 'center',
                                justifyContent: 'center',
                                boxShadow: '0 4px 15px rgba(245, 158, 11, 0.3)',
                            }}>
                                <Star sx={{color: 'white'}}/>
                            </Box>
                            <Box>
                                <Typography variant="caption" color="text.secondary">
                                    Your Balance
                                </Typography>
                                <Typography 
                                    variant="h5" 
                                    fontWeight="bold" 
                                    sx={{
                                        background: 'linear-gradient(135deg, #F59E0B 0%, #FBBF24 100%)',
                                        backgroundClip: 'text',
                                        WebkitBackgroundClip: 'text',
                                        WebkitTextFillColor: 'transparent',
                                    }}
                                >
                                    {wallet?.balance ?? 0} credits
                                </Typography>
                            </Box>
                        </Box>
                    </CardContent>
                </Card>
            </Box>

            <Box sx={{
                background: 'linear-gradient(135deg, rgba(245, 158, 11, 0.05) 0%, rgba(192, 132, 252, 0.03) 100%)',
                backdropFilter: 'blur(12px)',
                border: '1px solid rgba(245, 158, 11, 0.15)',
                borderRadius: 3,
                p: 1,
                mb: 4,
            }}>
                <Tabs
                    value={selectedCategory}
                    onChange={(_, newValue) => setSelectedCategory(newValue)}
                    variant="scrollable"
                    scrollButtons="auto"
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
            </Box>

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

            <Dialog 
                open={purchaseDialogOpen} 
                onClose={() => setPurchaseDialogOpen(false)}
                PaperProps={{
                    sx: {
                        background: 'linear-gradient(135deg, rgba(26, 18, 37, 0.98) 0%, rgba(30, 22, 42, 0.98) 100%)',
                        backdropFilter: 'blur(20px)',
                        border: '1px solid rgba(245, 158, 11, 0.3)',
                        borderRadius: 3,
                        minWidth: 400,
                    }
                }}
            >
                <DialogTitle sx={{
                    background: 'linear-gradient(135deg, rgba(245, 158, 11, 0.1) 0%, rgba(192, 132, 252, 0.08) 100%)',
                    borderBottom: '1px solid rgba(245, 158, 11, 0.2)',
                    fontWeight: 700,
                }}>
                    Confirm Purchase
                </DialogTitle>
                <DialogContent>
                    {selectedItem && (
                        <Box sx={{textAlign: 'center', py: 3}}>
                            <Typography 
                                variant="h6"
                                sx={{
                                    background: 'linear-gradient(135deg, #F59E0B 0%, #FBBF24 100%)',
                                    backgroundClip: 'text',
                                    WebkitBackgroundClip: 'text',
                                    WebkitTextFillColor: 'transparent',
                                    fontWeight: 700,
                                }}
                            >
                                {selectedItem.name}
                            </Typography>
                            <Typography color="text.secondary" sx={{mb: 3, mt: 1}}>
                                {selectedItem.description}
                            </Typography>
                            <Chip
                                icon={<Star/>}
                                label={`${selectedItem.price} credits`}
                                sx={{
                                    mb: 3,
                                    fontWeight: 700,
                                    fontSize: '1rem',
                                    py: 2.5,
                                    background: 'linear-gradient(135deg, rgba(245, 158, 11, 0.2) 0%, rgba(192, 132, 252, 0.15) 100%)',
                                    border: '1px solid rgba(245, 158, 11, 0.4)',
                                    color: '#F59E0B',
                                    '& .MuiChip-icon': {
                                        color: '#F59E0B',
                                    },
                                }}
                            />
                            <Typography variant="body2" color="text.secondary">
                                Your balance after purchase: <Box component="span" sx={{ color: '#22C55E', fontWeight: 600 }}>{(wallet?.balance ?? 0) - selectedItem.price} credits</Box>
                            </Typography>
                        </Box>
                    )}
                </DialogContent>
                <DialogActions sx={{ p: 2.5, gap: 1.5 }}>
                    <Button 
                        onClick={() => setPurchaseDialogOpen(false)}
                        sx={{
                            borderRadius: 2,
                            px: 3,
                            border: '1px solid rgba(255, 255, 255, 0.2)',
                            '&:hover': {
                                background: 'rgba(255, 255, 255, 0.05)',
                                borderColor: 'rgba(255, 255, 255, 0.3)',
                            },
                        }}
                    >
                        Cancel
                    </Button>
                    <Button
                        variant="contained"
                        onClick={handlePurchase}
                        disabled={purchaseMutation.isPending || (wallet?.balance ?? 0) < (selectedItem?.price ?? 0)}
                        startIcon={purchaseMutation.isPending ? <CircularProgress size={16}/> : <ShoppingCart/>}
                        sx={{
                            borderRadius: 2,
                            px: 3,
                            fontWeight: 600,
                            background: 'linear-gradient(135deg, #F59E0B 0%, #D97706 100%)',
                            boxShadow: '0 4px 15px rgba(245, 158, 11, 0.3)',
                            '&:hover': {
                                background: 'linear-gradient(135deg, #D97706 0%, #B45309 100%)',
                                boxShadow: '0 6px 20px rgba(245, 158, 11, 0.4)',
                            },
                            '&.Mui-disabled': {
                                background: 'rgba(255, 255, 255, 0.1)',
                            },
                        }}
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
                background: 'linear-gradient(135deg, rgba(245, 158, 11, 0.08) 0%, rgba(192, 132, 252, 0.06) 100%)',
                backdropFilter: 'blur(12px)',
                border: item.equipped 
                    ? '2px solid rgba(34, 197, 94, 0.6)' 
                    : '1px solid rgba(245, 158, 11, 0.2)',
                borderRadius: 3,
                transition: 'all 0.3s ease',
                '&:hover': {
                    transform: 'translateY(-6px)',
                    boxShadow: '0 20px 40px rgba(245, 158, 11, 0.15)',
                    borderColor: item.equipped ? 'rgba(34, 197, 94, 0.8)' : 'rgba(245, 158, 11, 0.4)',
                    background: 'linear-gradient(135deg, rgba(245, 158, 11, 0.12) 0%, rgba(192, 132, 252, 0.1) 100%)',
                },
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
                        top: 12,
                        right: 12,
                        zIndex: 1,
                        fontWeight: 600,
                        ...(item.equipped && {
                            background: 'linear-gradient(135deg, #22C55E 0%, #16A34A 100%)',
                            boxShadow: '0 4px 15px rgba(34, 197, 94, 0.3)',
                        }),
                    }}
                />
            )}

            <Box
                sx={{
                    height: 130,
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    background: 'linear-gradient(135deg, rgba(245, 158, 11, 0.1) 0%, rgba(192, 132, 252, 0.08) 100%)',
                    position: 'relative',
                    overflow: 'hidden',
                    borderRadius: '12px 12px 0 0',
                    '&::before': {
                        content: '""',
                        position: 'absolute',
                        top: 0,
                        left: 0,
                        right: 0,
                        bottom: 0,
                        background: 'linear-gradient(45deg, transparent 30%, rgba(245, 158, 11, 0.1) 50%, transparent 70%)',
                        animation: 'shimmer 3s infinite',
                    },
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
                ) : (
                    <Typography variant="h2" sx={{ textShadow: '0 4px 20px rgba(245, 158, 11, 0.3)' }}>
                        {getCategoryIcon(item.category)}
                    </Typography>
                )}
            </Box>

            <CardContent sx={{flexGrow: 1, display: 'flex', flexDirection: 'column', p: 2.5}}>
                <Typography 
                    variant="subtitle1" 
                    fontWeight="bold" 
                    gutterBottom
                    sx={{
                        background: 'linear-gradient(135deg, #F59E0B 0%, #FBBF24 100%)',
                        backgroundClip: 'text',
                        WebkitBackgroundClip: 'text',
                        WebkitTextFillColor: 'transparent',
                    }}
                >
                    {item.name}
                </Typography>
                <Typography variant="body2" color="text.secondary" sx={{mb: 2, flexGrow: 1}}>
                    {item.description}
                </Typography>

                <Box sx={{display: 'flex', alignItems: 'center', justifyContent: 'space-between', mt: 'auto'}}>
                    <Chip
                        icon={<LocalOffer/>}
                        label={`${item.price}`}
                        size="small"
                        sx={{
                            fontWeight: 600,
                            ...(canAfford || item.owned ? {
                                background: 'linear-gradient(135deg, rgba(245, 158, 11, 0.2) 0%, rgba(192, 132, 252, 0.15) 100%)',
                                border: '1px solid rgba(245, 158, 11, 0.3)',
                                color: '#F59E0B',
                            } : {
                                background: 'linear-gradient(135deg, rgba(239, 68, 68, 0.2) 0%, rgba(239, 68, 68, 0.1) 100%)',
                                border: '1px solid rgba(239, 68, 68, 0.3)',
                                color: '#EF4444',
                            }),
                        }}
                    />

                    {item.owned ? (
                        <Button
                            size="small"
                            variant={item.equipped ? 'outlined' : 'contained'}
                            onClick={onEquip}
                            sx={{
                                borderRadius: 2,
                                fontWeight: 600,
                                ...(item.equipped ? {
                                    borderColor: 'rgba(34, 197, 94, 0.5)',
                                    color: '#22C55E',
                                    '&:hover': {
                                        borderColor: 'rgba(34, 197, 94, 0.8)',
                                        background: 'rgba(34, 197, 94, 0.1)',
                                    },
                                } : {
                                    background: 'linear-gradient(135deg, #22C55E 0%, #16A34A 100%)',
                                    boxShadow: '0 4px 15px rgba(34, 197, 94, 0.3)',
                                    '&:hover': {
                                        background: 'linear-gradient(135deg, #16A34A 0%, #15803D 100%)',
                                        boxShadow: '0 6px 20px rgba(34, 197, 94, 0.4)',
                                    },
                                }),
                            }}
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
                                    sx={{
                                        borderRadius: 2,
                                        fontWeight: 600,
                                        background: canAfford 
                                            ? 'linear-gradient(135deg, #F59E0B 0%, #D97706 100%)' 
                                            : undefined,
                                        boxShadow: canAfford 
                                            ? '0 4px 15px rgba(245, 158, 11, 0.3)' 
                                            : undefined,
                                        '&:hover': {
                                            background: canAfford 
                                                ? 'linear-gradient(135deg, #D97706 0%, #B45309 100%)' 
                                                : undefined,
                                            boxShadow: canAfford 
                                                ? '0 6px 20px rgba(245, 158, 11, 0.4)' 
                                                : undefined,
                                        },
                                    }}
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
