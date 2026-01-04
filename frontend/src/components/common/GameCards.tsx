import {
    Box,
    Button,
    Card,
    CardContent,
    CardMedia,
    Chip,
    CircularProgress,
    IconButton,
    Skeleton,
    Tooltip,
    Typography,
} from '@mui/material';
import {CheckCircle, Cloud, CloudOff, People, PlayArrow, ShoppingCart, Star, StarBorder} from '@mui/icons-material';
import {alpha} from '@mui/material/styles';

export interface BaseGameCardData {
    gameId: string;
    name: string;
    description?: string;
    iconUrl?: string;
    isOnline: boolean;
    currentPlayersCount?: number;
}

export interface ShopGameCardData extends BaseGameCardData {
    price: number;
    currency: string;
    isOwned: boolean;
}

export interface LibraryGameCardData extends BaseGameCardData {
    purchasedAt?: string;
}

interface BaseGameCardProps {
    game: BaseGameCardData;
    children?: React.ReactNode;
    rulesButton?: React.ReactNode;
}

export function BaseGameCard({game, children, rulesButton}: BaseGameCardProps) {
    return (
        <Card
            sx={{
                height: '100%',
                display: 'flex',
                flexDirection: 'column',
                background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.08) 0%, rgba(255, 135, 192, 0.06) 100%)',
                backdropFilter: 'blur(12px)',
                border: '1px solid rgba(192, 132, 252, 0.2)',
                borderRadius: 4,
                overflow: 'hidden',
                transition: 'all 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
                '&:hover': {
                    transform: 'translateY(-6px)',
                    borderColor: 'rgba(192, 132, 252, 0.4)',
                    boxShadow: '0 20px 40px rgba(192, 132, 252, 0.15), 0 0 30px rgba(192, 132, 252, 0.1)',
                },
            }}
        >
            <GameCardMedia game={game}/>
            <CardContent sx={{flexGrow: 1, display: 'flex', flexDirection: 'column'}}>
                <Typography
                    variant="h6"
                    component="h3"
                    gutterBottom
                    noWrap
                    sx={{display: 'flex', alignItems: 'center', justifyContent: 'space-between'}}
                >
                    <Box sx={{overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', pr: 1}}>
                        {game.name}
                    </Box>
                    {rulesButton}
                </Typography>
                <Typography
                    variant="body2"
                    color="text.secondary"
                    sx={{
                        flexGrow: 1,
                        overflow: 'hidden',
                        textOverflow: 'ellipsis',
                        display: '-webkit-box',
                        WebkitLineClamp: 2,
                        WebkitBoxOrient: 'vertical',
                        mb: 2,
                    }}
                >
                    {game.description || 'No description available'}
                </Typography>
                {children}
            </CardContent>
        </Card>
    );
}

interface GameCardMediaProps {
    game: BaseGameCardData;
}

function GameCardMedia({game}: GameCardMediaProps) {
    return (
        <CardMedia
            component="div"
            sx={{
                height: 180,
                background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.15) 0%, rgba(255, 135, 192, 0.1) 100%)',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                position: 'relative',
            }}
        >
            {game.iconUrl ? (
                <Box
                    component="img"
                    src={game.iconUrl}
                    alt={game.name}
                    sx={{
                        maxWidth: '100%',
                        maxHeight: '100%',
                        objectFit: 'cover',
                    }}
                />
            ) : (
                <Typography variant="h2" sx={{opacity: 0.3}}>
                    🎮
                </Typography>
            )}
            <Chip
                icon={game.isOnline ? <Cloud/> : <CloudOff/>}
                label={game.isOnline ? 'Online' : 'Offline'}
                size="small"
                color={game.isOnline ? 'success' : 'default'}
                sx={{
                    position: 'absolute',
                    top: 8,
                    right: 8,
                    backdropFilter: 'blur(8px)',
                    fontWeight: 600,
                }}
            />
            {game.isOnline && game.currentPlayersCount !== undefined && (
                <PlayerCountBadge count={game.currentPlayersCount}/>
            )}
        </CardMedia>
    );
}

interface PlayerCountBadgeProps {
    count: number;
}

function PlayerCountBadge({count}: PlayerCountBadgeProps) {
    return (
        <Box
            sx={{
                position: 'absolute',
                top: 44,
                right: 8,
                display: 'flex',
                alignItems: 'center',
                gap: 0.5,
                backgroundColor: alpha('#000', 0.7),
                backdropFilter: 'blur(8px)',
                borderRadius: 1,
                px: 1,
                py: 0.5,
            }}
        >
            <People sx={{fontSize: 16, color: 'white'}}/>
            <Typography
                variant="caption"
                sx={{
                    color: 'white',
                    fontWeight: 600,
                }}
            >
                {count}
            </Typography>
        </Box>
    );
}

interface ShopGameCardProps {
    game: ShopGameCardData;
    onPurchase: (gameId: string) => void;
    isPurchasing: boolean;
    rulesButton?: React.ReactNode;
}

