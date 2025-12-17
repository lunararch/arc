import { createContext, type ReactNode, useContext, useState, useEffect } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import type {
  Notification,
  NotificationType,
  NotificationData,
  NotificationSummary,
  NotificationSettingsLocal,
} from '../types/notification';
import { getCategoryFromType, getNotificationIcon, defaultNotificationSettings } from '../types/notification';
import type { UserSettings, NotificationSettings } from '../types/profile';
import { api } from '../services/api';

interface NotificationContextType {
  activeNotifications: Notification[];
  
  notificationHistory: Notification[];
  
  summary: NotificationSummary;
  
  settings: NotificationSettingsLocal;
  settingsLoading: boolean;
  updateSettings: (settings: Partial<NotificationSettingsLocal>) => void;
  
  showNotification: (
    type: NotificationType,
    title: string,
    message: string,
    data?: NotificationData,
    iconUrl?: string,
    iconEmoji?: string
  ) => void;
  
  dismissNotification: (id: string) => void;
  markAsRead: (id: string) => void;
  markAllAsRead: () => void;
  clearHistory: () => void;
  
  isDropdownOpen: boolean;
  openDropdown: () => void;
  closeDropdown: () => void;
  toggleDropdown: () => void;
}

const NotificationContext = createContext<NotificationContextType | undefined>(undefined);

interface NotificationProviderProps {
  children: ReactNode;
  maxActiveNotifications?: number;
  maxHistoryItems?: number;
  autoHideDelay?: number;
}

function userSettingsToLocal(userSettings: UserSettings | undefined): NotificationSettingsLocal {
  if (!userSettings) {
    return defaultNotificationSettings;
  }
  return {
    enabled: userSettings.notificationsEnabled,
    gameNotifications: userSettings.gameNotifications,
    achievementNotifications: userSettings.achievementNotifications,
    socialNotifications: userSettings.socialNotifications,
    chatNotifications: userSettings.chatNotifications,
    gameStarted: userSettings.notifyGameStarted,
    gameEnded: userSettings.notifyGameEnded,
    yourTurn: userSettings.notifyYourTurn,
    friendRequests: userSettings.notifyFriendRequests,
    friendAccepted: userSettings.notifyFriendAccepted,
  };
}

function localToApiSettings(local: NotificationSettingsLocal): NotificationSettings {
  return {
    enabled: local.enabled,
    gameNotifications: local.gameNotifications,
    achievementNotifications: local.achievementNotifications,
    socialNotifications: local.socialNotifications,
    chatNotifications: local.chatNotifications,
    gameStarted: local.gameStarted,
    gameEnded: local.gameEnded,
    yourTurn: local.yourTurn,
    friendRequests: local.friendRequests,
    friendAccepted: local.friendAccepted,
  };
}

function shouldShowNotification(type: NotificationType, settings: NotificationSettingsLocal): boolean {
  if (!settings.enabled) return false;
  
  const category = getCategoryFromType(type);
  
  switch (category) {
    case 'game':
      if (!settings.gameNotifications) return false;
      break;
    case 'achievement':
      if (!settings.achievementNotifications) return false;
      break;
    case 'social':
      if (!settings.socialNotifications) return false;
      break;
    case 'chat':
      if (!settings.chatNotifications) return false;
      break;
  }
  
  switch (type) {
    case 'GAME_STARTED':
      return settings.gameStarted;
    case 'GAME_ENDED':
      return settings.gameEnded;
    case 'YOUR_TURN':
    case 'OPPONENT_MOVED':
      return settings.yourTurn;
    case 'FRIEND_REQUEST_RECEIVED':
      return settings.friendRequests;
    case 'FRIEND_REQUEST_ACCEPTED':
      return settings.friendAccepted;
    default:
      return true;
  }
}

