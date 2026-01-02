import {
    Box,
    Card,
    CardContent,
    Typography,
    Grid,
    Avatar,
    Stack,
    Chip,
    Skeleton,
    Alert,
    Divider,
    Paper,
} from '@mui/material';
import {
    EmojiEvents as WinIcon,
    ThumbDown as LossIcon,
    Handshake as DrawIcon,
    SportsEsports as GamesIcon,
    TrendingUp as WinRateIcon,
    WorkspacePremium as AchievementIcon,
} from '@mui/icons-material';
import type { PlayerStats, GameStats } from '../../types/statistics';

interface PlayerStatsSectionProps {
    stats: PlayerStats | undefined;
    isLoading: boolean;
    error: Error | null;
}

const StatBox = ({ 
    icon, 
    label, 
    value, 
    color = 'primary.main',
    subtext
}: { 
    icon: React.ReactNode; 
    label: string; 
    value: string | number;
    color?: string;
    subtext?: string;
}) => (
    <Paper 
        elevation={0}
        sx={{ 
            p: 2, 
            textAlign: 'center',
            background: 'linear-gradient(135deg, rgba(40, 167, 69, 0.08) 0%, rgba(192, 132, 252, 0.08) 100%)',
            backdropFilter: 'blur(10px)',
            border: '1px solid',
            borderColor: 'rgba(40, 167, 69, 0.2)',
            borderRadius: 2,
            height: '100%',
            display: 'flex',
            flexDirection: 'column',
            justifyContent: 'center',
            alignItems: 'center',
            transition: 'transform 0.2s ease',
            '&:hover': {
                transform: 'translateY(-2px)',
            }
        }}
    >
        <Box sx={{ color, mb: 1 }}>
            {icon}
        </Box>
        <Typography variant="h4" fontWeight="bold" sx={{ color }}>
            {value}
        </Typography>
        <Typography variant="body2" color="text.secondary">
            {label}
        </Typography>
        {subtext && (
            <Typography variant="caption" color="text.disabled">
                {subtext}
            </Typography>
        )}
    </Paper>
);

const GameStatRow = ({ game }: { game: GameStats }) => (
    <Stack 
        direction="row" 
        spacing={2} 
        alignItems="center" 
        sx={{ 
            py: 1.5,
            px: 2,
            borderRadius: 1,
            '&:hover': {
                bgcolor: 'action.hover'
            }
        }}
    >
        <Avatar
            src={game.gameIconUrl || undefined}
            sx={{ width: 40, height: 40, bgcolor: 'primary.dark' }}
        >
            <GamesIcon fontSize="small" />
        </Avatar>
        <Box sx={{ flex: 1 }}>
            <Typography variant="body1" fontWeight="medium">
                {game.gameName}
            </Typography>
            <Typography variant="caption" color="text.secondary">
                {game.totalGamesPlayed} games played
            </Typography>
        </Box>
        <Stack direction="row" spacing={1} alignItems="center">
            <Chip
                icon={<WinIcon />}
                label={game.wins}
                size="small"
                sx={{ 
                    bgcolor: 'success.main',
                    color: 'success.contrastText',
                    '& .MuiChip-icon': { color: 'inherit' }
                }}
            />
            <Chip
                icon={<LossIcon />}
                label={game.losses}
                size="small"
                sx={{ 
                    bgcolor: 'error.main',
                    color: 'error.contrastText',
                    '& .MuiChip-icon': { color: 'inherit' }
                }}
            />
            <Chip
                icon={<DrawIcon />}
                label={game.draws}
                size="small"
                sx={{ 
                    bgcolor: 'warning.main',
                    color: 'warning.contrastText',
                    '& .MuiChip-icon': { color: 'inherit' }
                }}
            />
            <Chip
                label={`${game.winRate}%`}
                size="small"
                color="primary"
                variant="outlined"
            />
        </Stack>
    </Stack>
);

const LoadingSkeleton = () => (
    <Box>
        <Grid container spacing={2} sx={{ mb: 3 }}>
            {[1, 2, 3, 4, 5, 6].map((i) => (
                <Grid size={{ xs: 6, sm: 4, md: 2 }} key={i}>
                    <Skeleton variant="rounded" height={120} />
                </Grid>
            ))}
        </Grid>
        <Card>
            <CardContent>
                <Skeleton width="30%" height={32} sx={{ mb: 2 }} />
                {[1, 2, 3].map((i) => (
                    <Stack key={i} direction="row" spacing={2} sx={{ mb: 2 }}>
                        <Skeleton variant="circular" width={40} height={40} />
                        <Box sx={{ flex: 1 }}>
                            <Skeleton width="40%" height={24} />
                            <Skeleton width="20%" height={18} />
                        </Box>
                        <Skeleton width={200} height={32} />
                    </Stack>
                ))}
            </CardContent>
        </Card>
    </Box>
);

