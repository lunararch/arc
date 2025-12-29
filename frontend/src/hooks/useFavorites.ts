import {useMutation, useQuery, useQueryClient} from '@tanstack/react-query';
import type {FavoriteGame} from '../services/favoritesApi';
import {favoritesApi} from '../services/favoritesApi';

export const favoritesQueryKeys = {
    all: ['favorites'] as const,
    list: () => [...favoritesQueryKeys.all, 'list'] as const,
    ids: () => [...favoritesQueryKeys.all, 'ids'] as const,
    profile: (profileId: string) => [...favoritesQueryKeys.all, 'profile', profileId] as const,
};

export function useMyFavorites() {
    return useQuery<FavoriteGame[]>({
        queryKey: favoritesQueryKeys.list(),
        queryFn: favoritesApi.getMyFavorites,
        staleTime: 1000 * 60,
    });
}

export function useMyFavoriteIds() {
    return useQuery({
        queryKey: favoritesQueryKeys.ids(),
        queryFn: async () => {
            const response = await favoritesApi.getMyFavoriteIds();
            return new Set(response.favoriteGameIds);
        },
        staleTime: 1000 * 60,
    });
}

export function useProfileFavorites(profileId: string | null | undefined) {
    return useQuery<FavoriteGame[]>({
        queryKey: favoritesQueryKeys.profile(profileId || ''),
        queryFn: () => favoritesApi.getFavoritesByProfile(profileId!),
        enabled: !!profileId,
        staleTime: 1000 * 60,
    });
}

export function useAddFavorite() {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (gameId: string) => favoritesApi.addFavorite(gameId),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: favoritesQueryKeys.all});
        },
    });
}

export function useRemoveFavorite() {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: (gameId: string) => favoritesApi.removeFavorite(gameId),
        onSuccess: () => {
            queryClient.invalidateQueries({queryKey: favoritesQueryKeys.all});
        },
    });
}

export function useToggleFavorite() {
    const queryClient = useQueryClient();
    const addFavorite = useAddFavorite();
    const removeFavorite = useRemoveFavorite();

    const toggle = async (gameId: string, isFavorite: boolean) => {
        if (isFavorite) {
            await removeFavorite.mutateAsync(gameId);
        } else {
            await addFavorite.mutateAsync(gameId);
        }
        queryClient.invalidateQueries({queryKey: favoritesQueryKeys.all});
    };

    return {
        toggle,
        isLoading: addFavorite.isPending || removeFavorite.isPending,
    };
}
