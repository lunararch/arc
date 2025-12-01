import type { ChatRoom as ChatRoomType } from '../../types/chat';
import { ChatMessageList } from './ChatMessage';
import { ChatInput } from './ChatInput';
import { useChat } from '../../context/ChatContext';
import './chat.css';

interface ChatRoomViewProps {
  room: ChatRoomType;
  compact?: boolean;
}

export function ChatRoomView({ room, compact }: ChatRoomViewProps) {
  const { messages, isLoadingMessages, sendMessage, loadMoreMessages } = useChat();

  return (
    <div className={`chat-room-view ${compact ? 'chat-room-view--compact' : ''}`}>
      {!compact && (
        <div className="chat-room-view__header">
          <h3 className="chat-room-view__title">{room.name}</h3>
          <span className="chat-room-view__participants">
            {room.participantIds.length} participant{room.participantIds.length !== 1 ? 's' : ''}
          </span>
        </div>
      )}
      <div className="chat-room-view__messages">
        <ChatMessageList
          messages={messages}
          isLoading={isLoadingMessages}
          onLoadMore={loadMoreMessages}
          hasMore={messages.length >= 50}
          compact={compact}
        />
      </div>
      <div className="chat-room-view__input">
        <ChatInput onSendMessage={sendMessage} />
      </div>
    </div>
  );
}
