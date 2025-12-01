import type { ChatRoom } from '../../types/chat';
import { ChatRoomType } from '../../types/chat';
import './chat.css';

interface ChatRoomListItemProps {
  room: ChatRoom;
  isActive?: boolean;
  unreadCount?: number;
  onClick: (room: ChatRoom) => void;
  onDelete?: (room: ChatRoom) => void;
}

export function ChatRoomListItem({ room, isActive, unreadCount, onClick, onDelete }: ChatRoomListItemProps) {
  const getRoomIcon = () => {
    switch (room.type) {
      case ChatRoomType.GAME:
        return '🎮';
      case ChatRoomType.DIRECT:
        return '💬';
      case ChatRoomType.GROUP:
        return '👥';
      default:
        return '💬';
    }
  };

  const formatLastActivity = (dateString: string) => {
    const date = new Date(dateString);
    const now = new Date();
    const diffMs = now.getTime() - date.getTime();
    const diffMins = Math.floor(diffMs / 60000);
    const diffHours = Math.floor(diffMins / 60);
    const diffDays = Math.floor(diffHours / 24);

    if (diffMins < 1) return 'Just now';
    if (diffMins < 60) return `${diffMins}m ago`;
    if (diffHours < 24) return `${diffHours}h ago`;
    if (diffDays < 7) return `${diffDays}d ago`;
    return date.toLocaleDateString();
  };

  const handleDelete = (e: React.MouseEvent) => {
    e.stopPropagation();
    if (onDelete) {
      onDelete(room);
    }
  };

  return (
    <div
      className={`chat-room-item ${isActive ? 'chat-room-item--active' : ''}`}
      onClick={() => onClick(room)}
    >
      <div className="chat-room-item__icon">{getRoomIcon()}</div>
      <div className="chat-room-item__info">
        <div className="chat-room-item__name">{room.name}</div>
        <div className="chat-room-item__meta">
          <span className="chat-room-item__participants">
            {room.participantIds.length} participant{room.participantIds.length !== 1 ? 's' : ''}
          </span>
          <span className="chat-room-item__time">
            {formatLastActivity(room.lastActivityAt)}
          </span>
        </div>
      </div>
      {unreadCount && unreadCount > 0 && (
        <div className="chat-room-item__unread">{unreadCount > 99 ? '99+' : unreadCount}</div>
      )}
      {onDelete && (
        <button 
          className="chat-room-item__delete-btn"
          onClick={handleDelete}
          title="Remove chat"
          aria-label="Remove chat"
        >
          ✕
        </button>
      )}
    </div>
  );
}

interface ChatRoomListProps {
  rooms: ChatRoom[];
  activeRoomId?: string;
  unreadCounts?: Record<string, number>;
  onSelectRoom: (room: ChatRoom) => void;
  onDeleteRoom?: (room: ChatRoom) => void;
  isLoading?: boolean;
}

export function ChatRoomList({ rooms, activeRoomId, unreadCounts, onSelectRoom, onDeleteRoom, isLoading }: ChatRoomListProps) {
  if (isLoading) {
    return (
      <div className="chat-room-list chat-room-list--loading">
        <div className="chat-room-list__loader">Loading chats...</div>
      </div>
    );
  }

  if (rooms.length === 0) {
    return (
      <div className="chat-room-list chat-room-list--empty">
        <div className="chat-room-list__empty-icon">💬</div>
        <div className="chat-room-list__empty-text">No chats yet</div>
        <div className="chat-room-list__empty-subtext">
          Start a conversation with a friend or join a game to chat!
        </div>
      </div>
    );
  }

  const sortedRooms = [...rooms].sort((a, b) =>
    new Date(b.lastActivityAt).getTime() - new Date(a.lastActivityAt).getTime()
  );

  return (
    <div className="chat-room-list">
      {sortedRooms.map((room) => (
        <ChatRoomListItem
          key={room.id}
          room={room}
          isActive={room.id === activeRoomId}
          unreadCount={unreadCounts?.[room.id]}
          onClick={onSelectRoom}
          onDelete={onDeleteRoom}
        />
      ))}
    </div>
  );
}
