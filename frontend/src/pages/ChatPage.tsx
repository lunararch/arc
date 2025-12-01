import { useState, useEffect, useRef } from 'react';
import { useChatRooms, useCreateDirectChat, useCreateGroupChat } from '../hooks';
import { useChat } from '../context/ChatContext';
import { useAuth } from '../context/AuthContext';
import { ChatRoomType } from '../types/chat';
import type { ChatRoom, UserProfile } from '../types/chat';
import './ChatPage.css';
import {useLeaveChatRoom, useSearchUsers, useUserProfile} from "../hooks/useChat.ts";

export function ChatPage() {
  const { user } = useAuth();
  const { activeChatRoom, setActiveChatRoom, messages, sendMessage, isLoadingMessages } = useChat();
  const { data: chatRooms, isLoading } = useChatRooms();
  const createDirectChat = useCreateDirectChat();
  const createGroupChat = useCreateGroupChat();
  const leaveChatRoom = useLeaveChatRoom();
  
  const [showNewChatModal, setShowNewChatModal] = useState(false);
  const [newChatType, setNewChatType] = useState<'direct' | 'group'>('direct');
  const [searchQuery, setSearchQuery] = useState('');
  const [newChatName, setNewChatName] = useState('');
  const [messageInput, setMessageInput] = useState('');
  const messagesEndRef = useRef<HTMLDivElement>(null);
  
  const { data: searchResults, isLoading: isSearching } = useSearchUsers(searchQuery);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const handleSelectRoom = (room: ChatRoom) => {
    setActiveChatRoom(room);
  };

  const handleCreateDirectChat = async (selectedUser: UserProfile) => {
    try {
      const room = await createDirectChat.mutateAsync({ otherUsername: selectedUser.username });
      setActiveChatRoom(room);
      setShowNewChatModal(false);
      setSearchQuery('');
    } catch (error) {
      console.error('Failed to create chat:', error);
    }
  };

  const handleCreateGroupChat = async () => {
    if (!newChatName.trim()) return;
    try {
      const room = await createGroupChat.mutateAsync({ 
        name: newChatName, 
        participantIds: [] 
      });
      setActiveChatRoom(room);
      setShowNewChatModal(false);
      setNewChatName('');
    } catch (error) {
      console.error('Failed to create group:', error);
    }
  };

  const handleSendMessage = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!messageInput.trim() || !activeChatRoom) return;
    
    await sendMessage(messageInput.trim());
    setMessageInput('');
  };

  const handleDeleteRoom = async (e: React.MouseEvent, room: ChatRoom) => {
    e.stopPropagation();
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

  const formatTime = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleTimeString('nl-BE', { hour: '2-digit', minute: '2-digit' });
  };

  const formatLastActivity = (dateString: string) => {
    const date = new Date(dateString);
    const now = new Date();
    const diffMs = now.getTime() - date.getTime();
    const diffMins = Math.floor(diffMs / 60000);
    const diffHours = Math.floor(diffMins / 60);
    const diffDays = Math.floor(diffHours / 24);

    if (diffMins < 1) return 'Now';
    if (diffMins < 60) return `${diffMins}m`;
    if (diffHours < 24) return `${diffHours}h`;
    if (diffDays < 7) return `${diffDays}d`;
    return date.toLocaleDateString('nl-BE', { day: 'numeric', month: 'short' });
  };

  const getRoomDisplayName = (room: ChatRoom) => {
    if (room.type === ChatRoomType.DIRECT) {
      return room.name || 'Direct Message';
    }
    return room.name;
  };

  const getAvatarInitial = (name: string) => {
    return name?.charAt(0)?.toUpperCase() || '?';
  };

  function SenderAvatar({ userId, username, show }: { userId?: string; username: string; show: boolean }) {
    const { data: senderProfile } = useUserProfile(show ? userId : undefined);
    if (!show) return <></>;
    return (
      <>
        {senderProfile?.avatarUrl ? (
          <img src={senderProfile.avatarUrl} alt={username} />
        ) : (
          getAvatarInitial(username)
        )}
      </>
    );
  }

  const sortedRooms = [...(chatRooms || [])].sort((a, b) =>
    new Date(b.lastActivityAt).getTime() - new Date(a.lastActivityAt).getTime()
  );

  return (
    <div className="modern-chat">
      <div className="modern-chat__sidebar">
        <div className="modern-chat__sidebar-header">
          <h1>Messages</h1>
          <button 
            className="modern-chat__compose-btn"
            onClick={() => setShowNewChatModal(true)}
            title="New message"
          >
              <span className="modern-chat__icon" aria-hidden>+</span>
          </button>
        </div>

        <div className="modern-chat__search">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
            <circle cx="11" cy="11" r="8"/>
            <path d="M21 21l-4.35-4.35"/>
          </svg>
          <input
            type="text"
            placeholder="Search conversations..."
            className="modern-chat__search-input"
          />
        </div>

        <div className="modern-chat__room-list">
          {isLoading ? (
            <div className="modern-chat__loading">Loading conversations...</div>
          ) : sortedRooms.length === 0 ? (
            <div className="modern-chat__empty">
              <div className="modern-chat__empty-icon">💬</div>
              <p>No conversations yet</p>
              <button 
                className="modern-chat__start-btn"
                onClick={() => setShowNewChatModal(true)}
              >
                Start a chat
              </button>
            </div>
          ) : (
            sortedRooms.map((room) => (
              <div
                key={room.id}
                className={`modern-chat__room-item ${activeChatRoom?.id === room.id ? 'active' : ''}`}
                onClick={() => handleSelectRoom(room)}
              >
                <div className="modern-chat__room-avatar">
                  {getAvatarInitial(getRoomDisplayName(room))}
                </div>
                <div className="modern-chat__room-content">
                  <div className="modern-chat__room-header">
                    <span className="modern-chat__room-name">{getRoomDisplayName(room)}</span>
                    <span className="modern-chat__room-time">{formatLastActivity(room.lastActivityAt)}</span>
                  </div>
                  <div className="modern-chat__room-preview">
                    {room.type === ChatRoomType.GAME && <span className="modern-chat__room-tag game">🎮 Game</span>}
                    {room.type === ChatRoomType.GROUP && <span className="modern-chat__room-tag group">👥 Group</span>}
                    <span>{room.participantIds.length} participant{room.participantIds.length !== 1 ? 's' : ''}</span>
                  </div>
                </div>
                <button
                  className="modern-chat__room-delete"
                  onClick={(e) => handleDeleteRoom(e, room)}
                  title="Remove chat"
                  aria-label="Remove chat"
                >
                  ✕
                </button>
              </div>
            ))
          )}
        </div>
      </div>

      <div className="modern-chat__main">
        {activeChatRoom ? (
          <>
            <div className="modern-chat__header">
              <div className="modern-chat__header-avatar">
                {getAvatarInitial(getRoomDisplayName(activeChatRoom))}
              </div>
              <div className="modern-chat__header-info">
                <h2>{getRoomDisplayName(activeChatRoom)}</h2>
                <span className="modern-chat__header-status">
                  {activeChatRoom.participantIds.length} participant{activeChatRoom.participantIds.length !== 1 ? 's' : ''}
                </span>
              </div>
            </div>

            <div className="modern-chat__messages">
              {isLoadingMessages ? (
                <div className="modern-chat__messages-loading">Loading messages...</div>
              ) : messages.length === 0 ? (
                <div className="modern-chat__messages-empty">
                  <div className="modern-chat__messages-empty-icon">👋</div>
                  <p>No messages yet</p>
                  <span>Send a message to start the conversation!</span>
                </div>
              ) : (
                <>
                  {(() => {
                    const TIME_GAP_MS = 10 * 60 * 1000;
                    if (messages.length === 0) return null;
                    const firstTs = new Date(messages[0].sentAt).getTime();
                    const lastTs = new Date(messages[messages.length - 1].sentAt).getTime();
                    const ascending = firstTs <= lastTs;

                    return messages.map((message, index) => {
                      const isOwn = message.senderId === user?.id;

                      let isLastOfGroup = false;
                      if (ascending) {
                        const next = messages[index + 1];
                        isLastOfGroup = !next || next.senderId !== message.senderId || (new Date(next.sentAt).getTime() - new Date(message.sentAt).getTime()) > TIME_GAP_MS;
                      } else {
                        const prev = messages[index - 1];
                        isLastOfGroup = !prev || prev.senderId !== message.senderId || (new Date(message.sentAt).getTime() - new Date(prev.sentAt).getTime()) > TIME_GAP_MS;
                      }

                      return (
                        <div
                          key={message.id}
                          className={`modern-chat__message ${isOwn ? 'own' : ''}`}
                        >
                          {!isOwn && (
                            <div className={`modern-chat__message-avatar ${!isLastOfGroup ? 'hidden' : ''}`}>
                              {isLastOfGroup && (
                                <SenderAvatar userId={message.senderId} username={message.senderUsername} show={isLastOfGroup} />
                              )}
                            </div>
                          )}
                          <div className="modern-chat__message-wrapper">
                            <div className="modern-chat__message-bubble">
                              <p>{message.content}</p>
                            </div>
                            {isLastOfGroup ? (
                              <div className="modern-chat__message-meta">
                                <span className="modern-chat__message-sender">{message.senderUsername}</span>
                                <span className="modern-chat__message-time">{formatTime(message.sentAt)}</span>
                              </div>
                            ) : null}
                          </div>
                        </div>
                      );
                    });
                  })()}
                  <div ref={messagesEndRef} />
                </>
              )}
            </div>

            <form className="modern-chat__input-area" onSubmit={handleSendMessage}>
              <input
                type="text"
                value={messageInput}
                onChange={(e) => setMessageInput(e.target.value)}
                placeholder="Type your message here..."
                className="modern-chat__input"
              />
              <button
                type="submit"
                className="modern-chat__send-btn"
                disabled={!messageInput.trim()}
                aria-label="Send message"
              >
                <span className="modern-chat__icon modern-chat__icon--large" aria-hidden>➤</span>
              </button>
            </form>
          </>
        ) : (
          <div className="modern-chat__no-selection">
            <div className="modern-chat__no-selection-icon">💬</div>
            <h2>Welcome to Messages</h2>
            <p>Select a conversation or start a new chat</p>
            <button 
              className="modern-chat__cta-btn"
              onClick={() => setShowNewChatModal(true)}
            >
              Start a new conversation
            </button>
          </div>
        )}
      </div>

      {showNewChatModal && (
        <div className="modern-chat__modal-overlay" onClick={() => setShowNewChatModal(false)}>
          <div className="modern-chat__modal" onClick={(e) => e.stopPropagation()}>
            <div className="modern-chat__modal-header">
              <h2>New Conversation</h2>
              <button
                className="modern-chat__modal-close"
                onClick={() => setShowNewChatModal(false)}
                aria-label="Close dialog"
              >
                <span className="modern-chat__icon" aria-hidden>✕</span>
              </button>
            </div>

            <div className="modern-chat__modal-tabs">
              <button
                className={`modern-chat__modal-tab ${newChatType === 'direct' ? 'active' : ''}`}
                onClick={() => setNewChatType('direct')}
              >
                Direct Message
              </button>
              <button
                className={`modern-chat__modal-tab ${newChatType === 'group' ? 'active' : ''}`}
                onClick={() => setNewChatType('group')}
              >
                Group Chat
              </button>
            </div>

            <div className="modern-chat__modal-content">
              {newChatType === 'direct' ? (
                <div className="modern-chat__user-search">
                  <div className="modern-chat__search">
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                      <circle cx="11" cy="11" r="8"/>
                      <path d="M21 21l-4.35-4.35"/>
                    </svg>
                    <input
                      type="text"
                      placeholder="Search by username..."
                      value={searchQuery}
                      onChange={(e) => setSearchQuery(e.target.value)}
                      className="modern-chat__search-input"
                      autoFocus
                    />
                  </div>

                  <div className="modern-chat__user-list">
                    {isSearching ? (
                      <div className="modern-chat__user-loading">Searching...</div>
                    ) : searchQuery.length < 2 ? (
                      <div className="modern-chat__user-hint">
                        Type at least 2 characters to search
                      </div>
                    ) : searchResults?.length === 0 ? (
                      <div className="modern-chat__user-empty">No users found</div>
                    ) : (
                      searchResults?.map((searchedUser: UserProfile) => (
                        <div
                          key={searchedUser.id}
                          className="modern-chat__user-item"
                          onClick={() => handleCreateDirectChat(searchedUser)}
                        >
                          <div className="modern-chat__user-avatar">
                            {searchedUser.avatarUrl ? (
                              <img src={searchedUser.avatarUrl} alt={searchedUser.username} />
                            ) : (
                              getAvatarInitial(searchedUser.displayName || searchedUser.username)
                            )}
                          </div>
                          <div className="modern-chat__user-info">
                            <span className="modern-chat__user-name">
                              {searchedUser.displayName || searchedUser.username}
                            </span>
                            <span className="modern-chat__user-username">
                              @{searchedUser.username}
                            </span>
                          </div>
                        </div>
                      ))
                    )}
                  </div>
                </div>
              ) : (
                <div className="modern-chat__group-form">
                  <label className="modern-chat__form-label">
                    Group Name
                    <input
                      type="text"
                      value={newChatName}
                      onChange={(e) => setNewChatName(e.target.value)}
                      placeholder="Enter group name..."
                      className="modern-chat__form-input"
                    />
                  </label>
                  <button
                    className="modern-chat__create-btn"
                    onClick={handleCreateGroupChat}
                    disabled={!newChatName.trim()}
                  >
                    Create Group
                  </button>
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

export default ChatPage;
