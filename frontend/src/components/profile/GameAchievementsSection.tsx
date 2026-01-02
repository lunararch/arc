import { useState } from 'react';
import {
    Box,
    Card,
    CardContent,
    Typography,
    Avatar,
    Chip,
    LinearProgress,
    Stack,
    IconButton,
    Tooltip,
    Skeleton,
    Alert,
} from '@mui/material';
import {
    EmojiEvents as TrophyIcon,
    ExpandMore as ExpandMoreIcon,
    ExpandLess as ExpandLessIcon,
    Lock as LockIcon,
    CheckCircle as UnlockedIcon,
    SportsEsports as GameIcon,
} from '@mui/icons-material';
import type { GameAchievements, AchievementDetail } from '../../types/statistics';

interface GameAchievementsSectionProps {
    achievementsByGame: GameAchievements[] | undefined;
    isLoading: boolean;
    error: Error | null;
}

const AchievementBadge = ({ achievement }: { achievement: AchievementDetail }) => {
    const formatDate = (dateStr: string | null) => {
        if (!dateStr) return '';
        return new Date(dateStr).toLocaleDateString(undefined, {
            year: 'numeric',
            month: 'short',
            day: 'numeric'
        });
    };

    return (
        <Tooltip
            title={
                <Box sx={{ p: 0.5 }}>
                    <Typography variant="subtitle2" fontWeight="bold">
                        {achievement.name}
                    </Typography>
                    <Typography variant="body2" sx={{ mt: 0.5 }}>
                        {achievement.description}
                    </Typography>
                    {achievement.unlocked && achievement.unlockedAt && (
                        <Typography variant="caption" sx={{ display: 'block', mt: 1, color: 'success.main' }}>
                            Unlocked: {formatDate(achievement.unlockedAt)}
                        </Typography>
                    )}
                </Box>
            }
            arrow
        >
            <Box
                sx={{
                    position: 'relative',
                    width: 56,
                    height: 56,
                    borderRadius: 1,
                    bgcolor: achievement.unlocked ? 'primary.main' : 'action.disabledBackground',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    opacity: achievement.unlocked ? 1 : 0.5,
                    transition: 'transform 0.2s, box-shadow 0.2s',
                    cursor: 'pointer',
                    '&:hover': {
                        transform: 'scale(1.1)',
                        boxShadow: 3,
                    }
                }}
            >
                <TrophyIcon 
                    sx={{ 
                        fontSize: 32,
                        color: achievement.unlocked ? 'primary.contrastText' : 'text.disabled'
                    }} 
                />
                {!achievement.unlocked && (
                    <LockIcon
                        sx={{
                            position: 'absolute',
                            bottom: 2,
                            right: 2,
                            fontSize: 14,
                            color: 'text.disabled'
                        }}
                    />
                )}
            </Box>
        </Tooltip>
    );
};

const GameAchievementCard = ({ game }: { game: GameAchievements }) => {
    const [expanded, setExpanded] = useState(false);
    const displayedAchievements = expanded ? game.achievements : game.achievements.slice(0, 5);

    return (
        <Card 
            sx={{ 
                mb: 2,
                background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.08) 0%, rgba(255, 176, 32, 0.08) 100%)',
                backdropFilter: 'blur(10px)',
                border: '1px solid',
                borderColor: 'rgba(192, 132, 252, 0.2)',
                '&:hover': {
                    boxShadow: 2,
                    borderColor: 'rgba(192, 132, 252, 0.4)',
                }
            }}
        >
            <CardContent sx={{ p: 2 }}>
                {/* Game Header */}
                <Stack direction="row" spacing={2} alignItems="center" sx={{ mb: 2 }}>
                    <Avatar
                        src={game.gameIconUrl || undefined}
                        sx={{ 
                            width: 60, 
                            height: 60,
                            bgcolor: 'primary.dark'
                        }}
                    >
                        <GameIcon />
                    </Avatar>
                    <Box sx={{ flex: 1 }}>
                        <Typography variant="h6" fontWeight="bold">
                            {game.gameName}
                        </Typography>
                        <Stack direction="row" spacing={1} alignItems="center" sx={{ mt: 0.5 }}>
                            <Typography variant="body2" color="text.secondary">
                                Achievement Progress
                            </Typography>
                            <Chip
                                label={`${game.unlockedCount} of ${game.totalCount}`}
                                size="small"
                                color={game.progressPercent === 100 ? 'success' : 'default'}
                                sx={{ height: 20 }}
                            />
                        </Stack>
                    </Box>
                    <Box sx={{ minWidth: 100, textAlign: 'right' }}>
                        <Typography variant="h5" fontWeight="bold" color="primary">
                            {game.progressPercent.toFixed(0)}%
                        </Typography>
                    </Box>
                </Stack>

                {/* Progress Bar */}
                <LinearProgress
                    variant="determinate"
                    value={game.progressPercent}
                    sx={{
                        height: 6,
                        borderRadius: 3,
                        mb: 2,
                        bgcolor: 'action.hover',
                        '& .MuiLinearProgress-bar': {
                            borderRadius: 3,
                        }
                    }}
                />

                {/* Achievement Icons */}
                <Stack 
                    direction="row" 
                    spacing={1} 
                    flexWrap="wrap" 
                    useFlexGap
                    sx={{ mb: game.achievements.length > 5 ? 1 : 0 }}
                >
                    {displayedAchievements.map((achievement) => (
                        <AchievementBadge key={achievement.code} achievement={achievement} />
                    ))}
                    {!expanded && game.achievements.length > 5 && (
                        <Box
                            onClick={() => setExpanded(true)}
                            sx={{
                                width: 56,
                                height: 56,
                                borderRadius: 1,
                                bgcolor: 'action.hover',
                                display: 'flex',
                                alignItems: 'center',
                                justifyContent: 'center',
                                cursor: 'pointer',
                                '&:hover': {
                                    bgcolor: 'action.selected'
                                }
                            }}
                        >
                            <Typography variant="body2" fontWeight="bold">
                                +{game.achievements.length - 5}
                            </Typography>
                        </Box>
                    )}
                </Stack>

                {/* Expand/Collapse */}
                {game.achievements.length > 5 && (
                    <Box 
                        sx={{ 
                            display: 'flex', 
                            justifyContent: 'center',
                            mt: 1
                        }}
                    >
                        <IconButton 
                            size="small" 
                            onClick={() => setExpanded(!expanded)}
                            sx={{ color: 'text.secondary' }}
                        >
                            {expanded ? <ExpandLessIcon /> : <ExpandMoreIcon />}
                        </IconButton>
                    </Box>
                )}
            </CardContent>
        </Card>
    );
};

