import {useState, useEffect} from 'react';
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
import {
    Alert,
    Avatar,
    Badge,
    Box,
    Button,
    CircularProgress,
    IconButton,
    List,
    ListItem,
    ListItemAvatar,
    ListItemSecondaryAction,
    ListItemText,
    Tab,
    Tabs,
    TextField,
    Typography
} from '@mui/material';
import {ArrowBack, Check, Close,} from '@mui/icons-material';
import {useActiveGame} from '../../context/ActiveGameContext';
import {api} from '../../services/api';
import {MarkdownRenderer} from '../common/MarkdownRenderer';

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
            <Box sx={{
                display: 'flex',
                flexDirection: 'column',
                height: '100%',
                color: 'rgba(255, 255, 255, 0.9)'
            }}>
                <Box sx={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: 1.5,
                    p: 1.5,
                    borderBottom: '1px solid rgba(100, 108, 255, 0.2)',
                    background: 'rgba(30, 30, 45, 0.6)'
                }}>
                    <IconButton
            onClick={handleBackToList}
            size="small"
            sx={{
                background: 'rgba(40, 40, 60, 0.8)',
                border: '1px solid rgba(100, 108, 255, 0.3)',
                color: 'rgba(255, 255, 255, 0.9)',
                '&:hover': {
                    background: 'rgba(60, 60, 80, 0.9)',
                    borderColor: 'rgba(100, 108, 255, 0.5)',
                    transform: 'translateY(-1px)'
                }
            }}
          >
                        <ArrowBack fontSize="small"/>
                    </IconButton>
          {activeChatRoom.type !== ChatRoomType.GAME ? (
              <Box sx={{display: 'flex', alignItems: 'center', gap: 1.5}}>
                  <Avatar
                    onClick={(e) => {
                        if (otherParticipantId) {
                            setPopupAnchor(e.currentTarget);
                            setPopupProfileId(otherParticipantId);
                        }
                    }}
                    src={otherProfile?.avatarUrl || undefined}
                    sx={{
                        width: 40,
                        height: 40,
                        cursor: otherParticipantId ? 'pointer' : 'default',
                        background: 'linear-gradient(135deg, #646cff 0%, #535bf2 100%)',
                        fontWeight: 700
                    }}
                >
                      {activeChatRoom.name?.charAt(0)?.toUpperCase()}
                  </Avatar>
                  <Box>
                      <Typography variant="body2" sx={{fontWeight: 600, color: '#fff'}}>
                          {activeChatRoom.name}
                      </Typography>
                {otherProfile?.displayName && (
                    <Typography variant="caption" sx={{color: 'rgba(255, 255, 255, 0.6)'}}>
                        {otherProfile.displayName}
                    </Typography>
                )}
                  </Box>
              </Box>
          ) : (
              <Typography variant="body2" sx={{fontWeight: 600, color: '#fff'}}>
                  {activeChatRoom.name}
              </Typography>
          )}
                </Box>
        <ChatRoomView room={activeChatRoom} compact />
            </Box>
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
        <Box sx={{
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            height: '100%',
            p: 4,
            textAlign: 'center',
            color: 'rgba(255, 255, 255, 0.6)'
        }}>
            <CircularProgress sx={{mb: 2, color: '#646cff'}}/>
            <Typography variant="body1">Loading chats...</Typography>
        </Box>
    );
  }

  if (roomsToShow.length === 0) {
    return (
        <Box sx={{
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            height: '100%',
            p: 4,
            textAlign: 'center',
            color: 'rgba(255, 255, 255, 0.6)'
        }}>
            <Typography variant="h3" sx={{mb: 1}}>💬</Typography>
            <Typography variant="body1" sx={{mb: 1, fontWeight: 600}}>No chats yet</Typography>
            <Typography variant="body2">
          Join a game or start a conversation to chat!
            </Typography>
        </Box>
    );
  }

  return (
      <Box sx={{height: '100%'}}>
      <ChatRoomList
        rooms={roomsToShow}
        activeRoomId={activeChatRoom?.id}
        unreadCounts={unreadCounts}
        onSelectRoom={handleSelectRoom}
        onDeleteRoom={handleDeleteRoom}
      />
      </Box>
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
        return (
            <Avatar
                src={avatarUrl || undefined}
                sx={{
                    width: 40,
                    height: 40,
                    background: 'linear-gradient(135deg, #646cff 0%, #535bf2 100%)',
                    fontWeight: 700,
                    fontSize: '1.125rem'
                }}
            >
                {name.charAt(0).toUpperCase()}
            </Avatar>
        );
    };

    const renderFriendsList = () => {
        if (loadingFriends) {
            return (
                <Box sx={{
                    display: 'flex',
                    justifyContent: 'center',
                    alignItems: 'center',
                    p: 4
                }}>
                    <CircularProgress sx={{color: '#646cff'}}/>
                </Box>
            );
        }

        if (friends.length === 0) {
            return (
                <Box sx={{
                    display: 'flex',
                    flexDirection: 'column',
                    alignItems: 'center',
                    justifyContent: 'center',
                    p: 7.5,
                    textAlign: 'center',
                    color: 'rgba(255, 255, 255, 0.6)',
                    fontSize: '0.9375rem'
                }}>
                    <Typography variant="body2">No friends yet</Typography>
                </Box>
            );
        }

        return (
            <List sx={{p: 1.5, overflow: 'auto', flex: 1}}>
                {friends.map((friend: FriendWithProfile) => (
                    <ListItem
                        key={friend.friendshipId}
                        sx={{
                            background: 'rgba(40, 40, 60, 0.6)',
                            border: '1px solid rgba(100, 108, 255, 0.2)',
                            borderRadius: '10px',
                            mb: 1,
                            transition: 'all 0.2s ease',
                            '&:hover': {
                                background: 'rgba(50, 50, 70, 0.7)',
                                borderColor: 'rgba(100, 108, 255, 0.4)',
                                transform: 'translateX(4px)'
                            }
                        }}
                    >
                        <ListItemAvatar>
                            {renderAvatar(friend.friend.avatarUrl, friend.friend.displayName || friend.friend.username)}
                        </ListItemAvatar>
                        <ListItemText
                            primary={
                                <Typography sx={{
                                    color: '#fff',
                                    fontWeight: 600,
                                    fontSize: '0.9375rem'
                                }}>
                                    {friend.friend.displayName || friend.friend.username}
                                </Typography>
                            }
                            secondary={
                                <Typography sx={{
                                    color: 'rgba(255, 255, 255, 0.6)',
                                    fontSize: '0.8125rem'
                                }}>
                                    @{friend.friend.username}
                                </Typography>
                            }
                        />
                        <ListItemSecondaryAction>
                            <IconButton
                                size="small"
                                onClick={() => handleRemove(friend.friendshipId)}
                                sx={{
                                    width: 32,
                                    height: 32,
                                    background: 'linear-gradient(135deg, rgba(239, 68, 68, 0.8) 0%, rgba(220, 38, 38, 0.8) 100%)',
                                    border: '1px solid rgba(239, 68, 68, 0.6)',
                                    color: '#fff',
                                    '&:hover': {
                                        background: 'linear-gradient(135deg, rgba(239, 68, 68, 1) 0%, rgba(220, 38, 38, 1) 100%)',
                                        transform: 'scale(1.1)',
                                        boxShadow: '0 4px 12px rgba(239, 68, 68, 0.4)'
                                    }
                                }}
                            >
                                <Close fontSize="small"/>
                            </IconButton>
                        </ListItemSecondaryAction>
                    </ListItem>
                ))}
            </List>
        );
    };

    const renderRequests = () => {
        if (loadingPending) {
            return (
                <Box sx={{
                    display: 'flex',
                    justifyContent: 'center',
                    alignItems: 'center',
                    p: 4
                }}>
                    <CircularProgress sx={{color: '#646cff'}}/>
                </Box>
            );
        }

        if (pendingRequests.length === 0) {
            return (
                <Box sx={{
                    display: 'flex',
                    flexDirection: 'column',
                    alignItems: 'center',
                    justifyContent: 'center',
                    p: 7.5,
                    textAlign: 'center',
                    color: 'rgba(255, 255, 255, 0.6)',
                    fontSize: '0.9375rem'
                }}>
                    <Typography variant="body2">No pending requests</Typography>
                </Box>
            );
        }

        return (
            <List sx={{p: 1.5, overflow: 'auto', flex: 1}}>
                {pendingRequests.map((request: FriendRequest) => (
                    <ListItem
                        key={request.friendshipId}
                        sx={{
                            background: 'rgba(40, 40, 60, 0.6)',
                            border: '1px solid rgba(100, 108, 255, 0.2)',
                            borderRadius: '10px',
                            mb: 1,
                            transition: 'all 0.2s ease',
                            '&:hover': {
                                background: 'rgba(50, 50, 70, 0.7)',
                                borderColor: 'rgba(100, 108, 255, 0.4)',
                                transform: 'translateX(4px)'
                            }
                        }}
                    >
                        <ListItemAvatar>
                            {renderAvatar(request.requester.avatarUrl, request.requester.displayName || request.requester.username)}
                        </ListItemAvatar>
                        <ListItemText
                            primary={
                                <Typography sx={{
                                    color: '#fff',
                                    fontWeight: 600,
                                    fontSize: '0.9375rem'
                                }}>
                                    {request.requester.displayName || request.requester.username}
                                </Typography>
                            }
                            secondary={
                                <Typography sx={{
                                    color: 'rgba(255, 255, 255, 0.6)',
                                    fontSize: '0.8125rem'
                                }}>
                                    @{request.requester.username}
                                </Typography>
                            }
                        />
                        <ListItemSecondaryAction>
                            <Box sx={{display: 'flex', gap: 0.75}}>
                                <IconButton
                                    size="small"
                                    onClick={() => handleAccept(request.friendshipId)}
                                    sx={{
                                        width: 32,
                                        height: 32,
                                        background: 'linear-gradient(135deg, rgba(34, 197, 94, 0.8) 0%, rgba(22, 163, 74, 0.8) 100%)',
                                        border: '1px solid rgba(34, 197, 94, 0.6)',
                                        color: '#fff',
                                        '&:hover': {
                                            background: 'linear-gradient(135deg, rgba(34, 197, 94, 1) 0%, rgba(22, 163, 74, 1) 100%)',
                                            transform: 'scale(1.1)',
                                            boxShadow: '0 4px 12px rgba(34, 197, 94, 0.4)'
                                        }
                                    }}
                                >
                                    <Check fontSize="small"/>
                                </IconButton>
                                <IconButton
                                    size="small"
                                    onClick={() => handleDecline(request.friendshipId)}
                                    sx={{
                                        width: 32,
                                        height: 32,
                                        background: 'linear-gradient(135deg, rgba(239, 68, 68, 0.8) 0%, rgba(220, 38, 38, 0.8) 100%)',
                                        border: '1px solid rgba(239, 68, 68, 0.6)',
                                        color: '#fff',
                                        '&:hover': {
                                            background: 'linear-gradient(135deg, rgba(239, 68, 68, 1) 0%, rgba(220, 38, 38, 1) 100%)',
                                            transform: 'scale(1.1)',
                                            boxShadow: '0 4px 12px rgba(239, 68, 68, 0.4)'
                                        }
                                    }}
                                >
                                    <Close fontSize="small"/>
                                </IconButton>
                            </Box>
                        </ListItemSecondaryAction>
                    </ListItem>
                ))}
            </List>
        );
    };

    const renderAddFriend = () => {
        return (
            <Box sx={{p: 2}}>
                <Box
                    component="form"
                    onSubmit={handleSendRequest}
                    sx={{display: 'flex', gap: 1}}
                >
                    <TextField
                        type="text"
                        placeholder="Enter username..."
                        value={username}
                        onChange={(e) => setUsername(e.target.value)}
                        size="small"
                        fullWidth
                        sx={{
                            '& .MuiOutlinedInput-root': {
                                background: 'rgba(40, 40, 60, 0.8)',
                                color: '#fff',
                                borderRadius: '8px',
                                '& fieldset': {
                                    borderColor: 'rgba(100, 108, 255, 0.3)'
                                },
                                '&:hover fieldset': {
                                    borderColor: 'rgba(100, 108, 255, 0.5)'
                                },
                                '&.Mui-focused fieldset': {
                                    borderColor: 'rgba(100, 108, 255, 0.6)',
                                    borderWidth: '1px'
                                },
                                '&.Mui-focused': {
                                    background: 'rgba(50, 50, 70, 0.9)',
                                    boxShadow: '0 0 0 3px rgba(100, 108, 255, 0.1)'
                                }
                            },
                            '& .MuiOutlinedInput-input': {
                                padding: '10.5px 14px',
                                fontSize: '0.875rem',
                                '&::placeholder': {
                                    color: 'rgba(255, 255, 255, 0.4)',
                                    opacity: 1
                                }
                            }
                        }}
                    />
                    <Button
                        type="submit"
                        variant="contained"
                        disabled={sendRequest.isPending || !username.trim()}
                        sx={{
                            background: 'linear-gradient(135deg, #646cff 0%, #535bf2 100%)',
                            color: 'white',
                            borderRadius: '8px',
                            px: 3,
                            fontSize: '0.875rem',
                            fontWeight: 600,
                            boxShadow: '0 2px 8px rgba(100, 108, 255, 0.3)',
                            textTransform: 'none',
                            '&:hover': {
                                background: 'linear-gradient(135deg, #535bf2 0%, #464ddd 100%)',
                                transform: 'translateY(-1px)',
                                boxShadow: '0 4px 12px rgba(100, 108, 255, 0.4)'
                            },
                            '&:disabled': {
                                opacity: 0.5,
                                background: 'linear-gradient(135deg, #646cff 0%, #535bf2 100%)'
                            }
                        }}
                    >
                        {sendRequest.isPending ? '...' : 'Add'}
                    </Button>
                </Box>
                {error && (
                    <Alert
                        severity="error"
                        sx={{
                            mt: 1.5,
                            background: 'rgba(239, 68, 68, 0.2)',
                            border: '1px solid rgba(239, 68, 68, 0.4)',
                            borderRadius: '8px',
                            color: 'rgba(255, 255, 255, 0.95)',
                            fontSize: '0.8125rem',
                            '& .MuiAlert-icon': {
                                color: 'rgba(255, 255, 255, 0.95)'
                            }
                        }}
                    >
                        {error}
                    </Alert>
                )}
            </Box>
        );
    };

    return (
        <Box sx={{
            display: 'flex',
            flexDirection: 'column',
            height: '100%',
            color: 'rgba(255, 255, 255, 0.9)'
        }}>
            <Tabs
                value={activeTab}
                onChange={(_, newValue) => setActiveTab(newValue)}
                sx={{
                    borderBottom: '2px solid rgba(100, 108, 255, 0.2)',
                    background: 'rgba(30, 30, 45, 0.4)',
                    minHeight: 48,
                    '& .MuiTabs-indicator': {
                        backgroundColor: '#646cff',
                        height: 3
                    },
                    '& .MuiTabs-flexContainer': {
                        height: '100%'
                    }
                }}
            >
                <Tab
                    value="friends"
                    label={
                        <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                            Friends
                            {friends.length > 0 && (
                                <Badge
                                    badgeContent={friends.length}
                                    sx={{
                                        '& .MuiBadge-badge': {
                                            background: 'linear-gradient(135deg, rgba(100, 108, 255, 0.8) 0%, rgba(83, 91, 242, 0.8) 100%)',
                                            color: 'white',
                                            fontWeight: 700,
                                            fontSize: '0.6875rem',
                                            minWidth: 20,
                                            height: 20,
                                            borderRadius: '10px',
                                            boxShadow: '0 2px 4px rgba(0, 0, 0, 0.2)'
                                        }
                                    }}
                                />
                            )}
                        </Box>
                    }
                    sx={{
                        flex: 1,
                        color: 'rgba(255, 255, 255, 0.6)',
                        fontWeight: 600,
                        fontSize: '0.875rem',
                        textTransform: 'none',
                        minHeight: 48,
                        '&:hover': {
                            color: 'rgba(255, 255, 255, 0.9)',
                            background: 'rgba(100, 108, 255, 0.08)'
                        },
                        '&.Mui-selected': {
                            color: '#fff',
                            background: 'rgba(100, 108, 255, 0.12)'
                        }
                    }}
                />
                <Tab
                    value="requests"
                    label={
                        <Box sx={{display: 'flex', alignItems: 'center', gap: 1}}>
                            Requests
                            {pendingRequests.length > 0 && (
                                <Badge
                                    badgeContent={pendingRequests.length}
                                    sx={{
                                        '& .MuiBadge-badge': {
                                            background: 'linear-gradient(135deg, rgba(239, 68, 68, 0.8) 0%, rgba(220, 38, 38, 0.8) 100%)',
                                            color: 'white',
                                            fontWeight: 700,
                                            fontSize: '0.6875rem',
                                            minWidth: 20,
                                            height: 20,
                                            borderRadius: '10px',
                                            boxShadow: '0 2px 4px rgba(0, 0, 0, 0.2)',
                                            animation: 'pulse 2s ease-in-out infinite'
                                        }
                                    }}
                                />
                            )}
                        </Box>
                    }
                    sx={{
                        flex: 1,
                        color: 'rgba(255, 255, 255, 0.6)',
                        fontWeight: 600,
                        fontSize: '0.875rem',
                        textTransform: 'none',
                        minHeight: 48,
                        '&:hover': {
                            color: 'rgba(255, 255, 255, 0.9)',
                            background: 'rgba(100, 108, 255, 0.08)'
                        },
                        '&.Mui-selected': {
                            color: '#fff',
                            background: 'rgba(100, 108, 255, 0.12)'
                        }
                    }}
                />
                <Tab
                    value="add"
                    label="+ Add"
                    sx={{
                        flex: 1,
                        color: 'rgba(255, 255, 255, 0.6)',
                        fontWeight: 600,
                        fontSize: '0.875rem',
                        textTransform: 'none',
                        minHeight: 48,
                        '&:hover': {
                            color: 'rgba(255, 255, 255, 0.9)',
                            background: 'rgba(100, 108, 255, 0.08)'
                        },
                        '&.Mui-selected': {
                            color: '#fff',
                            background: 'rgba(100, 108, 255, 0.12)'
                        }
                    }}
                />
            </Tabs>
            <Box sx={{flex: 1, overflow: 'auto', display: 'flex', flexDirection: 'column'}}>
                {activeTab === 'friends' && renderFriendsList()}
                {activeTab === 'requests' && renderRequests()}
                {activeTab === 'add' && renderAddFriend()}
            </Box>
        </Box>
  );
}

