import {useMutation, useQuery, useQueryClient} from '@tanstack/react-query';
import {api} from '../services/api';
import {PROFILE_STALE_TIME} from '../constants';
import type {PrivacySettings} from '../types/profile';

export const useProfile = () => {
  return useQuery({
    queryKey: ['profile'],
      queryFn: async () => {
          try {
              return await api.getProfile();
          } catch (err) {
              console.error('[useProfile] Error fetching profile', err);
              throw err;
          }
      },
    staleTime: PROFILE_STALE_TIME,
  });
};

export const usePublicProfile = (profileId: string | null | undefined) => {
    return useQuery({
        queryKey: ['publicProfile', profileId],
        queryFn: async () => {
            if (!profileId) throw new Error('No profile ID');
            return await api.getProfileById(profileId);
        },
        enabled: !!profileId,
        staleTime: PROFILE_STALE_TIME,
    });
};

export const usePublicProfileByUsername = (username: string | null | undefined) => {
    return useQuery({
        queryKey: ['publicProfileByUsername', username],
        queryFn: async () => {
            if (!username) throw new Error('No username');
            return await api.getProfileByUsername(username);
        },
        enabled: !!username,
        staleTime: PROFILE_STALE_TIME,
    });
};

export const useUpdateProfile = () => {
  const queryClient = useQueryClient();

  return useMutation({
      mutationFn: async (data: { displayName: string; avatarUrl: string; bio: string }) => {
          try {
              return await api.updateProfile(data);
          } catch (err) {
              console.error('[useUpdateProfile] Error updating profile', err);
              throw err;
          }
      },
      onSuccess: async () => {
          await queryClient.invalidateQueries({queryKey: ['profile']});
    },
  });
};

export const usePrivacySettings = () => {
    return useQuery({
        queryKey: ['privacySettings'],
        queryFn: async () => {
            try {
                return await api.getPrivacySettings();
            } catch (err) {
                console.error('[usePrivacySettings] Error fetching privacy settings', err);
                throw err;
            }
        },
        staleTime: PROFILE_STALE_TIME,
    });
};

export const useUpdatePrivacySettings = () => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: async (settings: PrivacySettings) => {
            try {
                return await api.updatePrivacySettings(settings);
            } catch (err) {
                console.error('[useUpdatePrivacySettings] Error updating privacy settings', err);
                throw err;
            }
        },
        onSuccess: async () => {
            await queryClient.invalidateQueries({queryKey: ['privacySettings']});
            await queryClient.invalidateQueries({queryKey: ['profile']});
            await queryClient.invalidateQueries({queryKey: ['userSettings']});
        },
    });
};
