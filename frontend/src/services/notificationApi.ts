import { apiCall } from './api';
import type { Notification, NotificationSummary } from '../types/notification';

export interface NotificationPage {
  content: Notification[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
}

export const notificationApi = {
  getNotifications: (page = 0, size = 20) => {
    return apiCall<NotificationPage>(`/notifications?page=${page}&size=${size}`);
  },

  getUnreadNotifications: () => {
    return apiCall<Notification[]>('/notifications/unread');
  },

  getNotificationSummary: () => {
    return apiCall<NotificationSummary>('/notifications/summary');
  },

  markAsRead: (notificationId: string) => {
    return apiCall<void>(`/notifications/${notificationId}/read`, {
      method: 'POST',
    });
  },

  markAllAsRead: () => {
    return apiCall<void>('/notifications/read-all', {
      method: 'POST',
    });
  },

  deleteNotification: (notificationId: string) => {
    return apiCall<void>(`/notifications/${notificationId}`, {
      method: 'DELETE',
    });
  },

  clearAllNotifications: () => {
    return apiCall<void>('/notifications/clear', {
      method: 'DELETE',
    });
  },
};