const LoadingSkeleton = () => (
    <Box>
        {[1, 2, 3].map((i) => (
            <Card key={i} sx={{ mb: 2 }}>
                <CardContent sx={{ p: 2 }}>
                    <Stack direction="row" spacing={2} alignItems="center" sx={{ mb: 2 }}>
                        <Skeleton variant="rounded" width={60} height={60} />
                        <Box sx={{ flex: 1 }}>
                            <Skeleton width="40%" height={28} />
                            <Skeleton width="60%" height={20} />
                        </Box>
                        <Skeleton width={60} height={40} />
                    </Stack>
                    <Skeleton variant="rounded" height={6} sx={{ mb: 2 }} />
                    <Stack direction="row" spacing={1}>
                        {[1, 2, 3, 4, 5].map((j) => (
                            <Skeleton key={j} variant="rounded" width={56} height={56} />
                        ))}
                    </Stack>
                </CardContent>
            </Card>
        ))}
    </Box>
);

export const GameAchievementsSection = ({ 
    achievementsByGame, 
    isLoading, 
    error 
}: GameAchievementsSectionProps) => {
    if (isLoading) {
        return (
            <Box>
                <Typography variant="h5" gutterBottom sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                    <TrophyIcon color="primary" />
                    Recent Activity
                </Typography>
                <LoadingSkeleton />
            </Box>
        );
    }

    if (error) {
        return (
            <Alert severity="error" sx={{ mb: 2 }}>
                Failed to load achievements: {error.message}
            </Alert>
        );
    }

    if (!achievementsByGame || achievementsByGame.length === 0) {
        return (
            <Box>
                <Typography variant="h5" gutterBottom fontWeight={600} sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                    <TrophyIcon color="primary" />
                    Recent Activity
                </Typography>
                <Card sx={{ 
                    p: 4, 
                    textAlign: 'center',
                    background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.1) 0%, rgba(255, 176, 32, 0.1) 100%)',
                    backdropFilter: 'blur(10px)',
                    bgcolor: 'rgba(255, 255, 255, 0.05)',
                    border: '1px solid',
                    borderColor: 'rgba(192, 132, 252, 0.3)',
                }}>
                    <TrophyIcon sx={{ fontSize: 48, color: 'text.disabled', mb: 2 }} />
                    <Typography color="text.secondary">
                        No achievements yet. Start playing games to unlock achievements!
                    </Typography>
                </Card>
            </Box>
        );
    }

    const totalUnlocked = achievementsByGame.reduce((sum, g) => sum + g.unlockedCount, 0);
    const totalAchievements = achievementsByGame.reduce((sum, g) => sum + g.totalCount, 0);

    return (
        <Box>
            <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ mb: 2 }}>
                <Typography variant="h5" fontWeight={600} sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                    <TrophyIcon color="primary" />
                    Recent Activity
                </Typography>
                <Chip
                    icon={<UnlockedIcon />}
                    label={`${totalUnlocked} / ${totalAchievements} Achievements`}
                    sx={{
                        bgcolor: 'rgba(192, 132, 252, 0.15)',
                        borderColor: 'primary.main',
                        fontWeight: 600,
                    }}
                    variant="outlined"
                />
            </Stack>
            
            {achievementsByGame.map((game) => (
                <GameAchievementCard key={game.gameId} game={game} />
            ))}
        </Box>
    );
};

export default GameAchievementsSection;
