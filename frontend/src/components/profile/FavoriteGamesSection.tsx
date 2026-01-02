import {Alert, Box, Card, CardContent, CardMedia, Chip, CircularProgress, Grid, Typography} from '@mui/material';
import {Cloud, CloudOff, Star} from '@mui/icons-material';
import {useProfileFavorites} from '../../hooks';
import type {FavoriteGame} from '../../services/favoritesApi';

interface FavoriteGamesCardProps {
    game: FavoriteGame;
    showStar?: boolean;
    showOnlineStatus?: boolean;
    showDescription?: boolean;
}

const FavoriteGameCard = ({
                              game,
                              showStar = true,
                              showOnlineStatus = true,
                              showDescription = true
                          }: FavoriteGamesCardProps) => {
    return (
        <Card
            sx={{
                height: '100%',
                minHeight: showDescription ? 200 : 160,
                display: 'flex',
                flexDirection: 'column',
                transition: 'transform 0.2s, box-shadow 0.2s',
                position: 'relative',
                background: 'linear-gradient(135deg, rgba(255, 176, 32, 0.1) 0%, rgba(192, 132, 252, 0.1) 100%)',
                backdropFilter: 'blur(10px)',
                border: '1px solid',
                borderColor: 'rgba(255, 176, 32, 0.2)',
                '&:hover': {
                    transform: 'translateY(-4px)',
                    boxShadow: 4,
                    borderColor: 'rgba(255, 176, 32, 0.4)',
                },
            }}
        >
            {showStar && (
                <Box
                    sx={{
                        position: 'absolute',
                        top: 8,
                        left: 8,
                        zIndex: 1,
                        display: 'flex',
                        alignItems: 'center',
                        gap: 0.5,
                        backgroundColor: 'rgba(0, 0, 0, 0.6)',
                        backdropFilter: 'blur(4px)',
                        borderRadius: 1,
                        px: 1,
                        py: 0.5,
                    }}
                >
                    <Star sx={{fontSize: 16, color: 'warning.main'}}/>
                </Box>
            )}

            <CardMedia
                component="div"
                sx={{
                    height: 120,
                    bgcolor: 'grey.800',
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
                            width: '100%',
                            height: '100%',
                            objectFit: 'cover',
                        }}
                    />
                ) : (
                    <Typography variant="h3" sx={{opacity: 0.3}}>
                        🎮
                    </Typography>
                )}
                {showOnlineStatus && (
                    <Chip
                        icon={game.isOnline ? <Cloud sx={{fontSize: 14}}/> : <CloudOff sx={{fontSize: 14}}/>}
                        label={game.isOnline ? 'Online' : 'Offline'}
                        size="small"
                        color={game.isOnline ? 'success' : 'default'}
                        sx={{
                            position: 'absolute',
                            top: 8,
                            right: 8,
                            height: 24,
                            '& .MuiChip-label': {
                                px: 0.5,
                                fontSize: '0.7rem',
                            },
                        }}
                    />
                )}
            </CardMedia>
            <CardContent sx={{flexGrow: 1, py: 1.5, px: 2}}>
                <Typography
                    variant="subtitle2"
                    component="h4"
                    noWrap
                    title={game.name}
                >
                    {game.name}
                </Typography>
                {showDescription && game.description && (
                    <Typography
                        variant="caption"
                        color="text.secondary"
                        sx={{
                            display: '-webkit-box',
                            WebkitLineClamp: 2,
                            WebkitBoxOrient: 'vertical',
                            overflow: 'hidden',
                        }}
                    >
                        {game.description}
                    </Typography>
                )}
            </CardContent>
        </Card>
    );
};

interface FavoriteGamesSectionProps {
    profileId: string;
    isOwnProfile?: boolean;
    showStar?: boolean;
    showOnlineStatus?: boolean;
    showDescription?: boolean;
}