export const PlayerStatsSection = ({ 
    stats, 
    isLoading, 
    error 
}: PlayerStatsSectionProps) => {
    if (isLoading) {
        return (
            <Box sx={{ mt: 4 }}>
                <Typography variant="h5" gutterBottom fontWeight={600} sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                    <WinRateIcon color="primary" />
                    Statistics
                </Typography>
                <LoadingSkeleton />
            </Box>
        );
    }

    if (error) {
        return (
            <Alert severity="error" sx={{ mt: 4 }}>
                Failed to load statistics: {error.message}
            </Alert>
        );
    }

    if (!stats) {
        return null;
    }

    return (
        <Box sx={{ mt: 4 }}>
            <Typography variant="h5" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                <WinRateIcon color="primary" />
                Statistics
            </Typography>

            {/* Overall Stats Grid */}
            <Grid container spacing={2} sx={{ mb: 3 }}>
                <Grid size={{ xs: 6, sm: 4, md: 2 }}>
                    <StatBox
                        icon={<WinIcon fontSize="large" />}
                        label="Wins"
                        value={stats.totalWins}
                        color="success.main"
                    />
                </Grid>
                <Grid size={{ xs: 6, sm: 4, md: 2 }}>
                    <StatBox
                        icon={<LossIcon fontSize="large" />}
                        label="Losses"
                        value={stats.totalLosses}
                        color="error.main"
                    />
                </Grid>
                <Grid size={{ xs: 6, sm: 4, md: 2 }}>
                    <StatBox
                        icon={<DrawIcon fontSize="large" />}
                        label="Draws"
                        value={stats.totalDraws}
                        color="warning.main"
                    />
                </Grid>
                <Grid size={{ xs: 6, sm: 4, md: 2 }}>
                    <StatBox
                        icon={<GamesIcon fontSize="large" />}
                        label="Total Games"
                        value={stats.totalGamesPlayed}
                        color="info.main"
                    />
                </Grid>
                <Grid size={{ xs: 6, sm: 4, md: 2 }}>
                    <StatBox
                        icon={<WinRateIcon fontSize="large" />}
                        label="Win Rate"
                        value={`${stats.overallWinRate}%`}
                        color="primary.main"
                    />
                </Grid>
                <Grid size={{ xs: 6, sm: 4, md: 2 }}>
                    <StatBox
                        icon={<AchievementIcon fontSize="large" />}
                        label="Achievements"
                        value={stats.totalAchievements}
                        color="secondary.main"
                        subtext={`${stats.gamesWithActivity} games`}
                    />
                </Grid>
            </Grid>

            {/* Per-Game Stats */}
            {stats.gameStats && stats.gameStats.length > 0 && (
                <Card sx={{
                    background: 'linear-gradient(135deg, rgba(40, 167, 69, 0.1) 0%, rgba(192, 132, 252, 0.1) 100%)',
                    backdropFilter: 'blur(10px)',
                    bgcolor: 'rgba(255, 255, 255, 0.05)',
                    border: '1px solid',
                    borderColor: 'rgba(40, 167, 69, 0.3)',
                }}>
                    <CardContent>
                        <Typography variant="h6" gutterBottom fontWeight={600}>
                            Stats by Game
                        </Typography>
                        <Divider sx={{ mb: 2 }} />
                        <Stack spacing={0}>
                            {stats.gameStats.map((game) => (
                                <GameStatRow key={game.gameId} game={game} />
                            ))}
                        </Stack>
                    </CardContent>
                </Card>
            )}

            {/* Empty State */}
            {(!stats.gameStats || stats.gameStats.length === 0) && stats.totalGamesPlayed === 0 && (
                <Card sx={{ 
                    p: 4, 
                    textAlign: 'center',
                    background: 'linear-gradient(135deg, rgba(40, 167, 69, 0.1) 0%, rgba(192, 132, 252, 0.1) 100%)',
                    backdropFilter: 'blur(10px)',
                    bgcolor: 'rgba(255, 255, 255, 0.05)',
                    border: '1px solid',
                    borderColor: 'rgba(40, 167, 69, 0.3)',
                }}>
                    <GamesIcon sx={{ fontSize: 48, color: 'text.disabled', mb: 2 }} />
                    <Typography color="text.secondary">
                        No games played yet. Start playing to see your statistics!
                    </Typography>
                </Card>
            )}
        </Box>
    );
};

export default PlayerStatsSection;
