import {
    Avatar,
    Badge,
    Box,
    IconButton,
    List,
    ListItem,
    ListItemAvatar,
    ListItemButton,
    ListItemText,
    Typography
} from '@mui/material';
import {Chat, Close, Gamepad, People} from '@mui/icons-material';
import type {ChatRoom} from '../../types/chat';
import {ChatRoomType} from '../../types/chat';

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
          return <Gamepad/>;
      case ChatRoomType.DIRECT:
          return <Chat/>;
      case ChatRoomType.GROUP:
          return <People/>;
      default:
          return <Chat/>;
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
      <ListItem
          disablePadding
          secondaryAction={
              onDelete && (
                  <IconButton edge="end" onClick={handleDelete} size="small">
                      <Close fontSize="small"/>
                  </IconButton>
              )
          }
    >
          <ListItemButton selected={isActive} onClick={() => onClick(room)}>
              <ListItemAvatar>
                  <Badge badgeContent={unreadCount && unreadCount > 0 ? (unreadCount > 99 ? '99+' : unreadCount) : null}
                         color="error">
                      <Avatar sx={{bgcolor: 'primary.main'}}>{getRoomIcon()}</Avatar>
                  </Badge>
              </ListItemAvatar>
              <ListItemText
                  primary={room.name}
                  secondary={
                      <Box component="span"
                           sx={{display: 'flex', justifyContent: 'space-between', alignItems: 'center'}}>
                          <Typography component="span" variant="caption" color="text.secondary">
                              {room.participantIds.length} participant{room.participantIds.length !== 1 ? 's' : ''}
                          </Typography>
                          <Typography component="span" variant="caption" color="text.disabled">
                              {formatLastActivity(room.lastActivityAt)}
                          </Typography>
                      </Box>
                  }
              />
          </ListItemButton>
      </ListItem>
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
        <Box sx={{display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100%', py: 4}}>
            <Typography color="text.secondary">Loading chats...</Typography>
        </Box>
    );
  }

  if (rooms.length === 0) {
    return (
        <Box sx={{
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            height: '100%',
            py: 4,
            px: 2,
            textAlign: 'center'
        }}>
            <Typography sx={{fontSize: '3rem', mb: 2}}>💬</Typography>
            <Typography variant="h6" gutterBottom>
                No chats yet
            </Typography>
            <Typography variant="body2" color="text.secondary">
          Start a conversation with a friend or join a game to chat!
            </Typography>
        </Box>
    );
  }

  const sortedRooms = [...rooms].sort((a, b) =>
    new Date(b.lastActivityAt).getTime() - new Date(a.lastActivityAt).getTime()
  );

  return (
      <List sx={{width: '100%', bgcolor: 'background.paper'}}>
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
      </List>
  );
}
