import {useEffect, useRef} from 'react';
import {useQuery} from '@tanstack/react-query';
import {useNotifications} from '../context/NotificationContext';
import {friendsApi} from '../services/friendsApi';
import {NOTIFICATION_POLL_INTERVAL} from "../constants";

export function useFriendNotifications() {
  const { showNotification } = useNotifications();
  const previousPendingRequestsRef = useRef<Set<string>>(new Set());
  const previousFriendsRef = useRef<Set<string>>(new Set());
  const previousSentRequestsRef = useRef<Set<string>>(new Set());
  const isFirstLoadPendingRef = useRef(true);
  const isFirstLoadFriendsRef = useRef(true);
  const isFirstLoadSentRef = useRef(true);

  const { data: pendingRequests } = useQuery({
    queryKey: ['friendRequests', 'pending'],
    queryFn: () => friendsApi.getPendingRequests(),
    refetchInterval: NOTIFICATION_POLL_INTERVAL,
    staleTime: 5000,
  });

  const { data: sentRequests } = useQuery({
    queryKey: ['friendRequests', 'sent'],
    queryFn: () => friendsApi.getSentRequests(),
    refetchInterval: NOTIFICATION_POLL_INTERVAL,
    staleTime: 5000,
  });

  const { data: friends } = useQuery({
    queryKey: ['friends'],
    queryFn: () => friendsApi.getFriends(),
    refetchInterval: NOTIFICATION_POLL_INTERVAL,
    staleTime: 5000,
  });

  useEffect(() => {
    if (!sentRequests) return;

    if (isFirstLoadSentRef.current) {
      previousSentRequestsRef.current = new Set(sentRequests.map((r) => r.friendshipId));
      isFirstLoadSentRef.current = false;
      return;
    }

    sentRequests.forEach((r) => previousSentRequestsRef.current.add(r.friendshipId));
  }, [sentRequests]);

  useEffect(() => {
    if (!pendingRequests) return;

    const currentIds = new Set(pendingRequests.map((r) => r.friendshipId));

    if (isFirstLoadPendingRef.current) {
      previousPendingRequestsRef.current = currentIds;
      isFirstLoadPendingRef.current = false;
      return;
    }

    pendingRequests.forEach((request) => {
      if (!previousPendingRequestsRef.current.has(request.friendshipId)) {
        showNotification(
          'FRIEND_REQUEST_RECEIVED',
          'Friend Request',
          `${request.requester.displayName || request.requester.username} wants to be your friend!`,
          {
            friendId: request.requester.keycloakId,
            friendUsername: request.requester.username,
            friendAvatarUrl: request.requester.avatarUrl || undefined,
            friendshipId: request.friendshipId,
          }
        );
      }
    });

    previousPendingRequestsRef.current = currentIds;
  }, [pendingRequests, showNotification]);

  useEffect(() => {
    if (!friends) return;

    const currentFriendIds = new Set(friends.map((f) => f.friendshipId));

    if (isFirstLoadFriendsRef.current) {
      previousFriendsRef.current = currentFriendIds;
      isFirstLoadFriendsRef.current = false;
      return;
    }

    friends.forEach((friend) => {
      if (!previousFriendsRef.current.has(friend.friendshipId)) {
        const wasSentByUs = previousSentRequestsRef.current.has(friend.friendshipId);
        if (wasSentByUs) {
          showNotification(
            'FRIEND_REQUEST_ACCEPTED',
            'Friend Request Accepted!',
            `${friend.friend.displayName || friend.friend.username} accepted your friend request!`,
            {
              friendId: friend.friend.keycloakId,
              friendUsername: friend.friend.username,
              friendAvatarUrl: friend.friend.avatarUrl || undefined,
              friendshipId: friend.friendshipId,
            }
          );
        }
      }
    });

    previousFriendsRef.current = currentFriendIds;
  }, [friends, showNotification]);
}

export function useNotifyFriendRequestAccepted() {
  const { showNotification } = useNotifications();

  return (friendUsername: string, friendAvatarUrl?: string) => {
    showNotification(
      'FRIEND_REQUEST_ACCEPTED',
      'Friend Added!',
      `You are now friends with ${friendUsername}`,
      {
        friendUsername,
        friendAvatarUrl,
      }
    );
  };
}

export function useGameNotifications() {
  const { showNotification } = useNotifications();

  const notifyGameStarted = (gameName: string, lobbyId: string) => {
    showNotification(
      'GAME_STARTED',
      'Game Started!',
      `${gameName} is starting now`,
      { gameName, lobbyId }
    );
  };

  const notifyYourTurn = (gameName: string, opponentName?: string) => {
    const message = opponentName
      ? `${opponentName} made their move. Your turn!`
      : `It's your turn in ${gameName}`;
    showNotification('YOUR_TURN', 'Your Turn!', message, { gameName, opponentName });
  };

  const notifyOpponentMoved = (gameName: string, opponentName: string) => {
    showNotification(
      'OPPONENT_MOVED',
      'Opponent Moved',
      `${opponentName} made a move in ${gameName}`,
      { gameName, opponentName }
    );
  };

  const notifyGameEnded = (
    gameName: string,
    isWinner: boolean,
    isDraw: boolean,
    opponentName?: string
  ) => {
    let title: string;
    let message: string;

    if (isDraw) {
      title = 'Game Draw!';
      message = `Your game of ${gameName} ended in a draw`;
    } else if (isWinner) {
      title = 'Victory!';
      message = opponentName
        ? `You defeated ${opponentName} in ${gameName}!`
        : `You won the game of ${gameName}!`;
    } else {
      title = 'Game Over';
      message = opponentName
        ? `${opponentName} won the game of ${gameName}`
        : `You lost the game of ${gameName}`;
    }

    showNotification('GAME_ENDED', title, message, {
      gameName,
      isDraw,
      opponentName,
    });
  };

  const notifyAchievementUnlocked = (
    achievementName: string,
    achievementId: string,
    points?: number,
    iconUrl?: string
  ) => {
    showNotification(
      'ACHIEVEMENT_UNLOCKED',
      'Achievement Unlocked!',
      achievementName,
      { achievementId, achievementName, points },
      iconUrl
    );
  };

  return {
    notifyGameStarted,
    notifyYourTurn,
    notifyOpponentMoved,
    notifyGameEnded,
    notifyAchievementUnlocked,
  };
}

export function useChatNotifications() {
  const { showNotification } = useNotifications();

  const notifyChatMessage = (
    senderUsername: string,
    messagePreview: string,
    chatRoomId: string,
    chatRoomName?: string,
    senderAvatarUrl?: string
  ) => {
    showNotification(
      'CHAT_MESSAGE',
      chatRoomName || senderUsername,
      messagePreview.length > 50
        ? `${messagePreview.substring(0, 50)}...`
        : messagePreview,
      {
        chatRoomId,
        chatRoomName,
        senderUsername,
        messagePreview,
      },
      senderAvatarUrl
    );
  };

  return { notifyChatMessage };
}
