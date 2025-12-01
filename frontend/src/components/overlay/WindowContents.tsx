import { useState } from 'react';
import { useChat } from '../../context/ChatContext';
import { useChatRooms } from '../../hooks';
import { ChatRoomList, ChatRoomView } from '../chat';
import { useAuth } from '../../context/AuthContext';
import type { ChatRoom } from '../../types/chat';
import { ChatRoomType } from '../../types/chat';
import {useLeaveChatRoom, useUserProfile} from "../../hooks/useChat.ts";

export function ChatWindowContent() {
  const { activeChatRoom, setActiveChatRoom, gameChatRoom, isLoadingGameChat, unreadCounts } = useChat();
  const { data: chatRooms, isLoading: isLoadingRooms } = useChatRooms();
  const leaveChatRoom = useLeaveChatRoom();
  const [showRoomList, setShowRoomList] = useState(false);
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

  if (activeChatRoom && !showRoomList) {
    return (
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
              <div className="overlay-chat__header-avatar">
                {otherProfile?.avatarUrl ? (
                  <img src={otherProfile.avatarUrl} alt={otherProfile.displayName || otherProfile.username} />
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
  return (
    <div className="overlay-window__placeholder">
      <div className="overlay-window__placeholder-icon">👥</div>
      <div className="overlay-window__placeholder-text">Friends</div>
      <div className="overlay-window__placeholder-subtext">
        Friends list will be implemented later.
        <br />
        Connect with other players and see who's online!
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
