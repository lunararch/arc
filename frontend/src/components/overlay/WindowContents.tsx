import {useState} from 'react';
import {useChat} from '../../context/ChatContext';
import {
    useAcceptFriendRequest,
    useChatRooms,
    useDeclineFriendRequest,
    useFriends,
    usePendingRequests,
    useRemoveFriend,
    useSendFriendRequestByUsername
} from '../../hooks';
import {ChatRoomList, ChatRoomView} from '../chat';
import {useAuth} from '../../context/AuthContext';
import type {ChatRoom} from '../../types/chat';
import {ChatRoomType} from '../../types/chat';
import {useLeaveChatRoom, useUserProfile} from "../../hooks/useChat.ts";
import type {FriendRequest, FriendWithProfile} from '../../types/friends';
import {UserProfilePopup} from '../common/UserProfilePopup';

export function ChatWindowContent() {
  const { activeChatRoom, setActiveChatRoom, gameChatRoom, isLoadingGameChat, unreadCounts } = useChat();
  const { data: chatRooms, isLoading: isLoadingRooms } = useChatRooms();
  const leaveChatRoom = useLeaveChatRoom();
  const [showRoomList, setShowRoomList] = useState(false);
    const [popupAnchor, setPopupAnchor] = useState<HTMLElement | null>(null);
    const [popupProfileId, setPopupProfileId] = useState<string | null>(null);
  const { user } = useAuth();

  const otherParticipantId = activeChatRoom && user
    ? activeChatRoom.participantIds.find((id) => id !== user.id)
    : undefined;

  const { data: otherProfile } = useUserProfile(otherParticipantId);

  const handleSelectRoom = (room: ChatRoom) => {
    setActiveChatRoom(room);
    setShowRoomList(false);
  };

  const handleBackToList = () => {
    setShowRoomList(true);
  };

  const handleDeleteRoom = async (room: ChatRoom) => {
    if (window.confirm(`Remove "${room.name}" from your chats?`)) {
      try {
        await leaveChatRoom.mutateAsync(room.id);
        if (activeChatRoom?.id === room.id) {
          setActiveChatRoom(null);
        }
      } catch (error) {
        console.error('Failed to leave chat room:', error);
      }
    }
  };

    const handleClosePopup = () => {
        setPopupAnchor(null);
        setPopupProfileId(null);
    };

    const handleViewProfile = (profileId: string) => {
        window.dispatchEvent(new CustomEvent('viewProfile', {detail: profileId}));
    };

  if (activeChatRoom && !showRoomList) {
    return (
        <>
      <div className="overlay-chat">
        <div className="overlay-chat__header">
          <button 
            className="overlay-chat__back-btn"
            onClick={handleBackToList}
            title="Back to chat list"
          >
            ←
          </button>
          {activeChatRoom.type !== ChatRoomType.GAME ? (
            <div className="overlay-chat__header-info">
                <div
                    className="overlay-chat__header-avatar"
                    onClick={(e) => {
                        if (otherParticipantId) {
                            setPopupAnchor(e.currentTarget);
                            setPopupProfileId(otherParticipantId);
                        }
                    }}
                    style={{cursor: otherParticipantId ? 'pointer' : 'default'}}
                    title={otherParticipantId ? 'View profile' : ''}
                >
                {otherProfile?.avatarUrl ? (
                    <img
                        src={otherProfile.avatarUrl}
                        alt={otherProfile.displayName || otherProfile.username}
                        style={{width: 40, height: 40, objectFit: 'cover', borderRadius: 8}}
                    />
                ) : (
                  <div className="overlay-chat__header-avatar-placeholder">
                    {activeChatRoom.name?.charAt(0)?.toUpperCase()}
                  </div>
                )}
              </div>
              <div className="overlay-chat__header-meta">
                <span className="overlay-chat__room-name">{activeChatRoom.name}</span>
                {otherProfile?.displayName && (
                  <span className="overlay-chat__room-subname">{otherProfile.displayName}</span>
                )}
              </div>
            </div>
          ) : (
            <span className="overlay-chat__room-name">{activeChatRoom.name}</span>
          )}
        </div>
        <ChatRoomView room={activeChatRoom} compact />
      </div>
            {popupProfileId && (
                <div style={{position: 'relative', zIndex: 20000}}>
                    <UserProfilePopup
                        profileId={popupProfileId}
                        anchorEl={popupAnchor}
                        onClose={handleClosePopup}
                        onViewProfile={handleViewProfile}
                    />
                </div>
            )}
        </>
    );
  }

  const allRooms = chatRooms || [];
  
  const roomsToShow = gameChatRoom && !allRooms.find(r => r.id === gameChatRoom.id)
    ? [gameChatRoom, ...allRooms]
    : allRooms;

  if (isLoadingRooms || isLoadingGameChat) {
    return (
      <div className="overlay-window__placeholder">
        <div className="overlay-window__placeholder-icon">💬</div>
        <div className="overlay-window__placeholder-text">Loading chats...</div>
      </div>
    );
  }

  if (roomsToShow.length === 0) {
    return (
      <div className="overlay-window__placeholder">
        <div className="overlay-window__placeholder-icon">💬</div>
        <div className="overlay-window__placeholder-text">No chats yet</div>
        <div className="overlay-window__placeholder-subtext">
          Join a game or start a conversation to chat!
        </div>
      </div>
    );
  }

  return (
    <div className="overlay-chat">
      <ChatRoomList
        rooms={roomsToShow}
        activeRoomId={activeChatRoom?.id}
        unreadCounts={unreadCounts}
        onSelectRoom={handleSelectRoom}
        onDeleteRoom={handleDeleteRoom}
      />
    </div>
  );
}