export function GameInfoWindowContent() {
  const { activeGame } = useActiveGame();
  const [rules, setRules] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  useEffect(() => {
    const fetchRules = async () => {
      if (!activeGame?.gameId) {
        setRules(null);
        return;
      }

      setIsLoading(true);
      try {
        const gameRules = await api.getGameRules(activeGame.gameId);
        setRules(gameRules);
      } catch (error) {
        console.error('Failed to fetch game rules:', error);
        setRules(null);
      } finally {
        setIsLoading(false);
      }
    };

    fetchRules();
  }, [activeGame?.gameId]);

  if (!activeGame) {
    return (
      <Box sx={{
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        height: '100%',
        p: 4,
        textAlign: 'center',
        color: 'rgba(255, 255, 255, 0.6)'
      }}>
        <Typography variant="h3" sx={{mb: 1}}>🎮</Typography>
        <Typography variant="body1" sx={{mb: 1, fontWeight: 600}}>Game Info</Typography>
        <Typography variant="body2">
          No active game
          <br />
          Start playing a game to view its information!
        </Typography>
      </Box>
    );
  }

  if (isLoading) {
    return (
      <Box sx={{
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        height: '100%',
        p: 4,
        gap: 2
      }}>
        <CircularProgress size={40} />
        <Typography variant="body2" color="text.secondary">
          Loading game rules...
        </Typography>
      </Box>
    );
  }

  return (
    <Box sx={{
      display: 'flex',
      flexDirection: 'column',
      height: '100%',
      overflow: 'hidden'
    }}>
      <Box sx={{
        p: 2,
        borderBottom: 1,
        borderColor: 'divider',
        bgcolor: 'background.paper'
      }}>
        <Typography variant="h6" sx={{mb: 0.5}}>
          {activeGame.gameName}
        </Typography>
        <Typography variant="caption" color="text.secondary">
          Game Rules
        </Typography>
      </Box>
      
      <Box sx={{
        flex: 1,
        overflow: 'auto',
        p: 3
      }}>
        {rules ? (
          <MarkdownRenderer content={rules} />
        ) : (
          <Box sx={{
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            height: '100%',
            textAlign: 'center',
            color: 'text.secondary'
          }}>
            <Typography variant="h4" sx={{mb: 1}}>📋</Typography>
            <Typography variant="body2">
              No rules available for this game
            </Typography>
          </Box>
        )}
      </Box>
    </Box>
  );
}
