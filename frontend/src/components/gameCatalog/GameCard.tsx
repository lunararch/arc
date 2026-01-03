import {Box, Card, CardContent, CardMedia, Chip, Typography} from '@mui/material';
import PeopleIcon from '@mui/icons-material/People';
import type {GameCatalogEntry} from '../../services/api';
import {alpha, useTheme} from '@mui/material/styles';
import React from 'react';

interface GameCardProps {
    game: GameCatalogEntry;
    onSelect: (gameId: string) => void;
}

export const GameCard = ({ game, onSelect }: GameCardProps) => {
    const handleCardClick = () => {
        if (game.isOnline) {
            onSelect(game.gameId);
        }
    };

    const theme = useTheme();
    const primaryMain = theme.palette.primary.main;
    const backgroundPaper = theme.palette.background.paper;

    const fallbackSvg = `<svg xmlns="http://www.w3.org/2000/svg" width="400" height="500"><defs><linearGradient id="grad" x1="0%" y1="0%" x2="100%" y2="100%"><stop offset="0%" style="stop-color:${primaryMain};stop-opacity:1" /><stop offset="100%" style="stop-color:${backgroundPaper};stop-opacity:1" /></linearGradient></defs><rect width="400" height="500" fill="url(#grad)"/><text x="50%" y="50%" dominant-baseline="middle" text-anchor="middle" font-family="Arial" font-size="100" fill="white">🎮</text></svg>`;
    const fallbackImage = `data:image/svg+xml,${encodeURIComponent(fallbackSvg)}`;

    return (
        <Card
            onClick={handleCardClick}
            sx={{
                height: '100%',
                minHeight: 400,
                display: 'flex',
                flexDirection: 'column',
                background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.08) 0%, rgba(255, 135, 192, 0.06) 100%)',
                backdropFilter: 'blur(12px)',
                border: '1px solid rgba(192, 132, 252, 0.2)',
                borderRadius: 4,
                cursor: game.isOnline ? 'pointer' : 'not-allowed',
                opacity: game.isOnline ? 1 : 0.6,
                transition: 'all 0.35s cubic-bezier(0.4, 0, 0.2, 1)',
                overflow: 'hidden',
                '&:hover': game.isOnline
                    ? {
                        transform: 'translateY(-8px) scale(1.02)',
                        borderColor: 'rgba(192, 132, 252, 0.5)',
                        boxShadow: '0 25px 50px rgba(192, 132, 252, 0.2), 0 0 40px rgba(192, 132, 252, 0.1)',
                        '& .game-card-image': {
                            transform: 'scale(1.08)',
                        },
                        '& .game-card-title': {
                            background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
                            backgroundClip: 'text',
                            WebkitBackgroundClip: 'text',
                            WebkitTextFillColor: 'transparent',
                        },
                        '& .game-card-overlay': {
                            opacity: 0.6,
                        },
                    }
                    : {},
            }}
        >
            <Box sx={{position: 'relative', height: 300, overflow: 'hidden'}}>
                {game.iconUrl ? (
                    <CardMedia
                        component="img"
                        image={game.iconUrl}
                        alt={`${game.name} cover`}
                        className="game-card-image"
                        onError={(e: React.SyntheticEvent<HTMLImageElement>) => {
                            e.currentTarget.src = fallbackImage;
                        }}
                        sx={{
                            width: '100%',
                            height: '100%',
                            objectFit: 'cover',
                            objectPosition: 'center top',
                            transition: 'transform 0.6s cubic-bezier(0.4, 0, 0.2, 1)',
                        }}
                    />
                ) : (
                    <Box
                        sx={{
                            width: '100%',
                            height: '100%',
                            display: 'flex',
                            alignItems: 'center',
                            justifyContent: 'center',
                            background: `linear-gradient(135deg, ${alpha(primaryMain, 0.24)} 0%, ${alpha(primaryMain, 0.08)} 50%, ${alpha(theme.palette.background.default, 0.8)} 100%)`,
                        }}
                    >
                        <Typography sx={{fontSize: '6rem', filter: 'drop-shadow(0 4px 8px rgba(0, 0, 0, 0.5))'}}>
                            🎮
                        </Typography>
                    </Box>
                )}

                <Box
                    className="game-card-overlay"
                    sx={{
                        position: 'absolute',
                        top: 0,
                        left: 0,
                        right: 0,
                        bottom: 0,
                        background: 'linear-gradient(180deg, transparent 0%, rgba(26, 18, 37, 0.4) 50%, rgba(26, 18, 37, 0.95) 100%)',
                        opacity: 0.5,
                        pointerEvents: 'none',
                        transition: 'opacity 0.35s ease',
                    }}
                />

                <Chip
                    label={game.isOnline ? 'ONLINE' : 'OFFLINE'}
                    color={game.isOnline ? 'success' : 'default'}
                    size="small"
                    sx={{
                        position: 'absolute',
                        top: 16,
                        right: 16,
                        zIndex: 2,
                        fontWeight: 700,
                        backdropFilter: 'blur(8px)',
                        background: game.isOnline 
                            ? 'linear-gradient(135deg, rgba(16, 185, 129, 0.9) 0%, rgba(5, 150, 105, 0.9) 100%)'
                            : 'rgba(100, 100, 100, 0.8)',
                        border: '1px solid',
                        borderColor: game.isOnline ? 'rgba(16, 185, 129, 0.5)' : 'rgba(100, 100, 100, 0.3)',
                        boxShadow: game.isOnline ? '0 4px 15px rgba(16, 185, 129, 0.3)' : 'none',
                    }}
                />
                
                {game.isOnline && (
                    <Box
                        sx={{
                            position: 'absolute',
                            top: 52,
                            right: 16,
                            zIndex: 2,
                            display: 'flex',
                            alignItems: 'center',
                            gap: 0.5,
                            backgroundColor: alpha('#000', 0.6),
                            backdropFilter: 'blur(8px)',
                            borderRadius: 1,
                            px: 1,
                            py: 0.5,
                        }}
                    >
                        <PeopleIcon sx={{ fontSize: 16, color: 'white' }} />
                        <Typography
                            variant="caption"
                            sx={{
                                color: 'white',
                                fontWeight: 600,
                            }}
                        >
                            {game.currentPlayersCount}
                        </Typography>
                    </Box>
                )}
            </Box>

            <CardContent sx={{
                flexGrow: 1, 
                display: 'flex', 
                flexDirection: 'column', 
                gap: 1,
                background: 'linear-gradient(180deg, rgba(26, 18, 37, 0.3) 0%, rgba(26, 18, 37, 0.7) 100%)',
            }}>
                <Typography 
                    variant="h6" 
                    className="game-card-title" 
                    sx={{
                        transition: 'all 0.3s ease', 
                        display: 'flex', 
                        alignItems: 'center', 
                        justifyContent: 'space-between',
                        fontWeight: 700,
                    }}
                >
                    <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                        {game.name}
                    </Box>
                </Typography>
                {!game.isOnline && (
                    <Typography 
                        variant="body2" 
                        sx={{
                            color: '#EF4444',
                            fontWeight: 500,
                        }}
                    >
                        Currently Unavailable
                    </Typography>
                )}
            </CardContent>
        </Card>
    );
};
