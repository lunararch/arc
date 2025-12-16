import {useQuery} from '@tanstack/react-query';
import {api} from '../services/api';

const STATISTICS_STALE_TIME = 5 * 60 * 1000;

export const useMyStatistics = () => {
    return useQuery({
        queryKey: ['statistics', 'me'],
        queryFn: async () => {
            try {
                return await api.getMyStatistics();
            } catch (err) {
                console.error('[useMyStatistics] Error fetching statistics', err);
                throw err;
            }
        },
        staleTime: STATISTICS_STALE_TIME,
    });
};

export const useProfileStatistics = (profileId: string | null | undefined) => {
    return useQuery({
        queryKey: ['statistics', 'profile', profileId],
        queryFn: async () => {
            if (!profileId) throw new Error('Profile ID is required');
            try {
                return await api.getProfileStatistics(profileId);
            } catch (err) {
                console.error('[useProfileStatistics] Error fetching statistics', err);
                throw err;
            }
        },
        enabled: !!profileId,
        staleTime: STATISTICS_STALE_TIME,
    });
};

export const useMyAchievementsByGame = () => {
    return useQuery({
        queryKey: ['achievements', 'byGame', 'me'],
        queryFn: async () => {
            try {
                return await api.getMyAchievementsByGame();
            } catch (err) {
                console.error('[useMyAchievementsByGame] Error fetching achievements', err);
                throw err;
            }
        },
        staleTime: STATISTICS_STALE_TIME,
    });
};

export const useProfileAchievementsByGame = (profileId: string | null | undefined) => {
    return useQuery({
        queryKey: ['achievements', 'byGame', 'profile', profileId],
        queryFn: async () => {
            if (!profileId) throw new Error('Profile ID is required');
            try {
                return await api.getProfileAchievementsByGame(profileId);
            } catch (err) {
                console.error('[useProfileAchievementsByGame] Error fetching achievements', err);
                throw err;
            }
        },
        enabled: !!profileId,
        staleTime: STATISTICS_STALE_TIME,
    });
};

export const useAllMyAchievements = () => {
    return useQuery({
        queryKey: ['achievements', 'all', 'me'],
        queryFn: async () => {
            try {
                return await api.getAllMyAchievements();
            } catch (err) {
                console.error('[useAllMyAchievements] Error fetching achievements', err);
                throw err;
            }
        },
        staleTime: STATISTICS_STALE_TIME,
    });
};

export const useAllProfileAchievements = (profileId: string | undefined) => {
    return useQuery({
        queryKey: ['achievements', 'all', 'profile', profileId],
        queryFn: async () => {
            if (!profileId) throw new Error('Profile ID is required');
            try {
                return await api.getAllProfileAchievements(profileId);
            } catch (err) {
                console.error('[useAllProfileAchievements] Error fetching achievements', err);
                throw err;
            }
        },
        enabled: !!profileId,
        staleTime: STATISTICS_STALE_TIME,
    });
};
