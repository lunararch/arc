import {useEffect, useState} from 'react';
import {api, type AvailableAchievement} from '../../services/api';
import {useOverlay} from '../../context/OverlayContext';

interface AchievementDisplay {
    code: string;
    name: string;
    description: string;
    unlocked: boolean;
    unlockedAt?: string;
}

export function AchievementsWindowContent() {
  const [activeTab, setActiveTab] = useState<'all' | 'my-achievements'>('all');
    const [achievements, setAchievements] = useState<AchievementDisplay[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const { currentGameId } = useOverlay();

    useEffect(() => {
        const loadAchievements = async () => {
            try {
                setLoading(true);

                if (!currentGameId) {
                    const data = await api.getAchievements();
                    const displayData: AchievementDisplay[] = data.map(a => ({
                        code: a.achievementCode,
                        name: a.achievementCode,
                        description: a.description || 'Achievement unlocked!',
                        unlocked: true,
                        unlockedAt: a.unlockedAt
                    }));
                    setAchievements(displayData);
                } else {
                    const data = await api.getAchievementsForGame(currentGameId);
                    const unlockedCodes = new Set(data.unlocked.map(a => a.achievementCode));

                    const displayData: AchievementDisplay[] = data.available.map((achievement: AvailableAchievement) => {
                        const unlockedAchievement = data.unlocked.find(a => a.achievementCode === achievement.code);
                        return {
                            code: achievement.code,
                            name: achievement.name,
                            description: achievement.description,
                            unlocked: unlockedCodes.has(achievement.code),
                            unlockedAt: unlockedAchievement?.unlockedAt
                        };
                    });

                    setAchievements(displayData);
                }

                setError(null);
            } catch (err) {
                console.error('Failed to load achievements:', err);
                setError('Failed to load achievements');
            } finally {
                setLoading(false);
            }
        };

        loadAchievements();
    }, [currentGameId]);

    const unlockedCount = achievements.filter(a => a.unlocked).length;
    const totalCount = achievements.length;
    const progressPercent = totalCount > 0 ? Math.round((unlockedCount / totalCount) * 100) : 0;

    const filteredAchievements = activeTab === 'my-achievements'
        ? achievements.filter(a => a.unlocked)
        : achievements;

  return (
    <div>
      <div className="achievements-window__progress">
        <div className="achievements-window__progress-bar">
          <div 
            className="achievements-window__progress-fill" 
            style={{ width: `${progressPercent}%` }} 
          />
        </div>
        <span className="achievements-window__progress-text">
          {unlockedCount} OF {totalCount} ACHIEVEMENTS EARNED ({progressPercent}%)
        </span>
      </div>
      
      <div className="achievements-window__tabs">
        <button
          className={`achievements-window__tab ${activeTab === 'all' ? 'active' : ''}`}
          onClick={() => setActiveTab('all')}
        >
          ALL ACHIEVEMENTS
        </button>
        <button
          className={`achievements-window__tab ${activeTab === 'my-achievements' ? 'active' : ''}`}
          onClick={() => setActiveTab('my-achievements')}
        >
          MY ACHIEVEMENTS
        </button>
      </div>

        <div className="achievements-window__content">
            {loading ? (
                <div className="overlay-window__placeholder">
                    <div className="overlay-window__placeholder-icon">⏳</div>
                    <div className="overlay-window__placeholder-text">Loading achievements...</div>
                </div>
            ) : error ? (
                <div className="overlay-window__placeholder">
                    <div className="overlay-window__placeholder-icon">❌</div>
                    <div className="overlay-window__placeholder-text">{error}</div>
                </div>
            ) : filteredAchievements.length === 0 ? (
                <div className="overlay-window__placeholder">
                    <div className="overlay-window__placeholder-icon">🏆</div>
                    <div className="overlay-window__placeholder-text">
                        {activeTab === 'my-achievements' ? 'No achievements unlocked yet!' : 'No achievements available!'}
                    </div>
                    <div className="overlay-window__placeholder-subtext">
                        {activeTab === 'my-achievements' ? 'Start playing to unlock achievements!' : 'Check back later for achievements!'}
                    </div>
                </div>
            ) : (
                <div className="achievements-window__list">
                    {filteredAchievements.map((achievement) => (
                        <div 
                            key={achievement.code} 
                            className={`achievement-card ${!achievement.unlocked ? 'locked' : ''}`}
                        >
                            <div className="achievement-card__icon">
                                {achievement.unlocked ? '🏆' : '🔒'}
                            </div>
                            <div className="achievement-card__info">
                                <div className="achievement-card__title">{achievement.name}</div>
                                <div className="achievement-card__description">
                                    {achievement.description}
                                </div>
                                {achievement.unlocked && achievement.unlockedAt && (
                                    <div className="achievement-card__date">
                                        Unlocked: {new Date(achievement.unlockedAt).toLocaleDateString()}
                                    </div>
                                )}
                                {!achievement.unlocked && (
                                    <div className="achievement-card__locked">Locked</div>
                                )}
                            </div>
                        </div>
                    ))}
                </div>
            )}
      </div>
    </div>
  );
}
