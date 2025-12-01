import { useRef, useEffect } from 'react';
import type { ChatMessage as ChatMessageType } from '../../types/chat';
import { useAuth } from '../../context/AuthContext';
import './chat.css';
import {useUserProfile} from "../../hooks/useChat.ts";

interface ChatMessageProps {
  message: ChatMessageType;
  isOwn?: boolean;
  compact?: boolean;
  showMeta?: boolean;
}

export function ChatMessage({ message, isOwn, showMeta }: ChatMessageProps) {
  const formatTime = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleTimeString('nl-BE', {
      hour: '2-digit',
      minute: '2-digit',
      hour12: false,
    });
  };
  const { data: profile } = useUserProfile(message.senderId);

  const avatar = profile?.avatarUrl;

  const rootClass = isOwn ? 'chat-message chat-message--own own' : 'chat-message chat-message--other other';

  return (
    <div className={rootClass}>
      <div className="chat-message-avatar">
        {showMeta && !isOwn ? (
          avatar ? (
            <img src={avatar} alt={profile?.displayName || profile?.username || message.senderUsername} className="chat-message-avatar-img" />
          ) : (
            <div className="chat-message-avatar-placeholder">{(profile?.displayName || message.senderUsername || '?').charAt(0).toUpperCase()}</div>
          )
        ) : (
          <div style={{ width: 32, height: 32 }} />
        )}
      </div>

      <div className="chat-message-content">
        <div className="chat-message__header">
          {showMeta ? (
              <>
                <span className="chat-message__sender">{message.senderUsername}</span>
                <span className="chat-message__time">{formatTime(message.sentAt)}</span>
              </>
            ) : null}
          {message.edited && <span className="chat-message__edited">(edited)</span>}
        </div>
        <div className="chat-message__content">{message.content}</div>
      </div>
    </div>
  );
}

interface ChatMessageListProps {
  messages: ChatMessageType[];
  isLoading?: boolean;
  onLoadMore?: () => void;
  hasMore?: boolean;
}

export function ChatMessageList({ messages, isLoading, onLoadMore, hasMore, compact }: ChatMessageListProps & { compact?: boolean }) {
  const { user } = useAuth();
  const messagesEndRef = useRef<HTMLDivElement>(null);
  const containerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const handleScroll = () => {
    if (!containerRef.current || !onLoadMore || !hasMore) return;
    
    if (containerRef.current.scrollTop === 0) {
      onLoadMore();
    }
  };

  if (isLoading && messages.length === 0) {
    return (
      <div className="chat-message-list chat-message-list--loading">
        <div className="chat-message-list__loader">Loading messages...</div>
      </div>
    );
  }

  if (messages.length === 0) {
    return (
      <div className="chat-message-list chat-message-list--empty">
        <div className="chat-message-list__empty-text">
          No messages yet. Start the conversation!
        </div>
      </div>
    );
  }

  return (
    <div 
      className="chat-message-list" 
      ref={containerRef}
      onScroll={handleScroll}
    >
      {hasMore && (
        <button 
          className="chat-message-list__load-more"
          onClick={onLoadMore}
          disabled={isLoading}
        >
          {isLoading ? 'Loading...' : 'Load more messages'}
        </button>
      )}
      {(() => {
        const TIME_GAP_MS = 10 * 60 * 1000;
        if (messages.length === 0) return null;

        const firstTs = new Date(messages[0].sentAt).getTime();
        const lastTs = new Date(messages[messages.length - 1].sentAt).getTime();
        const ascending = firstTs <= lastTs;

        return messages.map((message, idx) => {
          let isLastOfGroup: boolean;
          if (ascending) {
            const next = messages[idx + 1];
            isLastOfGroup = !next || next.senderId !== message.senderId || (new Date(next.sentAt).getTime() - new Date(message.sentAt).getTime()) > TIME_GAP_MS;
          } else {
            const prev = messages[idx - 1];
            isLastOfGroup = !prev || prev.senderId !== message.senderId || (new Date(message.sentAt).getTime() - new Date(prev.sentAt).getTime()) > TIME_GAP_MS;
          }

          return (
            <ChatMessage
              key={message.id}
              message={message}
              isOwn={message.senderId === user?.id}
              compact={compact}
              showMeta={isLastOfGroup}
            />
          );
        });
      })()}
      <div ref={messagesEndRef} />
    </div>
  );
}
