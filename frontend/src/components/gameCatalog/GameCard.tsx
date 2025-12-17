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
                backgroundColor: 'background.paper',
                border: `1px solid ${alpha(primaryMain, 0.12)}`,
                cursor: game.isOnline ? 'pointer' : 'not-allowed',
                opacity: game.isOnline ? 1 : 0.6,
                transition: 'all 0.35s cubic-bezier(0.4, 0, 0.2, 1)',
                '&:hover': game.isOnline
                    ? {
                        transform: 'translateY(-6px)',
                        borderColor: alpha(primaryMain, 0.28),
                        boxShadow: `0 20px 40px ${alpha(primaryMain, 0.12)}, 0 0 30px ${alpha(primaryMain, 0.06)}`,
                        '& .game-card-image': {
                            transform: 'scale(1.06)',
                        },
                        '& .game-card-title': {
                            color: primaryMain,
                            textShadow: `0 0 14px ${alpha(primaryMain, 0.25)}`,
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
                    sx={{
                        position: 'absolute',
                        top: 0,
                        left: 0,
                        right: 0,
                        bottom: 0,
                        background: `linear-gradient(180deg, rgba(0,0,0,0) 0%, ${alpha('#000', 0.18)} 50%, ${alpha(theme.palette.background.default, 0.9)} 100%)`,
                        opacity: 0.4,
                        pointerEvents: 'none',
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

            <CardContent sx={{flexGrow: 1, display: 'flex', flexDirection: 'column', gap: 1}}>
                <Typography variant="h6" className="game-card-title" sx={{transition: 'all 0.3s ease', display: 'flex', alignItems: 'center', justifyContent: 'space-between'}}>
                    <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                        {game.name}
                    </Box>
                </Typography>
                {!game.isOnline && (
                    <Typography variant="body2" color="error">
                        Currently Unavailable
                    </Typography>
                )}
            </CardContent>
        </Card>
    );
};
