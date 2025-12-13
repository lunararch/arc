import {Box, Paper, Typography} from '@mui/material';
import type {ChatRoom as ChatRoomType} from '../../types/chat';
import {ChatMessageList} from './ChatMessage';
import {ChatInput} from './ChatInput';
import {useChat} from '../../context/ChatContext';

interface ChatRoomViewProps {
  room: ChatRoomType;
  compact?: boolean;
}

export function ChatRoomView({ room, compact }: ChatRoomViewProps) {
  const { messages, isLoadingMessages, sendMessage, loadMoreMessages } = useChat();

  return (
      <Paper
          sx={{
              display: 'flex',
              flexDirection: 'column',
              height: '100%',
              overflow: 'hidden',
          }}
      >
      {!compact && (
          <Box sx={{p: 2, borderBottom: 1, borderColor: 'divider'}}>
              <Typography variant="h6">{room.name}</Typography>
              <Typography variant="caption" color="text.secondary">
            {room.participantIds.length} participant{room.participantIds.length !== 1 ? 's' : ''}
              </Typography>
          </Box>
      )}
          <ChatMessageList
              messages={messages}
              isLoading={isLoadingMessages}
              onLoadMore={loadMoreMessages}
              hasMore={messages.length >= 50}
              compact={compact}
          />
          <ChatInput onSendMessage={sendMessage}/>
      </Paper>
  );
}
