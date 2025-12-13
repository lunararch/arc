import {useMutation, useQuery, useQueryClient} from '@tanstack/react-query';
import {api} from '../services/api';
import {PROFILE_STALE_TIME} from '../constants';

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
