export { useLobbies, useLobby } from './useLobbyQueries';

export {
  useCreateLobby,
  useJoinLobby,
  useLeaveLobby,
  useSetReady,
  useStartGame,
  useDeleteLobby,
} from './useLobbyMutations';

export { useAutoStartCheck, useStopPollingOnGameStart, useGameRedirect } from './useLobbyEffects';

export {
  useCurrentUserId,
  useIsHost,
  useIsParticipant,
  useIsReady,
} from './useLobbyUser';

export {
    useProfile,
    useUpdateProfile,
    usePublicProfile,
    usePublicProfileByUsername,
    usePrivacySettings,
    useUpdatePrivacySettings
} from './useProfile';

export {
    useUserSettings,
    useUpdateUserSettings,
    useUpdateNotificationSettings
} from './useSettings';

export { useDebounce } from './useDebounce';
export { useGameFilters } from './useGameFilters';
export type { GameFilters, GameFiltersActions } from './useGameFilters';
export { useGameCatalog } from './useGameCatalog';
export type { GameCatalogState, GameCatalogActions } from './useGameCatalog';

export {
  useChatRooms,
  useChatRoom,
  useChatMessages,
  useCreateDirectChat,
  useCreateGroupChat,
  useCreateGameChat,
  useSendMessage,
  useAddParticipant,
} from './useChat';

export {
    useFriends,
    usePendingRequests,
    useSentRequests,
    useSendFriendRequest,
    useSendFriendRequestByUsername,
    useAcceptFriendRequest,
    useDeclineFriendRequest,
    useCancelFriendRequest,
    useRemoveFriend,
    useBlockUser,
    useUnblockUser,
    useFriendshipStatus,
    useAreFriends,
} from './useFriends';

export {
    useMyStatistics,
    useProfileStatistics,
    useMyAchievementsByGame,
    useProfileAchievementsByGame,
    useAllMyAchievements,
    useAllProfileAchievements,
} from './useStatistics';

export {
    useShopGames,
    useLibrary,
    useOwnership,
    usePurchaseHistory,
    useCreateCheckout,
    useVerifySession,
    shopQueryKeys,
} from './useShop';

export {
    useStoreItems,
    useStoreItemsByCategory,
    useStoreItem,
    useStoreCategories,
    useWallet,
    useBalance,
    usePurchaseItem,
    useStorePurchaseHistory,
    useOwnedItems,
    useCustomization,
    useProfileCustomization,
    useEquipItem,
    useUnequipItem,
    useTransactions,
    achievementStoreQueryKeys,
} from './useAchievementStore';

export {
    useFriendNotifications,
    useNotifyFriendRequestAccepted,
    useGameNotifications,
    useChatNotifications,
} from './useNotifications';

export {
    useMyFavorites,
    useMyFavoriteIds,
    useProfileFavorites,
    useAddFavorite,
    useRemoveFavorite,
    useToggleFavorite,
    favoritesQueryKeys,
} from './useFavorites';

export {
    useMyPendingInvites,
    usePendingInviteCount,
    useLobbyInvites,
    useSendInvite,
    useAcceptInvite,
    useDeclineInvite,
    useCancelInvite,
} from './useLobbyInvites';
