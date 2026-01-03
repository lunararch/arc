import {useEffect, useRef, useState} from 'react';
import {
    Avatar,
    Box,
    Button,
    Chip,
    CircularProgress,
    Dialog,
    DialogContent,
    DialogTitle,
    IconButton,
    InputAdornment,
    List,
    ListItemAvatar,
    ListItemButton,
    ListItemText,
    Paper,
    Stack,
    Tab,
    Tabs,
    TextField,
    Typography
} from '@mui/material';
import {Add, ChatBubbleOutline, Close, Search, Send} from '@mui/icons-material';
import {useChatRooms, useCreateDirectChat, useCreateGroupChat} from '../hooks';
import {useChat} from '../context/ChatContext';
import {useAuth} from '../context/AuthContext';
import type {ChatRoom, UserProfile} from '../types/chat';
import {ChatRoomType} from '../types/chat';
import {useLeaveChatRoom, useSearchUsers, useUserProfile} from "../hooks/useChat.ts";
import {UserProfilePopup} from '../components/common/UserProfilePopup';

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
    const [popupAnchor, setPopupAnchor] = useState<HTMLElement | null>(null);
    const [popupProfileId, setPopupProfileId] = useState<string | null>(null);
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

    function SenderAvatar({userId, username, show, onClick}: {
        userId?: string;
        username: string;
        show: boolean;
        onClick?: (e: React.MouseEvent<HTMLElement>) => void
    }) {
    const { data: senderProfile } = useUserProfile(show ? userId : undefined);
    if (!show) return <></>;
    return (
      <>
          {senderProfile?.avatarUrl ? (
              <img
                  src={senderProfile.avatarUrl}
                  alt={username}
                  onClick={onClick}
                  style={{
                      width: 32,
                      height: 32,
                      objectFit: 'cover',
                      borderRadius: 8,
                      cursor: onClick ? 'pointer' : 'default'
                  }}
              />
          ) : (
              <span onClick={onClick} style={{cursor: onClick ? 'pointer' : 'default'}}>
                {getAvatarInitial(username)}
              </span>
          )}
      </>
    );
  }

  const sortedRooms = [...(chatRooms || [])].sort((a, b) =>
    new Date(b.lastActivityAt).getTime() - new Date(a.lastActivityAt).getTime()
  );

  return (
      <Box sx={{display: 'flex', height: 'calc(100vh - 64px)'}}>
          <Paper
              sx={{
                  width: 320,
                  borderRight: 1,
                  borderColor: 'rgba(192, 132, 252, 0.15)',
                  display: 'flex',
                  flexDirection: 'column',
                  background: 'linear-gradient(180deg, rgba(45, 30, 70, 0.7) 0%, rgba(35, 25, 60, 0.7) 100%)',
                  backdropFilter: 'blur(16px)',
              }}
          >
              <Box sx={{
                  p: 2,
                  borderBottom: 1,
                  borderColor: 'rgba(192, 132, 252, 0.15)',
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center'
              }}>
                  <Typography 
                      variant="h5"
                      sx={{
                          background: 'linear-gradient(135deg, #10B981 0%, #C084FC 100%)',
                          backgroundClip: 'text',
                          WebkitBackgroundClip: 'text',
                          WebkitTextFillColor: 'transparent',
                          fontWeight: 700,
                      }}
                  >
                      💬 Messages
                  </Typography>
                  <IconButton
            onClick={() => setShowNewChatModal(true)}
            color="primary"
            title="New message"
            sx={{
                bgcolor: 'rgba(192, 132, 252, 0.1)',
                '&:hover': { bgcolor: 'rgba(192, 132, 252, 0.2)' }
            }}
          >
                      <Add/>
                  </IconButton>
              </Box>

              <Box sx={{p: 2, borderBottom: 1, borderColor: 'rgba(192, 132, 252, 0.15)'}}>
                  <TextField
                      fullWidth
                      size="small"
            placeholder="Search conversations..."
                      InputProps={{
                          startAdornment: (
                              <InputAdornment position="start">
                                  <Search fontSize="small" sx={{ color: 'primary.main' }}/>
                              </InputAdornment>
                          ),
                      }}
          />
              </Box>

              <Box sx={{flexGrow: 1, overflow: 'auto'}}>
          {isLoading ? (
              <Box sx={{display: 'flex', justifyContent: 'center', py: 4}}>
                  <CircularProgress/>
              </Box>
          ) : sortedRooms.length === 0 ? (
              <Box sx={{textAlign: 'center', py: 6, px: 2}}>
                  <ChatBubbleOutline sx={{fontSize: 48, color: 'text.disabled', mb: 2}}/>
                  <Typography color="text.secondary" gutterBottom>No conversations yet</Typography>
                  <Button
                      variant="contained"
                onClick={() => setShowNewChatModal(true)}
                      sx={{mt: 2}}
              >
                Start a chat
                  </Button>
              </Box>
          ) : (
              <List sx={{p: 0}}>
                  {sortedRooms.map((room) => (
                      <ListItemButton
                          key={room.id}
                          selected={activeChatRoom?.id === room.id}
                          onClick={() => handleSelectRoom(room)}
                          sx={{
                              borderBottom: 1,
                              borderColor: 'rgba(192, 132, 252, 0.1)',
                              '&:hover .delete-btn': {
                                  opacity: 1
                              },
                              '&.Mui-selected': {
                                  background: 'linear-gradient(90deg, rgba(192, 132, 252, 0.15) 0%, rgba(255, 135, 192, 0.1) 100%)',
                                  borderLeft: '3px solid #C084FC',
                              }
                          }}
                      >
                          <ListItemAvatar>
                              <Avatar sx={{
                                  background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
                              }}>
                                  {getAvatarInitial(getRoomDisplayName(room))}
                              </Avatar>
                          </ListItemAvatar>
                          <ListItemText
                              primary={
                                  <Box sx={{display: 'flex', justifyContent: 'space-between', mb: 0.5}}>
                                      <Typography variant="subtitle2">{getRoomDisplayName(room)}</Typography>
                                      <Typography variant="caption" color="text.secondary">
                                          {formatLastActivity(room.lastActivityAt)}
                                      </Typography>
                                  </Box>
                              }
                              secondary={
                                  <Box sx={{display: 'flex', gap: 1, alignItems: 'center'}}>
                                      {room.type === ChatRoomType.GAME && <Chip label="🎮 Game" size="small"/>}
                                      {room.type === ChatRoomType.GROUP && <Chip label="👥 Group" size="small"/>}
                                      <Typography variant="caption">
                                          {room.participantIds.length} participant{room.participantIds.length !== 1 ? 's' : ''}
                                      </Typography>
                                  </Box>
                              }
                          />
                          <IconButton
                              size="small"
                              onClick={(e) => handleDeleteRoom(e, room)}
                              sx={{
                                  opacity: 0,
                                  transition: 'opacity 0.2s',
                                  '.MuiListItemButton-root:hover &': {
                                      opacity: 1
                                  }
                              }}
                          >
                              <Close fontSize="small"/>
                          </IconButton>
                      </ListItemButton>
                  ))}
              </List>
          )}
              </Box>
          </Paper>

          <Box sx={{flexGrow: 1, display: 'flex', flexDirection: 'column', background: 'transparent'}}>
        {activeChatRoom ? (
          <>
              <Paper sx={{
                  p: 2, 
                  borderBottom: 1, 
                  borderColor: 'rgba(192, 132, 252, 0.15)',
                  background: 'linear-gradient(90deg, rgba(45, 30, 70, 0.7) 0%, rgba(35, 25, 60, 0.7) 100%)',
                  backdropFilter: 'blur(16px)',
              }}>
                  <Box sx={{display: 'flex', alignItems: 'center', gap: 2}}>
                      <Avatar sx={{
                          background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
                      }}>
                          {getAvatarInitial(getRoomDisplayName(activeChatRoom))}
                      </Avatar>
                      <Box>
                          <Typography variant="h6">{getRoomDisplayName(activeChatRoom)}</Typography>
                          <Typography variant="caption" color="text.secondary">
                              {activeChatRoom.participantIds.length} participant{activeChatRoom.participantIds.length !== 1 ? 's' : ''}
                          </Typography>
                      </Box>
                  </Box>
              </Paper>

              <Box sx={{flexGrow: 1, overflow: 'auto', p: 2, background: 'transparent'}}>
              {isLoadingMessages ? (
                  <Box sx={{display: 'flex', justifyContent: 'center', py: 4}}>
                      <CircularProgress/>
                  </Box>
              ) : messages.length === 0 ? (
                  <Box sx={{
                      textAlign: 'center', 
                      py: 10,
                      background: 'linear-gradient(135deg, rgba(192, 132, 252, 0.05) 0%, rgba(255, 135, 192, 0.03) 100%)',
                      backdropFilter: 'blur(8px)',
                      border: '1px solid rgba(192, 132, 252, 0.15)',
                      borderRadius: 3,
                  }}>
                      <Typography variant="h4" gutterBottom>👋</Typography>
                      <Typography color="text.secondary" gutterBottom>No messages yet</Typography>
                      <Typography variant="caption" color="text.disabled">
                          Send a message to start the conversation!
                      </Typography>
                  </Box>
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
                          <Box
                          key={message.id}
                          sx={{
                              display: 'flex',
                              justifyContent: isOwn ? 'flex-end' : 'flex-start',
                              mb: 1,
                              gap: 1
                          }}
                        >
                          {!isOwn && (
                              <Avatar
                                  sx={{
                                      visibility: isLastOfGroup ? 'visible' : 'hidden',
                                      width: 32,
                                      height: 32,
                                      cursor: isLastOfGroup && message.senderId ? 'pointer' : 'default',
                                      background: 'linear-gradient(135deg, #C084FC 0%, #FF87C0 100%)',
                                  }}
                                  onClick={(e) => {
                                      if (isLastOfGroup && message.senderId) {
                                          setPopupAnchor(e.currentTarget);
                                          setPopupProfileId(message.senderId);
                                      }
                                  }}
                              >
                              {isLastOfGroup && (
                                  <SenderAvatar
                                      userId={message.senderId}
                                      username={message.senderUsername}
                                      show={isLastOfGroup}
                                      onClick={(e) => {
                                          e.stopPropagation();
                                          if (message.senderId) {
                                              setPopupAnchor(e.currentTarget);
                                              setPopupProfileId(message.senderId);
                                          }
                                      }}
                                  />
                              )}
                              </Avatar>
                          )}
                              <Box sx={{maxWidth: '60%'}}>
                                  <Paper
                                      sx={{
                                          p: 1.5,
                                          background: isOwn 
                                              ? 'linear-gradient(135deg, #C084FC 0%, #9333EA 100%)'
                                              : 'linear-gradient(135deg, rgba(192, 132, 252, 0.15) 0%, rgba(255, 135, 192, 0.1) 100%)',
                                          color: isOwn ? '#ffffff' : 'text.primary',
                                          borderRadius: 2,
                                          border: isOwn ? 'none' : '1px solid rgba(192, 132, 252, 0.2)',
                                          boxShadow: isOwn ? '0 4px 15px rgba(192, 132, 252, 0.3)' : 'none',
                                      }}
                                  >
                                      <Typography variant="body2">{message.content}</Typography>
                                  </Paper>
                                  {isLastOfGroup && (
                                      <Typography variant="caption" color="text.disabled"
                                                  sx={{display: 'block', mt: 0.5, px: 1}}>
                                          {message.senderUsername} • {formatTime(message.sentAt)}
                                      </Typography>
                                  )}
                              </Box>
                          </Box>
                      );
                    });
                  })()}
                  <div ref={messagesEndRef} />
                </>
              )}
            </Box>

              <Paper
                  component="form"
                  onSubmit={handleSendMessage}
                  sx={{p: 2, borderTop: 1, borderColor: 'divider'}}
              >
                  <TextField
                      fullWidth
                value={messageInput}
                onChange={(e) => setMessageInput(e.target.value)}
                placeholder="Type your message here..."
                      InputProps={{
                          endAdornment: (
                              <InputAdornment position="end">
                                  <IconButton
                                      type="submit"
                                      disabled={!messageInput.trim()}
                                      color="primary"
                                  >
                                      <Send/>
                                  </IconButton>
                              </InputAdornment>
                          ),
                      }}
                  />
              </Paper>
          </>
        ) : (
            <Box sx={{
                display: 'flex',
                flexDirection: 'column',
                justifyContent: 'center',
                alignItems: 'center',
                height: '100%'
            }}>
                <ChatBubbleOutline sx={{fontSize: 64, color: 'text.disabled', mb: 2}}/>
                <Typography variant="h5" gutterBottom>Welcome to Messages</Typography>
                <Typography color="text.secondary" gutterBottom>
                    Select a conversation or start a new chat
                </Typography>
                <Button
                    variant="contained"
              onClick={() => setShowNewChatModal(true)}
                    sx={{mt: 2}}
            >
              Start a new conversation
                </Button>
            </Box>
        )}
          </Box>

          {popupProfileId && (
              <UserProfilePopup
                  profileId={popupProfileId}
                  anchorEl={popupAnchor}
                  onClose={() => {
                      setPopupAnchor(null);
                      setPopupProfileId(null);
                  }}
                  onViewProfile={(profileId) => {
                      window.dispatchEvent(new CustomEvent('viewProfile', {detail: profileId}));
                  }}
              />
          )}

          <Dialog
              open={showNewChatModal}
              onClose={() => setShowNewChatModal(false)}
              maxWidth="sm"
              fullWidth
          >
              <DialogTitle sx={{display: 'flex', justifyContent: 'space-between', alignItems: 'center'}}>
                  New Conversation
                  <IconButton onClick={() => setShowNewChatModal(false)}>
                      <Close/>
                  </IconButton>
              </DialogTitle>

              <Tabs
                  value={newChatType}
                  onChange={(_, value) => setNewChatType(value)}
                  sx={{borderBottom: 1, borderColor: 'divider', px: 3}}
              >
                  <Tab label="Direct Message" value="direct"/>
                  <Tab label="Group Chat" value="group"/>
              </Tabs>

              <DialogContent>
                  {newChatType === 'direct' ? (
                      <Stack spacing={2}>
                          <TextField
                              fullWidth
                              placeholder="Search by username..."
                              value={searchQuery}
                              onChange={(e) => setSearchQuery(e.target.value)}
                              autoFocus
                              InputProps={{
                                  startAdornment: (
                                      <InputAdornment position="start">
                                          <Search/>
                                      </InputAdornment>
                                  ),
                              }}
                          />

                          <Box>
                              {isSearching ? (
                                  <Box sx={{display: 'flex', justifyContent: 'center', py: 4}}>
                                      <CircularProgress size={24}/>
                                  </Box>
                              ) : searchQuery.length < 2 ? (
                                  <Typography color="text.secondary" sx={{py: 2, textAlign: 'center'}}>
                                      Type at least 2 characters to search
                                  </Typography>
                              ) : searchResults?.length === 0 ? (
                                  <Typography color="text.secondary" sx={{py: 2, textAlign: 'center'}}>
                                      No users found
                                  </Typography>
                              ) : (
                                  <List>
                                      {searchResults?.map((searchedUser: UserProfile) => (
                                          <ListItemButton
                                              key={searchedUser.id}
                                              onClick={() => handleCreateDirectChat(searchedUser)}
                                          >
                                              <ListItemAvatar>
                                                  <Avatar src={searchedUser.avatarUrl}>
                                                      {getAvatarInitial(searchedUser.displayName || searchedUser.username)}
                                                  </Avatar>
                                              </ListItemAvatar>
                                              <ListItemText
                                                  primary={searchedUser.displayName || searchedUser.username}
                                                  secondary={`@${searchedUser.username}`}
                                              />
                                          </ListItemButton>
                                      ))}
                                  </List>
                              )}
                          </Box>
                      </Stack>
                  ) : (
                      <Stack spacing={2} sx={{pt: 2}}>
                          <TextField
                              fullWidth
                              label="Group Name"
                              value={newChatName}
                              onChange={(e) => setNewChatName(e.target.value)}
                              placeholder="Enter group name..."
                          />
                          <Button
                              variant="contained"
                              onClick={handleCreateGroupChat}
                              disabled={!newChatName.trim()}
                              fullWidth
                          >
                              Create Group
                          </Button>
                      </Stack>
                  )}
              </DialogContent>
          </Dialog>
      </Box>
  );
}

export default ChatPage;