export function FriendsWindowContent() {
    const [activeTab, setActiveTab] = useState<'friends' | 'requests' | 'add'>('friends');
    const [username, setUsername] = useState('');
    const [error, setError] = useState<string | null>(null);

    const {data: friends = [], isLoading: loadingFriends} = useFriends();
    const {data: pendingRequests = [], isLoading: loadingPending} = usePendingRequests();

    const sendRequest = useSendFriendRequestByUsername();
    const acceptRequest = useAcceptFriendRequest();
    const declineRequest = useDeclineFriendRequest();
    const removeFriend = useRemoveFriend();

    const handleSendRequest = async (e: React.FormEvent) => {
        e.preventDefault();
        if (!username.trim()) return;

        setError(null);
        try {
            await sendRequest.mutateAsync(username.trim());
            setUsername('');
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Failed to send request');
        }
    };

    const handleAccept = async (friendshipId: string) => {
        try {
            await acceptRequest.mutateAsync(friendshipId);
        } catch (err) {
            console.error('Failed to accept:', err);
        }
    };

    const handleDecline = async (friendshipId: string) => {
        try {
            await declineRequest.mutateAsync(friendshipId);
        } catch (err) {
            console.error('Failed to decline:', err);
        }
    };

    const handleRemove = async (friendshipId: string) => {
        try {
            await removeFriend.mutateAsync(friendshipId);
        } catch (err) {
            console.error('Failed to remove:', err);
        }
    };

    const renderAvatar = (avatarUrl: string | null, name: string) => {
        if (avatarUrl) {
            return (
                <img
                    className="overlay-friend-avatar-img"
                    src={avatarUrl}
                    alt={name}
                    style={{width: 36, height: 36, objectFit: 'cover', borderRadius: 8}}
                />
            );
        }
        return (
            <div className="overlay-friend-avatar">
                {name.charAt(0).toUpperCase()}
            </div>
        );
    };

    const renderFriendsList = () => {
        if (loadingFriends) {
            return <div className="overlay-friends-loading">Loading...</div>;
        }

        if (friends.length === 0) {
            return (
                <div className="overlay-friends-empty">
                    <span>No friends yet</span>
                </div>
            );
        }

        return (
            <div className="overlay-friends-list">
                {friends.map((friend: FriendWithProfile) => (
                    <div key={friend.friendshipId} className="overlay-friend-item">
                        {renderAvatar(friend.friend.avatarUrl, friend.friend.displayName || friend.friend.username)}
                        <div className="overlay-friend-info">
                            <span
                                className="overlay-friend-name">{friend.friend.displayName || friend.friend.username}</span>
                            <span className="overlay-friend-username">@{friend.friend.username}</span>
                        </div>
                        <button
                            className="overlay-friend-action-btn remove"
                            onClick={() => handleRemove(friend.friendshipId)}
                            title="Remove friend"
                        >
                            ✕
                        </button>
                    </div>
                ))}
            </div>
        );
    };

    const renderRequests = () => {
        if (loadingPending) {
            return <div className="overlay-friends-loading">Loading...</div>;
        }

        if (pendingRequests.length === 0) {
            return (
                <div className="overlay-friends-empty">
                    <span>No pending requests</span>
                </div>
            );
        }

        return (
            <div className="overlay-friends-list">
                {pendingRequests.map((request: FriendRequest) => (
                    <div key={request.friendshipId} className="overlay-friend-item">
                        {renderAvatar(request.requester.avatarUrl, request.requester.displayName || request.requester.username)}
                        <div className="overlay-friend-info">
                            <span
                                className="overlay-friend-name">{request.requester.displayName || request.requester.username}</span>
                            <span className="overlay-friend-username">@{request.requester.username}</span>
                        </div>
                        <div className="overlay-friend-actions">
                            <button
                                className="overlay-friend-action-btn accept"
                                onClick={() => handleAccept(request.friendshipId)}
                                title="Accept"
                            >
                                ✓
                            </button>
                            <button
                                className="overlay-friend-action-btn decline"
                                onClick={() => handleDecline(request.friendshipId)}
                                title="Decline"
                            >
                                ✕
                            </button>
                        </div>
                    </div>
                ))}
            </div>
        );
    };

    const renderAddFriend = () => {
        return (
            <div className="overlay-add-friend">
                <form onSubmit={handleSendRequest} className="overlay-add-friend-form">
                    <input
                        type="text"
                        className="overlay-add-friend-input"
                        placeholder="Enter username..."
                        value={username}
                        onChange={(e) => setUsername(e.target.value)}
                    />
                    <button
                        type="submit"
                        className="overlay-add-friend-btn"
                        disabled={sendRequest.isPending || !username.trim()}
                    >
                        {sendRequest.isPending ? '...' : 'Add'}
                    </button>
                </form>
                {error && <div className="overlay-add-friend-error">{error}</div>}
            </div>
        );
    };

    return (
        <div className="overlay-friends">
            <div className="overlay-friends-tabs">
                <button
                    className={`overlay-friends-tab ${activeTab === 'friends' ? 'active' : ''}`}
                    onClick={() => setActiveTab('friends')}
                >
                    Friends {friends.length > 0 && <span className="overlay-friends-badge">{friends.length}</span>}
                </button>
                <button
                    className={`overlay-friends-tab ${activeTab === 'requests' ? 'active' : ''}`}
                    onClick={() => setActiveTab('requests')}
                >
                    Requests {pendingRequests.length > 0 &&
                    <span className="overlay-friends-badge alert">{pendingRequests.length}</span>}
                </button>
                <button
                    className={`overlay-friends-tab ${activeTab === 'add' ? 'active' : ''}`}
                    onClick={() => setActiveTab('add')}
                >
                    + Add
                </button>
            </div>
            <div className="overlay-friends-content">
                {activeTab === 'friends' && renderFriendsList()}
                {activeTab === 'requests' && renderRequests()}
                {activeTab === 'add' && renderAddFriend()}
      </div>
    </div>
  );
}

export function GameInfoWindowContent() {
  return (
    <div className="overlay-window__placeholder">
      <div className="overlay-window__placeholder-icon">🎮</div>
      <div className="overlay-window__placeholder-text">Game Info</div>
      <div className="overlay-window__placeholder-subtext">
        Game information will be implemented later.
        <br />
        View details about the current game you're playing!
      </div>
    </div>
  );
}
