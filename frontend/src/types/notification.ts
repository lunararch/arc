export type NotificationType =
  | 'GAME_STARTED'
  | 'GAME_ENDED'
  | 'YOUR_TURN'
  | 'OPPONENT_MOVED'
  | 'ACHIEVEMENT_UNLOCKED'
  | 'FRIEND_REQUEST_RECEIVED'
  | 'FRIEND_REQUEST_ACCEPTED'
  | 'CHAT_MESSAGE';

export type NotificationCategory = 'game' | 'achievement' | 'social' | 'chat';

export type { NotificationSettings, UserSettings } from './profile';
export { defaultUserSettings } from './profile';

export interface NotificationSettingsLocal {
  enabled: boolean;
  
  gameNotifications: boolean;
  achievementNotifications: boolean;
  socialNotifications: boolean;
  chatNotifications: boolean;
  
  gameStarted: boolean;
  gameEnded: boolean;
  yourTurn: boolean;
  friendRequests: boolean;
  friendAccepted: boolean;
}

export const defaultNotificationSettings: NotificationSettingsLocal = {
  enabled: true,
  gameNotifications: true,
  achievementNotifications: true,
  socialNotifications: true,
  chatNotifications: true,
  gameStarted: true,
  gameEnded: true,
  yourTurn: true,
  friendRequests: true,
  friendAccepted: true,
};

export interface NotificationData {
  gameId?: string;
  gameName?: string;
  lobbyId?: string;
  opponentName?: string;
  winnerId?: string;
  isDraw?: boolean;

  achievementId?: string;
  achievementName?: string;
  achievementIcon?: string;
  points?: number;

  friendId?: string;
  friendUsername?: string;
  friendAvatarUrl?: string;
  friendshipId?: string;

  chatRoomId?: string;
  chatRoomName?: string;
  senderId?: string;
  senderUsername?: string;
  messagePreview?: string;

  actionUrl?: string;
}

export interface Notification {
  id: string;
  type: NotificationType;
  category: NotificationCategory;
  title: string;
  message: string;
  iconUrl?: string;
  iconEmoji?: string;
  data: NotificationData;
  read: boolean;
  createdAt: string;
}

export interface NotificationCreateRequest {
  type: NotificationType;
  category: NotificationCategory;
  title: string;
  message: string;
  iconUrl?: string;
  iconEmoji?: string;
  data?: NotificationData;
}

export interface NotificationSummary {
  totalUnread: number;
  unreadByCategory: Record<NotificationCategory, number>;
}

export function getNotificationIcon(notification: Notification): string {
  if (notification.iconEmoji) return notification.iconEmoji;
  
  switch (notification.type) {
    case 'GAME_STARTED':
      return '🎮';
    case 'GAME_ENDED':
      return '🏁';
    case 'YOUR_TURN':
      return '⏰';
    case 'OPPONENT_MOVED':
      return '♟️';
    case 'ACHIEVEMENT_UNLOCKED':
      return '🏆';
    case 'FRIEND_REQUEST_RECEIVED':
      return '👋';
    case 'FRIEND_REQUEST_ACCEPTED':
      return '🤝';
    case 'CHAT_MESSAGE':
      return '💬';
    default:
      return '🔔';
  }
}

export function getCategoryFromType(type: NotificationType): NotificationCategory {
  switch (type) {
    case 'GAME_STARTED':
    case 'GAME_ENDED':
    case 'YOUR_TURN':
    case 'OPPONENT_MOVED':
      return 'game';
    case 'ACHIEVEMENT_UNLOCKED':
      return 'achievement';
    case 'FRIEND_REQUEST_RECEIVED':
    case 'FRIEND_REQUEST_ACCEPTED':
      return 'social';
    case 'CHAT_MESSAGE':
      return 'chat';
  }
}
