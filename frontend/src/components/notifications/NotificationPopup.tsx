import { useEffect, useState } from 'react';
import type { Notification } from '../../types/notification';
import { getNotificationIcon } from '../../types/notification';
import { useNotifications } from '../../context/NotificationContext';

interface NotificationPopupProps {
  notification: Notification;
  index: number;
}

export function NotificationPopup({ notification, index }: NotificationPopupProps) {
  const [isVisible, setIsVisible] = useState(false);
  const [isExiting, setIsExiting] = useState(false);
  const { dismissNotification } = useNotifications();

  useEffect(() => {
    const showTimer = setTimeout(() => setIsVisible(true), 50);

    const hideTimer = setTimeout(() => {
      setIsExiting(true);
      setTimeout(() => dismissNotification(notification.id), 300);
    }, 4700);

    return () => {
      clearTimeout(showTimer);
      clearTimeout(hideTimer);
    };
  }, [notification.id, dismissNotification]);

  const handleClose = () => {
    setIsExiting(true);
    setTimeout(() => dismissNotification(notification.id), 300);
  };

  const icon = notification.iconUrl ? (
    <img
      src={notification.iconUrl}
      alt=""
      className="notification-popup__icon-image"
    />
  ) : (
    <span className="notification-popup__icon-emoji">
      {getNotificationIcon(notification)}
    </span>
  );

  return (
    <div
      className={`notification-popup ${isVisible ? 'visible' : ''} ${isExiting ? 'exiting' : ''}`}
      style={{ bottom: `${20 + index * 90}px` }}
      onClick={handleClose}
    >
      <div className="notification-popup__icon">{icon}</div>
      <div className="notification-popup__content">
        <div className="notification-popup__title">{notification.title}</div>
        <div className="notification-popup__message">{notification.message}</div>
      </div>
    </div>
  );
}

export function NotificationPopupContainer() {
  const { activeNotifications } = useNotifications();

  return (
    <div className="notification-popup-container">
      {activeNotifications.map((notification, index) => (
        <NotificationPopup
          key={notification.id}
          notification={notification}
          index={index}
        />
      ))}
    </div>
  );
}
