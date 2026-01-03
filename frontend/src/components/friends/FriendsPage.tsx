import React, {useEffect, useState} from 'react';
import {
    Alert,
    Avatar,
    Badge,
    Box,
    Button,
    Chip,
    CircularProgress,
    List,
    ListItem,
    ListItemAvatar,
    ListItemText,
    Paper,
    Stack,
    Tab,
    Tabs,
    TextField,
    Typography
} from '@mui/material';
import {PersonAdd, Search} from '@mui/icons-material';
import {
    useAcceptFriendRequest,
    useCancelFriendRequest,
    useDebounce,
    useDeclineFriendRequest,
    useFriends,
    usePendingRequests,
    useRemoveFriend,
    useSendFriendRequestByUsername,
    useSentRequests,
    useNotifyFriendRequestAccepted,
} from '../../hooks';
import {api} from '../../services/api';
import type {FriendRequest, FriendWithProfile, SentFriendRequest} from '../../types/friends';
import {UserProfilePopup} from '../common/UserProfilePopup';

type TabType = 'friends' | 'requests' | 'sent' | 'search';

interface UserSearchResult {
    id: string;
    username: string;
    displayName?: string;
    display_name?: string;
    avatarUrl?: string;
}

export function FriendsPage() {
    const [activeTab, setActiveTab] = useState<TabType>('friends');
    const [searchQuery, setSearchQuery] = useState('');
    const [searchResults, setSearchResults] = useState<UserSearchResult[]>([]);
    const [isSearching, setIsSearching] = useState(false);
    const [searchError, setSearchError] = useState<string | null>(null);

    const [popupAnchor, setPopupAnchor] = useState<HTMLElement | null>(null);
    const [popupProfileId, setPopupProfileId] = useState<string | null>(null);

    const debouncedSearchQuery = useDebounce(searchQuery, 300);

    const {data: friends = [], isLoading: loadingFriends} = useFriends();
    const {data: pendingRequests = [], isLoading: loadingPending} = usePendingRequests();
    const {data: sentRequests = [], isLoading: loadingSent} = useSentRequests();

    const sendRequest = useSendFriendRequestByUsername();
    const acceptRequest = useAcceptFriendRequest();
    const declineRequest = useDeclineFriendRequest();
    const cancelRequest = useCancelFriendRequest();
    const removeFriend = useRemoveFriend();
    const notifyFriendAccepted = useNotifyFriendRequestAccepted();

    useEffect(() => {
        const searchUsers = async () => {
            if (!debouncedSearchQuery.trim() || debouncedSearchQuery.length < 2) {
                setSearchResults([]);
                return;
            }

            setIsSearching(true);
            setSearchError(null);

            try {
                const results = await api.searchUsers(debouncedSearchQuery, 10);
                
                const friendIds = new Set(friends.map(f => f.friend.id));
                const pendingIds = new Set(pendingRequests.map(r => r.requester.id));
                const sentIds = new Set(sentRequests.map(r => r.addressee.id));
                
                const filteredResults = results.filter(user => 
                    !friendIds.has(user.id) && 
                    !pendingIds.has(user.id) && 
                    !sentIds.has(user.id)
                );
                
                setSearchResults(filteredResults);
            } catch (error) {
                setSearchError('Failed to search users');
                setSearchResults([]);
            } finally {
                setIsSearching(false);
            }
        };

        searchUsers();
    }, [debouncedSearchQuery, friends, pendingRequests, sentRequests]);

    const handleSearchSubmit = (e: React.FormEvent) => {
        e.preventDefault();
    };

    const handleSendRequest = async (username: string) => {
        try {
            await sendRequest.mutateAsync(username);
            setSearchResults(prev => prev.filter(u => u.username !== username));
        } catch (error) {
            console.error('Failed to send friend request:', error);
        }
    };

    const handleAccept = async (friendshipId: string, requesterUsername?: string, requesterAvatarUrl?: string) => {
        try {
            await acceptRequest.mutateAsync(friendshipId);
            if (requesterUsername) {
                notifyFriendAccepted(requesterUsername, requesterAvatarUrl);
            }
        } catch (error) {
            console.error('Failed to accept friend request:', error);
        }
    };

    const handleDecline = async (friendshipId: string) => {
        try {
            await declineRequest.mutateAsync(friendshipId);
        } catch (error) {
            console.error('Failed to decline friend request:', error);
        }
    };

    const handleCancel = async (friendshipId: string) => {
        try {
            await cancelRequest.mutateAsync(friendshipId);
        } catch (error) {
            console.error('Failed to cancel friend request:', error);
        }
    };

    const handleRemove = async (friendshipId: string) => {
        if (!window.confirm('Are you sure you want to remove this friend?')) {
            return;
        }
        try {
            await removeFriend.mutateAsync(friendshipId);
        } catch (error) {
            console.error('Failed to remove friend:', error);
        }
    };

    const handleNameClick = (event: React.MouseEvent<HTMLElement>, profileId: string) => {
        event.stopPropagation();
        setPopupAnchor(event.currentTarget);
        setPopupProfileId(profileId);
    };

    const handleClosePopup = () => {
        setPopupAnchor(null);
        setPopupProfileId(null);
    };

    const handleViewProfile = (profileId: string) => {
        window.dispatchEvent(new CustomEvent('viewProfile', {detail: profileId}));
    };

    const renderAvatar = (avatarUrl: string | null | undefined, name: string) => {
        return (
            <Avatar src={avatarUrl || undefined}>
                {name.charAt(0).toUpperCase()}
            </Avatar>
        );
    };

    const renderFriendsList = () => {
        if (loadingFriends) {
            return (
                <Box sx={{display: 'flex', justifyContent: 'center', py: 4}}>
                    <CircularProgress/>
                </Box>
            );
        }

        if (friends.length === 0) {
            return (
                <Box sx={{textAlign: 'center', py: 8}}>
                    <Typography variant="h3" gutterBottom>👥</Typography>
                    <Typography color="text.secondary" gutterBottom>
                        You don't have any friends yet.
                    </Typography>
                    <Typography variant="caption" color="text.disabled">
                        Search for users to add them as friends!
                    </Typography>
                </Box>
            );
        }

        return (
            <List>
                {friends.map((friend: FriendWithProfile) => (
                    <ListItem
                        key={friend.friendshipId}
                        secondaryAction={
                            <Button
                                color="error"
                                variant="outlined"
                                size="small"
                                onClick={() => handleRemove(friend.friendshipId)}
                                disabled={removeFriend.isPending}
                            >
                                Remove
                            </Button>
                        }
                        sx={{borderBottom: 1, borderColor: 'divider'}}
                    >
                        <ListItemAvatar>
                            {renderAvatar(friend.friend.avatarUrl, friend.friend.displayName || friend.friend.username)}
                        </ListItemAvatar>
                        <ListItemText
                            primary={
                                <Typography
                                    component="span"
                                    sx={{
                                        cursor: 'pointer',
                                        '&:hover': {textDecoration: 'underline'},
                                    }}
                                    onClick={(e) => handleNameClick(e, friend.friend.id)}
                                >
                                    {friend.friend.displayName || friend.friend.username}
                                </Typography>
                            }
                            secondary={`@${friend.friend.username}`}
                        />
                    </ListItem>
                ))}
            </List>
        );
    };

    const renderPendingRequests = () => {
        if (loadingPending) {
            return (
                <Box sx={{display: 'flex', justifyContent: 'center', py: 4}}>
                    <CircularProgress/>
                </Box>
            );
        }

        if (pendingRequests.length === 0) {
            return (
                <Box sx={{textAlign: 'center', py: 8}}>
                    <Typography variant="h3" gutterBottom>📨</Typography>
                    <Typography color="text.secondary">No pending friend requests.</Typography>
                </Box>
            );
        }

        return (
            <List>
                {pendingRequests.map((request: FriendRequest) => (
                    <ListItem
                        key={request.friendshipId}
                        secondaryAction={
                            <Stack direction="row" spacing={1}>
                                <Button
                                    variant="contained"
                                    size="small"
                                    onClick={() => handleAccept(
                                        request.friendshipId,
                                        request.requester.displayName || request.requester.username,
                                        request.requester.avatarUrl || undefined
                                    )}
                                    disabled={acceptRequest.isPending}
                                >
                                    Accept
                                </Button>
                                <Button
                                    variant="outlined"
                                    size="small"
                                    onClick={() => handleDecline(request.friendshipId)}
                                    disabled={declineRequest.isPending}
                                >
                                    Decline
                                </Button>
                            </Stack>
                        }
                        sx={{borderBottom: 1, borderColor: 'divider'}}
                    >
                        <ListItemAvatar>
                            {renderAvatar(request.requester.avatarUrl, request.requester.displayName || request.requester.username)}
                        </ListItemAvatar>
                        <ListItemText
                            primary={request.requester.displayName || request.requester.username}
                            secondary={`@${request.requester.username}`}
                        />
                    </ListItem>
                ))}
            </List>
        );
    };

    const renderSentRequests = () => {
        if (loadingSent) {
            return (
                <Box sx={{display: 'flex', justifyContent: 'center', py: 4}}>
                    <CircularProgress/>
                </Box>
            );
        }

        if (sentRequests.length === 0) {
            return (
                <Box sx={{textAlign: 'center', py: 8}}>
                    <Typography variant="h3" gutterBottom>📤</Typography>
                    <Typography color="text.secondary">No sent friend requests.</Typography>
                </Box>
            );
        }

        return (
            <List>
                {sentRequests.map((request: SentFriendRequest) => (
                    <ListItem
                        key={request.friendshipId}
                        secondaryAction={
                            <Stack direction="row" spacing={1} alignItems="center">
                                <Chip label="Pending" size="small" color="warning"/>
                                <Button
                                    variant="outlined"
                                    size="small"
                                    onClick={() => handleCancel(request.friendshipId)}
                                    disabled={cancelRequest.isPending}
                                >
                                    Cancel
                                </Button>
                            </Stack>
                        }
                        sx={{borderBottom: 1, borderColor: 'divider'}}
                    >
                        <ListItemAvatar>
                            {renderAvatar(request.addressee.avatarUrl, request.addressee.displayName || request.addressee.username)}
                        </ListItemAvatar>
                        <ListItemText
                            primary={request.addressee.displayName || request.addressee.username}
                            secondary={`@${request.addressee.username}`}
                        />
                    </ListItem>
                ))}
            </List>
        );
    };

    const renderSearch = () => {
        return (
            <Stack spacing={3}>
                <Box component="form" onSubmit={handleSearchSubmit}>
                    <TextField
                        fullWidth
                        placeholder="Search by username..."
                        value={searchQuery}
                        onChange={(e) => setSearchQuery(e.target.value)}
                        InputProps={{
                            startAdornment: <Search sx={{mr: 1, color: 'text.disabled'}}/>,
                            endAdornment: (
                                <Button
                                    type="submit"
                                    disabled={isSearching || searchQuery.length < 2}
                                >
                                    {isSearching ? 'Searching...' : 'Search'}
                                </Button>
                            )
                        }}
                    />
                </Box>

                {searchError && (
                    <Alert severity="error">{searchError}</Alert>
                )}

                {searchResults.length > 0 && (
                    <List>
                        {searchResults.map((user) => (
                            <ListItem
                                key={user.id}
                                secondaryAction={
                                    <Button
                                        variant="contained"
                                        size="small"
                                        startIcon={<PersonAdd/>}
                                        onClick={() => handleSendRequest(user.username)}
                                        disabled={sendRequest.isPending}
                                    >
                                        {sendRequest.isPending ? 'Sending...' : 'Add Friend'}
                                    </Button>
                                }
                                sx={{borderBottom: 1, borderColor: 'divider'}}
                            >
                                <ListItemAvatar>
                                    {renderAvatar(user.avatarUrl, user.displayName || user.username)}
                                </ListItemAvatar>
                                <ListItemText
                                    primary={user.displayName || user.username}
                                    secondary={`@${user.username}`}
                                />
                            </ListItem>
                        ))}
                    </List>
                )}

                {searchQuery.length >= 2 && !isSearching && searchResults.length === 0 && !searchError && (
                    <Box sx={{textAlign: 'center', py: 8}}>
                        <Typography variant="h3" gutterBottom>🔍</Typography>
                        <Typography color="text.secondary">
                            No users found matching "{searchQuery}"
                        </Typography>
                    </Box>
                )}
            </Stack>
        );
    };

    return (
        <Box sx={{p: 3}}>
            <Box sx={{
                display: 'flex', 
                alignItems: 'center', 
                gap: 2, 
                mb: 4,
                pb: 3,
                borderBottom: '1px solid rgba(192, 132, 252, 0.15)',
            }}>
                <Box sx={{
                    width: 50,
                    height: 50,
                    borderRadius: 2,
                    background: 'linear-gradient(135deg, #38BDF8 0%, #0EA5E9 100%)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    boxShadow: '0 8px 25px rgba(56, 189, 248, 0.3)',
                }}>
                    <Typography sx={{ fontSize: '1.5rem' }}>👥</Typography>
                </Box>
                <Typography 
                    variant="h4" 
                    sx={{
                        background: 'linear-gradient(135deg, #38BDF8 0%, #C084FC 100%)',
                        backgroundClip: 'text',
                        WebkitBackgroundClip: 'text',
                        WebkitTextFillColor: 'transparent',
                        fontWeight: 700,
                    }}
                >
                    Friends
                </Typography>
            </Box>

            <Paper sx={{
                background: 'linear-gradient(135deg, rgba(56, 189, 248, 0.06) 0%, rgba(192, 132, 252, 0.04) 100%)',
                backdropFilter: 'blur(12px)',
                border: '1px solid rgba(56, 189, 248, 0.2)',
                borderRadius: 3,
                overflow: 'hidden',
            }}>
                <Tabs
                    value={activeTab}
                    onChange={(_, value) => setActiveTab(value)}
                    sx={{
                        borderBottom: 1, 
                        borderColor: 'rgba(192, 132, 252, 0.15)',
                        '& .MuiTab-root': {
                            minHeight: 56,
                        },
                    }}
                >
                    <Tab
                        label={
                            <Badge badgeContent={friends.length} color="primary" max={99}>
                                Friends
                            </Badge>
                        }
                        value="friends"
                    />
                    <Tab
                        label={
                            <Badge badgeContent={pendingRequests.length} color="error" max={99}>
                                Requests
                            </Badge>
                        }
                        value="requests"
                    />
                    <Tab
                        label={
                            <Badge badgeContent={sentRequests.length} color="default" max={99}>
                                Sent
                            </Badge>
                        }
                        value="sent"
                    />
                    <Tab label="🔍 Find Friends" value="search"/>
                </Tabs>

                <Box sx={{p: 3}}>
                    {activeTab === 'friends' && renderFriendsList()}
                    {activeTab === 'requests' && renderPendingRequests()}
                    {activeTab === 'sent' && renderSentRequests()}
                    {activeTab === 'search' && renderSearch()}
                </Box>
            </Paper>

            {popupProfileId && (
                <UserProfilePopup
                    profileId={popupProfileId}
                    anchorEl={popupAnchor}
                    onClose={handleClosePopup}
                    onViewProfile={handleViewProfile}
                />
            )}
        </Box>
    );
}
