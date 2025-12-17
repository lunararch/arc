import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { api } from '../services/api';
import type { UserSettings, NotificationSettings } from '../types/profile';

export const useUserSettings = () => {
    return useQuery({
        queryKey: ['userSettings'],
        queryFn: async () => {
            try {
                return await api.getUserSettings();
            } catch (err) {
                console.error('[useUserSettings] Error fetching user settings', err);
                throw err;
            }
        },
        staleTime: 1000 * 60 * 5,
        retry: 1,
    });
};

export const useUpdateUserSettings = () => {
    const queryClient = useQueryClient();
    
    return useMutation({
        mutationFn: async (settings: Partial<UserSettings>) => {
            try {
                return await api.updateUserSettings(settings);
            } catch (err) {
                console.error('[useUpdateUserSettings] Error updating user settings', err);
                throw err;
            }
        },
        onSuccess: (data) => {
            queryClient.setQueryData(['userSettings'], data);
            queryClient.invalidateQueries({ queryKey: ['privacySettings'] });
        },
    });
};

export const useUpdateNotificationSettings = () => {
    const queryClient = useQueryClient();
    
    return useMutation({
        mutationFn: async (settings: NotificationSettings) => {
            try {
                return await api.updateNotificationSettings(settings);
            } catch (err) {
                console.error('[useUpdateNotificationSettings] Error updating notification settings', err);
                throw err;
            }
        },
        onSuccess: (data) => {
            queryClient.setQueryData(['userSettings'], data);
        },
    });
};
