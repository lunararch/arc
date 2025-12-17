import type { Notification, NotificationCategory } from '../../types/notification';
import { getNotificationIcon } from '../../types/notification';
import { useNotifications } from '../../context/NotificationContext';

interface NotificationItemProps {
  notification: Notification;
  onClick?: () => void;
}

function NotificationItem({ notification, onClick }: NotificationItemProps) {
  const { markAsRead } = useNotifications();

  const handleClick = () => {
    if (!notification.read) {
      markAsRead(notification.id);
    }
    onClick?.();
  };

  const getTimeAgo = () => {
    const date = new Date(notification.createdAt);
    const now = new Date();
    const diffMs = now.getTime() - date.getTime();
    const diffMins = Math.floor(diffMs / 60000);
    const diffHours = Math.floor(diffMs / 3600000);
    const diffDays = Math.floor(diffMs / 86400000);

    if (diffMins < 1) return 'Just now';
    if (diffMins < 60) return `${diffMins}m ago`;
    if (diffHours < 24) return `${diffHours}h ago`;
    if (diffDays < 7) return `${diffDays}d ago`;
    return date.toLocaleDateString();
  };

  const timeAgo = getTimeAgo();

  const icon = notification.iconUrl ? (
    <img
      src={notification.iconUrl}
      alt=""
      className="notification-item__icon-image"
    />
  ) : (
    <span className="notification-item__icon-emoji">
      {getNotificationIcon(notification)}
    </span>
  );

  return (
    <div
      className={`notification-item ${!notification.read ? 'unread' : ''}`}
      onClick={handleClick}
    >
      <div className="notification-item__icon">{icon}</div>
      <div className="notification-item__content">
        <div className="notification-item__title">{notification.title}</div>
        <div className="notification-item__message">{notification.message}</div>
        <div className="notification-item__time">{timeAgo}</div>
      </div>
      {!notification.read && <div className="notification-item__unread-dot" />}
    </div>
  );
}

interface CategorySummaryProps {
  category: NotificationCategory;
  count: number;
  icon: string;
  label: string;
}

function CategorySummary({ count, icon, label }: CategorySummaryProps) {
  if (count === 0) return null;

  return (
    <div className="notification-category-summary">
      <span className="notification-category-summary__icon">{icon}</span>
      <span className="notification-category-summary__count">{count}</span>
      <span className="notification-category-summary__label">{label}</span>
    </div>
  );
}

export function NotificationDropdown() {
  const {
    notificationHistory,
    summary,
    isDropdownOpen,
    closeDropdown,
    markAllAsRead,
    clearHistory,
  } = useNotifications();

  if (!isDropdownOpen) return null;

  const categoryLabels: Record<NotificationCategory, { icon: string; label: string }> = {
    game: { icon: '🎮', label: 'Game Events' },
    achievement: { icon: '🏆', label: 'Achievements' },
    social: { icon: '👥', label: 'Friend Requests' },
    chat: { icon: '💬', label: 'Messages' },
  };

  return (
    <div className="notification-dropdown">
      <div className="notification-dropdown__header">
        <span className="notification-dropdown__title">Notifications</span>
        {summary.totalUnread > 0 && (
          <button
            className="notification-dropdown__view-all"
            onClick={markAllAsRead}
          >
            Mark All Read
          </button>
        )}
      </div>

      {summary.totalUnread > 0 && (
        <div className="notification-dropdown__summary">
          {(Object.keys(summary.unreadByCategory) as NotificationCategory[]).map(
            (category) =>
              summary.unreadByCategory[category] > 0 && (
                <CategorySummary
                  key={category}
                  category={category}
                  count={summary.unreadByCategory[category]}
                  icon={categoryLabels[category].icon}
                  label={categoryLabels[category].label}
                />
              )
          )}
        </div>
      )}

      <div className="notification-dropdown__list">
        {notificationHistory.length === 0 ? (
          <div className="notification-dropdown__empty">
            <span className="notification-dropdown__empty-icon">🔔</span>
            <span className="notification-dropdown__empty-text">
              No notifications yet
            </span>
          </div>
        ) : (
          notificationHistory.map((notification) => (
            <NotificationItem
              key={notification.id}
              notification={notification}
              onClick={closeDropdown}
            />
          ))
        )}
      </div>

      {notificationHistory.length > 0 && (
        <div className="notification-dropdown__footer">
          <button
            className="notification-dropdown__clear-btn"
            onClick={clearHistory}
          >
            Clear All
          </button>
        </div>
      )}
    </div>
  );
}

interface NotificationBellProps {
  className?: string;
}

export function NotificationBell({ className = '' }: NotificationBellProps) {
  const { summary, toggleDropdown } = useNotifications();

  return (
    <button
      className={`notification-bell ${className}`}
      onClick={toggleDropdown}
      aria-label="Notifications"
    >
      <svg
        className="notification-bell__icon"
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        strokeWidth="2"
        strokeLinecap="round"
        strokeLinejoin="round"
      >
        <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9" />
        <path d="M13.73 21a2 2 0 0 1-3.46 0" />
      </svg>
      {summary.totalUnread > 0 && (
        <span className="notification-bell__badge">
          {summary.totalUnread > 99 ? '99+' : summary.totalUnread}
        </span>
      )}
    </button>
  );
}