export function NotificationProvider({
  children,
  maxActiveNotifications = 3,
  maxHistoryItems = 50,
  autoHideDelay = 5000,
}: NotificationProviderProps) {
  const queryClient = useQueryClient();
  const [activeNotifications, setActiveNotifications] = useState<Notification[]>([]);
  const [notificationHistory, setNotificationHistory] = useState<Notification[]>([]);
  const [isDropdownOpen, setIsDropdownOpen] = useState(false);

  const { data: userSettings, isLoading: settingsLoading } = useQuery({
    queryKey: ['userSettings'],
    queryFn: () => api.getUserSettings(),
    staleTime: 1000 * 60 * 5,
    retry: 1,
  });

  const updateSettingsMutation = useMutation({
    mutationFn: (settings: NotificationSettings) => api.updateNotificationSettings(settings),
    onSuccess: (data) => {
      queryClient.setQueryData(['userSettings'], data);
    },
  });

  const settings = userSettingsToLocal(userSettings);

  const summary: NotificationSummary = {
    totalUnread: notificationHistory.filter((n) => !n.read).length,
    unreadByCategory: {
      game: notificationHistory.filter((n) => !n.read && n.category === 'game').length,
      achievement: notificationHistory.filter((n) => !n.read && n.category === 'achievement').length,
      social: notificationHistory.filter((n) => !n.read && n.category === 'social').length,
      chat: notificationHistory.filter((n) => !n.read && n.category === 'chat').length,
    },
  };

  const updateSettings = (newSettings: Partial<NotificationSettingsLocal>) => {
    const merged = { ...settings, ...newSettings };
    const apiSettings = localToApiSettings(merged);
    updateSettingsMutation.mutate(apiSettings);
  };

  const showNotification = (
      type: NotificationType,
      title: string,
      message: string,
      data: NotificationData = {},
      iconUrl?: string,
      iconEmoji?: string
    ) => {
      if (!shouldShowNotification(type, settings)) {
        return;
      }
      
      const category = getCategoryFromType(type);
      const notification: Notification = {
        id: `notification-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`,
        type,
        category,
        title,
        message,
        iconUrl,
        iconEmoji: iconEmoji || getNotificationIcon({ type } as Notification),
        data,
        read: false,
        createdAt: new Date().toISOString(),
      };

      setActiveNotifications((prev) => {
        const updated = [...prev, notification];
        if (updated.length > maxActiveNotifications) {
          return updated.slice(-maxActiveNotifications);
        }
        return updated;
      });

      setNotificationHistory((prev) => {
        const updated = [notification, ...prev];
        if (updated.length > maxHistoryItems) {
          return updated.slice(0, maxHistoryItems);
        }
        return updated;
      });

      setTimeout(() => {
        setActiveNotifications((prev) => prev.filter((n) => n.id !== notification.id));
      }, autoHideDelay);
    };

  const dismissNotification = (id: string) => {
    setActiveNotifications((prev) => prev.filter((n) => n.id !== id));
  };

  const markAsRead = (id: string) => {
    setNotificationHistory((prev) =>
      prev.map((n) => (n.id === id ? { ...n, read: true } : n))
    );
  };

  const markAllAsRead = () => {
    setNotificationHistory((prev) => prev.map((n) => ({ ...n, read: true })));
  };

  const clearHistory = () => {
    setNotificationHistory([]);
  };

  const openDropdown = () => setIsDropdownOpen(true);
  const closeDropdown = () => setIsDropdownOpen(false);
  const toggleDropdown = () => setIsDropdownOpen((prev) => !prev);

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      const target = event.target as HTMLElement;
      if (
        isDropdownOpen &&
        !target.closest('.notification-dropdown') &&
        !target.closest('.notification-bell')
      ) {
        setIsDropdownOpen(false);
      }
    };

    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, [isDropdownOpen]);

  return (
    <NotificationContext.Provider
      value={{
        activeNotifications,
        notificationHistory,
        summary,
        settings,
        settingsLoading,
        updateSettings,
        showNotification,
        dismissNotification,
        markAsRead,
        markAllAsRead,
        clearHistory,
        isDropdownOpen,
        openDropdown,
        closeDropdown,
        toggleDropdown,
      }}
    >
      {children}
    </NotificationContext.Provider>
  );
}

export function useNotifications(): NotificationContextType {
  const context = useContext(NotificationContext);
  if (!context) {
    throw new Error('useNotifications must be used within NotificationProvider');
  }
  return context;
}