export function ShopGameCard({game, onPurchase, isPurchasing, rulesButton}: ShopGameCardProps) {
    const formatPrice = (price: number, currency: string) => {
        return new Intl.NumberFormat('en-EU', {
            style: 'currency',
            currency: currency || 'EUR',
        }).format(price);
    };

    return (
        <BaseGameCard game={game} rulesButton={rulesButton}>
            <Box sx={{display: 'flex', justifyContent: 'space-between', alignItems: 'center'}}>
                <Typography
                    variant="h6"
                    fontWeight="bold"
                    sx={{
                        background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
                        backgroundClip: 'text',
                        WebkitBackgroundClip: 'text',
                        WebkitTextFillColor: 'transparent',
                    }}
                >
                    {formatPrice(game.price, game.currency)}
                </Typography>
                {game.isOwned ? (
                    <Chip
                        icon={<CheckCircle/>}
                        label="Owned"
                        color="success"
                        variant="outlined"
                        sx={{
                            borderColor: 'rgba(16, 185, 129, 0.5)',
                            fontWeight: 600,
                        }}
                    />
                ) : (
                    <Button
                        variant="contained"
                        startIcon={isPurchasing ? <CircularProgress size={20} color="inherit"/> : <ShoppingCart/>}
                        onClick={() => onPurchase(game.gameId)}
                        disabled={isPurchasing}
                        sx={{
                            background: 'linear-gradient(135deg, #C084FC 0%, #9333EA 100%)',
                            '&:hover': {
                                background: 'linear-gradient(135deg, #9333EA 0%, #7C3AED 100%)',
                            },
                        }}
                    >
                        {isPurchasing ? 'Processing...' : 'Buy Now'}
                    </Button>
                )}
            </Box>
        </BaseGameCard>
    );
}

interface LibraryGameCardProps {
    game: LibraryGameCardData;
    onPlay: (gameId: string) => void;
    isFavorite: boolean;
    onToggleFavorite: (gameId: string, isFavorite: boolean) => void;
    isTogglingFavorite: boolean;
    rulesButton?: React.ReactNode;
}

export function LibraryGameCard({
                                    game,
                                    onPlay,
                                    isFavorite,
                                    onToggleFavorite,
                                    isTogglingFavorite,
                                    rulesButton,
                                }: LibraryGameCardProps) {
    const handleFavoriteClick = (e: React.MouseEvent) => {
        e.stopPropagation();
        onToggleFavorite(game.gameId, isFavorite);
    };

    return (
        <BaseGameCard
            game={game}
            rulesButton={
                <Box sx={{display: 'flex', alignItems: 'center', gap: 0.5}}>
                    <Tooltip title={isFavorite ? 'Remove from favorites' : 'Add to favorites (max 10)'}>
                        <IconButton
                            size="small"
                            onClick={handleFavoriteClick}
                            disabled={isTogglingFavorite}
                            sx={{
                                color: isFavorite ? 'warning.main' : 'action.disabled',
                                '&:hover': {
                                    color: isFavorite ? 'warning.dark' : 'warning.light',
                                },
                            }}
                        >
                            {isFavorite ? <Star/> : <StarBorder/>}
                        </IconButton>
                    </Tooltip>
                    {rulesButton}
                </Box>
            }
        >
            {game.purchasedAt && (
                <Typography variant="caption" color="text.disabled" sx={{mb: 1}}>
                    Purchased: {new Date(game.purchasedAt).toLocaleDateString()}
                </Typography>
            )}
            <Button
                variant="contained"
                color="primary"
                startIcon={<PlayArrow/>}
                onClick={() => onPlay(game.gameId)}
                disabled={!game.isOnline}
                fullWidth
                sx={{
                    background: game.isOnline
                        ? 'linear-gradient(135deg, #10B981 0%, #059669 100%)'
                        : undefined,
                    boxShadow: game.isOnline ? '0 4px 15px rgba(16, 185, 129, 0.3)' : undefined,
                    '&:hover': {
                        background: game.isOnline
                            ? 'linear-gradient(135deg, #059669 0%, #047857 100%)'
                            : undefined,
                    },
                }}
            >
                {game.isOnline ? 'Play Now' : 'Game Offline'}
            </Button>
        </BaseGameCard>
    );
}

export function GameCardSkeleton() {
    return (
        <Card
            sx={{
                height: '100%',
                background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.08) 0%, rgba(255, 135, 192, 0.06) 100%)',
                backdropFilter: 'blur(12px)',
                border: '1px solid rgba(192, 132, 252, 0.2)',
                borderRadius: 4,
            }}
        >
            <Skeleton variant="rectangular" height={180} sx={{bgcolor: 'rgba(192, 132, 252, 0.1)'}}/>
            <CardContent>
                <Skeleton variant="text" width="60%" height={32} sx={{bgcolor: 'rgba(192, 132, 252, 0.1)'}}/>
                <Skeleton variant="text" width="100%" sx={{bgcolor: 'rgba(192, 132, 252, 0.1)'}}/>
                <Skeleton variant="text" width="80%" sx={{bgcolor: 'rgba(192, 132, 252, 0.1)'}}/>
                <Box sx={{display: 'flex', justifyContent: 'space-between', mt: 2}}>
                    <Skeleton variant="text" width={60} height={32} sx={{bgcolor: 'rgba(192, 132, 252, 0.1)'}}/>
                    <Skeleton
                        variant="rectangular"
                        width={100}
                        height={36}
                        sx={{borderRadius: 1, bgcolor: 'rgba(192, 132, 252, 0.1)'}}
                    />
                </Box>
            </CardContent>
        </Card>
    );
}
