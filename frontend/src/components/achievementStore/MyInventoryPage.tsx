import {
    Alert,
    Avatar,
    Box,
    Button,
    Card,
    CardContent,
    Chip,
    CircularProgress,
    Divider,
    Grid,
    Typography,
} from '@mui/material';
import {Checkroom, Star} from '@mui/icons-material';
import {alpha} from '@mui/material/styles';
import {useCustomization, useEquipItem, useOwnedItems, useUnequipItem} from '../../hooks';
import type {StoreItem, StoreItemCategory} from '../../types/achievementStore';
import {getCategoryIcon, getCategoryLabel, STORE_CATEGORIES} from '../../types/achievementStore';

export function MyInventoryPage() {
    const {data: ownedItems, isLoading, error} = useOwnedItems();
    useCustomization();
    const equipMutation = useEquipItem();
    const unequipMutation = useUnequipItem();

    const groupedItems = STORE_CATEGORIES.reduce((acc, cat) => {
        acc[cat.id] = ownedItems?.filter(item => item.category === cat.id) ?? [];
        return acc;
    }, {} as Record<StoreItemCategory, StoreItem[]>);

    const handleEquipToggle = async (item: StoreItem) => {
        if (item.equipped) {
            await unequipMutation.mutateAsync(item.category);
        } else {
            await equipMutation.mutateAsync(item.id);
        }
    };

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
                Failed to load your inventory. Please try again later.
            </Alert>
        );
    }

    const totalItems = ownedItems?.length ?? 0;
    const equippedItems = ownedItems?.filter(item => item.equipped) ?? [];

    return (
        <Box sx={{p: 3}}>
            <Box sx={{mb: 3}}>
                <Typography variant="h4" sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                    🎒 My Inventory
                </Typography>
                <Typography variant="body2" color="text.secondary">
                    Manage your purchased customizations
                </Typography>
            </Box>

            <Grid container spacing={2} sx={{mb: 4}}>
                <Grid size={{xs: 12, sm: 6, md: 4}}>
                    <Card>
                        <CardContent>
                            <Box sx={{display: 'flex', alignItems: 'center', gap: 2}}>
                                <Star sx={{fontSize: 40, color: 'warning.main'}}/>
                                <Box>
                                    <Typography variant="h4">{totalItems}</Typography>
                                    <Typography color="text.secondary">Items Owned</Typography>
                                </Box>
                            </Box>
                        </CardContent>
                    </Card>
                </Grid>
                <Grid size={{xs: 12, sm: 6, md: 4}}>
                    <Card>
                        <CardContent>
                            <Box sx={{display: 'flex', alignItems: 'center', gap: 2}}>
                                <Checkroom sx={{fontSize: 40, color: 'success.main'}}/>
                                <Box>
                                    <Typography variant="h4">{equippedItems.length}</Typography>
                                    <Typography color="text.secondary">Currently Equipped</Typography>
                                </Box>
                            </Box>
                        </CardContent>
                    </Card>
                </Grid>
            </Grid>

            {equippedItems.length > 0 && (
                <Box sx={{mb: 4}}>
                    <Typography variant="h6" sx={{mb: 2}}>
                        ✨ Currently Equipped
                    </Typography>
                    <Grid container spacing={2}>
                        {equippedItems.map(item => (
                            <Grid size={{xs: 12, sm: 6, md: 4, lg: 3}} key={item.id}>
                                <InventoryItemCard
                                    item={item}
                                    onEquipToggle={() => handleEquipToggle(item)}
                                    isLoading={equipMutation.isPending || unequipMutation.isPending}
                                />
                            </Grid>
                        ))}
                    </Grid>
                </Box>
            )}

            <Divider sx={{my: 3}}/>

            {totalItems === 0 ? (
                <Box sx={{textAlign: 'center', py: 6}}>
                    <Typography variant="h6" color="text.secondary">
                        You don't own any items yet
                    </Typography>
                    <Typography color="text.secondary">
                        Visit the Achievement Store to purchase customizations!
                    </Typography>
                </Box>
            ) : (
                STORE_CATEGORIES.map(cat => {
                    const categoryItems = groupedItems[cat.id];
                    if (categoryItems.length === 0) return null;

                    return (
                        <Box key={cat.id} sx={{mb: 4}}>
                            <Typography variant="h6" sx={{mb: 2, display: 'flex', alignItems: 'center', gap: 1}}>
                                <span>{cat.icon}</span> {cat.label}
                                <Chip size="small" label={categoryItems.length} sx={{ml: 1}}/>
                            </Typography>
                            <Grid container spacing={2}>
                                {categoryItems.map(item => (
                                    <Grid size={{xs: 12, sm: 6, md: 4, lg: 3}} key={item.id}>
                                        <InventoryItemCard
                                            item={item}
                                            onEquipToggle={() => handleEquipToggle(item)}
                                            isLoading={equipMutation.isPending || unequipMutation.isPending}
                                        />
                                    </Grid>
                                ))}
                            </Grid>
                        </Box>
                    );
                })
            )}
        </Box>
    );
}

interface InventoryItemCardProps {
    item: StoreItem;
    onEquipToggle: () => void;
    isLoading: boolean;
}

function InventoryItemCard({item, onEquipToggle, isLoading}: InventoryItemCardProps) {
    return (
        <Card
            sx={{
                height: '100%',
                display: 'flex',
                flexDirection: 'column',
                ...(item.equipped && {
                    border: 2,
                    borderColor: 'success.main',
                    bgcolor: alpha('#4caf50', 0.05),
                }),
            }}
        >
            <Box
                sx={{
                    height: 100,
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    bgcolor: alpha('#000', 0.1),
                    position: 'relative',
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
                            sx={{maxWidth: '100%', maxHeight: '100%', objectFit: 'contain'}}
                        />
                    ) : (
                        <Box
                            component="img"
                            src={item.previewUrl}
                            alt={item.name}
                            sx={{maxWidth: '100%', maxHeight: '100%', objectFit: 'contain'}}
                            onError={(e) => {
                                (e.target as HTMLImageElement).style.display = 'none';
                            }}
                        />
                    )
                ) : item.cssValue && item.category === 'THEME' ? (
                    <Box sx={{width: '100%', height: '100%', background: item.cssValue}}/>
                ) : item.cssValue && item.category === 'PROFILE_BORDER' ? (
                    <Avatar sx={{width: 48, height: 48, border: item.cssValue}}>👤</Avatar>
                ) : (
                    <Typography variant="h3">{getCategoryIcon(item.category)}</Typography>
                )}

                {item.equipped && (
                    <Chip
                        size="small"
                        label="Equipped"
                        color="success"
                        sx={{position: 'absolute', top: 8, right: 8}}
                    />
                )}
            </Box>

            <CardContent sx={{flexGrow: 1, display: 'flex', flexDirection: 'column'}}>
                <Typography variant="subtitle2" fontWeight="bold">
                    {item.name}
                </Typography>
                <Typography variant="caption" color="text.secondary" sx={{mb: 1}}>
                    {getCategoryLabel(item.category)}
                </Typography>

                <Box sx={{mt: 'auto'}}>
                    <Button
                        fullWidth
                        size="small"
                        variant={item.equipped ? 'outlined' : 'contained'}
                        color={item.equipped ? 'error' : 'primary'}
                        onClick={onEquipToggle}
                        disabled={isLoading}
                    >
                        {item.equipped ? 'Unequip' : 'Equip'}
                    </Button>
                </Box>
            </CardContent>
        </Card>
    );
}