export const FavoriteGamesSection = ({
                                         profileId,
                                         isOwnProfile = false,
                                         showStar = false,
                                         showOnlineStatus = false,
                                         showDescription = false
                                     }: FavoriteGamesSectionProps) => {
    const {data: favorites, isLoading, error} = useProfileFavorites(profileId);

    if (isLoading) {
        return (
            <Card sx={{mt: 3}}>
                <CardContent>
                    <Box sx={{display: 'flex', alignItems: 'center', gap: 1, mb: 2}}>
                        <Star sx={{color: 'warning.main'}}/>
                        <Typography variant="h6">Favorite Games</Typography>
                    </Box>
                    <Box sx={{display: 'flex', justifyContent: 'center', py: 4}}>
                        <CircularProgress size={32}/>
                    </Box>
                </CardContent>
            </Card>
        );
    }

    if (error) {
        return (
            <Card sx={{mt: 3}}>
                <CardContent>
                    <Box sx={{display: 'flex', alignItems: 'center', gap: 1, mb: 2}}>
                        <Star sx={{color: 'warning.main'}}/>
                        <Typography variant="h6">Favorite Games</Typography>
                    </Box>
                    <Alert severity="error" sx={{mt: 2}}>
                        Failed to load favorite games
                    </Alert>
                </CardContent>
            </Card>
        );
    }

    if (!favorites || favorites.length === 0) {
        return (
            <Card sx={{
                background: 'linear-gradient(135deg, rgba(255, 176, 32, 0.1) 0%, rgba(255, 135, 192, 0.1) 100%)',
                backdropFilter: 'blur(10px)',
                bgcolor: 'rgba(255, 255, 255, 0.05)',
                border: '1px solid',
                borderColor: 'rgba(255, 176, 32, 0.3)',
            }}>
                <CardContent>
                    <Box sx={{display: 'flex', alignItems: 'center', gap: 1, mb: 2}}>
                        <Star sx={{color: 'warning.main'}}/>
                        <Typography variant="h6" fontWeight={600}>Favorite Games</Typography>
                    </Box>
                    <Box sx={{textAlign: 'center', py: 3}}>
                        <Typography variant="h2" sx={{mb: 1, opacity: 0.3}}>
                            ⭐
                        </Typography>
                        <Typography color="text.secondary">
                            {isOwnProfile
                                ? "You haven't added any favorite games yet"
                                : "No favorite games to display"}
                        </Typography>
                        {isOwnProfile && (
                            <Typography variant="caption" color="text.disabled" sx={{display: 'block', mt: 1}}>
                                Mark games as favorites from your Library
                            </Typography>
                        )}
                    </Box>
                </CardContent>
            </Card>
        );
    }

    return (
        <Card sx={{
            background: 'linear-gradient(135deg, rgba(255, 176, 32, 0.1) 0%, rgba(255, 135, 192, 0.1) 100%)',
            backdropFilter: 'blur(10px)',
            bgcolor: 'rgba(255, 255, 255, 0.05)',
            border: '1px solid',
            borderColor: 'rgba(255, 176, 32, 0.3)',
        }}>
            <CardContent>
                <Box sx={{display: 'flex', alignItems: 'center', gap: 1, mb: 2}}>
                    <Star sx={{color: 'warning.main'}}/>
                    <Typography variant="h6" fontWeight={600}>
                        Favorite Games
                    </Typography>
                    <Chip
                        label={favorites.length}
                        size="small"
                        sx={{ml: 1, height: 20, fontSize: '0.75rem', bgcolor: 'rgba(255, 176, 32, 0.2)', borderColor: 'warning.main'}}
                        variant="outlined"
                    />
                </Box>
                <Grid container spacing={2}>
                    {favorites.map((game) => (
                        <Grid size={{xs: 6, sm: 4, md: 3}} key={game.gameId}>
                            <FavoriteGameCard
                                game={game}
                                showStar={showStar}
                                showOnlineStatus={showOnlineStatus}
                                showDescription={showDescription}
                            />
                        </Grid>
                    ))}
                </Grid>
            </CardContent>
        </Card>
    );
};

export default FavoriteGamesSection;
