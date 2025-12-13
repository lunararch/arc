import {useOverlay} from '../../context/OverlayContext';
import {OverlayWindow} from './OverlayWindow';
import {ChatWindowContent, FriendsWindowContent, GameInfoWindowContent} from './WindowContents';
import {AchievementsWindowContent} from './AchievementsWindowContent';
import {AchievementToast} from './AchievementToast';

interface ToolbarButton {
  id: string;
  icon: string;
  label: string;
  windowId?: string;
  action?: () => void;
}

export function Overlay() {
  const {
    isOverlayVisible,
    closeOverlay,
    currentTime,
    windows,
    toggleWindow,
    windowOrder,
    achievementNotifications,
    removeAchievementNotification,
  } = useOverlay();

  const formatTime = (date: Date) => {
    return date.toLocaleTimeString('en-US', {
      hour: '2-digit',
      minute: '2-digit',
      hour12: false,
    });
  };

  const formatDate = (date: Date) => {
    return date.toLocaleDateString('en-US', {
      weekday: 'short',
      month: 'long',
      day: 'numeric',
      year: 'numeric',
    });
  };

  const toolbarButtons: ToolbarButton[] = [
    { id: 'info', icon: 'ℹ️', label: 'Game Info', windowId: 'gameInfo' },
    { id: 'achievements', icon: '🏆', label: 'Achievements', windowId: 'achievements' },
    { id: 'friends', icon: '👥', label: 'Friends', windowId: 'friends' },
    { id: 'chat', icon: '💬', label: 'Chat', windowId: 'chat' },
  ];

  const handleToolbarClick = (button: ToolbarButton) => {
    if (button.windowId) {
      toggleWindow(button.windowId);
    } else if (button.action) {
      button.action();
    }
  };

  const getWindowZIndex = (windowId: string) => {
    const index = windowOrder.indexOf(windowId);
    return 10001 + index;
  };

  return (
    <div className={`overlay ${isOverlayVisible ? 'visible' : ''}`}>
        {achievementNotifications.map((notification, index) => (
            <div key={notification.id} style={{top: `${80 + index * 120}px`}}>
                <AchievementToast
                    achievementId={notification.achievementId}
                    achievementName={notification.achievementName}
                    description={notification.description}
                    points={notification.points}
                    onClose={() => removeAchievementNotification(notification.id)}
                />
            </div>
        ))}
      <div className="overlay__top-bar">
        <div className="overlay__clock">
          <span className="overlay__clock-time">{formatTime(currentTime)}</span>
          <span className="overlay__clock-separator">•</span>
          <span className="overlay__clock-date">{formatDate(currentTime)}</span>
          <span className="overlay__clock-separator">•</span>
          <span className="overlay__clock-session">0 minutes - this session</span>
        </div>
        <button className="overlay__close-btn" onClick={closeOverlay}>
          Back to Game
          <span className="overlay__close-btn-hint">(Shift+Tab)</span>
        </button>
      </div>

      <div className="overlay__toolbar">
        {toolbarButtons.map((button) => (
          <button
            key={button.id}
            className={`overlay__toolbar-btn ${button.windowId && windows[button.windowId]?.isOpen ? 'active' : ''}`}
            onClick={() => handleToolbarClick(button)}
            title={button.label}
          >
            <span className="overlay__toolbar-btn-icon">{button.icon}</span>
            <span className="overlay__toolbar-btn-label">{button.label}</span>
          </button>
        ))}
      </div>

      <OverlayWindow windowId="chat" title="Chat" icon="💬" zIndex={getWindowZIndex('chat')}>
        <ChatWindowContent />
      </OverlayWindow>

      <OverlayWindow windowId="friends" title="Friends" icon="👥" zIndex={getWindowZIndex('friends')}>
        <FriendsWindowContent />
      </OverlayWindow>

      <OverlayWindow windowId="gameInfo" title="Game Info" icon="🎮" zIndex={getWindowZIndex('gameInfo')}>
        <GameInfoWindowContent />
      </OverlayWindow>

      <OverlayWindow windowId="achievements" title="Achievements" icon="🏆" zIndex={getWindowZIndex('achievements')}>
        <AchievementsWindowContent />
      </OverlayWindow>
    </div>
  );
}
