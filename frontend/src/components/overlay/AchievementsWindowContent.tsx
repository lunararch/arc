import { useState } from 'react';

export function AchievementsWindowContent() {
  const [activeTab, setActiveTab] = useState<'in-progress' | 'my-achievements' | 'global'>('my-achievements');
  
  const earnedCount = 17;
  const totalCount = 50;
  const progressPercent = Math.round((earnedCount / totalCount) * 100);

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
          {earnedCount} OF {totalCount} ACHIEVEMENTS EARNED ({progressPercent}%)
        </span>
      </div>
      
      <div className="achievements-window__tabs">
        <button
          className={`achievements-window__tab ${activeTab === 'in-progress' ? 'active' : ''}`}
          onClick={() => setActiveTab('in-progress')}
        >
          IN PROGRESS
        </button>
        <button
          className={`achievements-window__tab ${activeTab === 'my-achievements' ? 'active' : ''}`}
          onClick={() => setActiveTab('my-achievements')}
        >
          MY ACHIEVEMENTS
        </button>
        <button
          className={`achievements-window__tab ${activeTab === 'global' ? 'active' : ''}`}
          onClick={() => setActiveTab('global')}
        >
          GLOBAL ACHIEVEMENTS
        </button>
      </div>
      
      <div className="overlay-window__placeholder">
        <div className="overlay-window__placeholder-icon">🏆</div>
        <div className="overlay-window__placeholder-text">Achievements</div>
        <div className="overlay-window__placeholder-subtext">
          Achievement tracking will be implemented later.
          <br />
          Earn achievements and track your progress across games!
        </div>
      </div>
    </div>
  );
};
