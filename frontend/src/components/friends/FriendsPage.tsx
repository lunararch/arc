import {useEffect, useState} from 'react';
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
} from '../../hooks';
import {api} from '../../services/api';
import type {FriendRequest, FriendWithProfile, SentFriendRequest} from '../../types/friends';
import '../../styles/friends.css';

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

    const debouncedSearchQuery = useDebounce(searchQuery, 300);

    const {data: friends = [], isLoading: loadingFriends} = useFriends();
    const {data: pendingRequests = [], isLoading: loadingPending} = usePendingRequests();
    const {data: sentRequests = [], isLoading: loadingSent} = useSentRequests();

    const sendRequest = useSendFriendRequestByUsername();
    const acceptRequest = useAcceptFriendRequest();
    const declineRequest = useDeclineFriendRequest();
    const cancelRequest = useCancelFriendRequest();
    const removeFriend = useRemoveFriend();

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
                setSearchResults(results);
            } catch (error) {
                setSearchError('Failed to search users');
                setSearchResults([]);
            } finally {
                setIsSearching(false);
            }
        };

        searchUsers();
    }, [debouncedSearchQuery]);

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

    const handleAccept = async (friendshipId: string) => {
        try {
            await acceptRequest.mutateAsync(friendshipId);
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

    const renderAvatar = (avatarUrl: string | null | undefined, name: string) => {
        if (avatarUrl) {
            return <img className="friends-avatar-img" src={avatarUrl} alt={name}/>;
        }
        return (
            <div className="friends-avatar">
                {name.charAt(0).toUpperCase()}
            </div>
        );
    };

    const renderFriendsList = () => {
        if (loadingFriends) {
            return <div className="friends-loading">Loading friends...</div>;
        }

        if (friends.length === 0) {
            return (
                <div className="friends-empty">
                    <span className="friends-empty-icon">👥</span>
                    <p>You don't have any friends yet.</p>
                    <p className="friends-empty-hint">Search for users to add them as friends!</p>
                </div>
            );
        }

        return (
            <div className="friends-list">
                {friends.map((friend: FriendWithProfile) => (
                    <div key={friend.friendshipId} className="friend-card">
                        <div className="friend-info">
                            {renderAvatar(friend.friend.avatarUrl, friend.friend.displayName || friend.friend.username)}
                            <div className="friend-details">
                                <span
                                    className="friend-name">{friend.friend.displayName || friend.friend.username}</span>
                                <span className="friend-username">@{friend.friend.username}</span>
                            </div>
                        </div>
                        <div className="friend-actions">
                            <button
                                className="btn-danger btn-sm"
                                onClick={() => handleRemove(friend.friendshipId)}
                                disabled={removeFriend.isPending}
                            >
                                Remove
                            </button>
                        </div>
                    </div>
                ))}
            </div>
        );
    };

    const renderPendingRequests = () => {
        if (loadingPending) {
            return <div className="friends-loading">Loading requests...</div>;
        }

        if (pendingRequests.length === 0) {
            return (
                <div className="friends-empty">
                    <span className="friends-empty-icon">📨</span>
                    <p>No pending friend requests.</p>
                </div>
            );
        }

        return (
            <div className="friends-list">
                {pendingRequests.map((request: FriendRequest) => (
                    <div key={request.friendshipId} className="friend-card">
                        <div className="friend-info">
                            {renderAvatar(request.requester.avatarUrl, request.requester.displayName || request.requester.username)}
                            <div className="friend-details">
                                <span
                                    className="friend-name">{request.requester.displayName || request.requester.username}</span>
                                <span className="friend-username">@{request.requester.username}</span>
                            </div>
                        </div>
                        <div className="friend-actions">
                            <button
                                className="btn-primary btn-sm"
                                onClick={() => handleAccept(request.friendshipId)}
                                disabled={acceptRequest.isPending}
                            >
                                Accept
                            </button>
                            <button
                                className="btn-secondary btn-sm"
                                onClick={() => handleDecline(request.friendshipId)}
                                disabled={declineRequest.isPending}
                            >
                                Decline
                            </button>
                        </div>
                    </div>
                ))}
            </div>
        );
    };

    const renderSentRequests = () => {
        if (loadingSent) {
            return <div className="friends-loading">Loading sent requests...</div>;
        }

        if (sentRequests.length === 0) {
            return (
                <div className="friends-empty">
                    <span className="friends-empty-icon">📤</span>
                    <p>No sent friend requests.</p>
                </div>
            );
        }

        return (
            <div className="friends-list">
                {sentRequests.map((request: SentFriendRequest) => (
                    <div key={request.friendshipId} className="friend-card">
                        <div className="friend-info">
                            {renderAvatar(request.addressee.avatarUrl, request.addressee.displayName || request.addressee.username)}
                            <div className="friend-details">
                                <span
                                    className="friend-name">{request.addressee.displayName || request.addressee.username}</span>
                                <span className="friend-username">@{request.addressee.username}</span>
                            </div>
                        </div>
                        <div className="friend-actions">
                            <span className="request-status pending">Pending</span>
                            <button
                                className="btn-secondary btn-sm"
                                onClick={() => handleCancel(request.friendshipId)}
                                disabled={cancelRequest.isPending}
                            >
                                Cancel
                            </button>
                        </div>
                    </div>
                ))}
            </div>
        );
    };

    const renderSearch = () => {
        return (
            <div className="friends-search-container">
                <form onSubmit={handleSearchSubmit} className="friends-search-form">
                    <input
                        type="text"
                        className="friends-search-input"
                        placeholder="Search by username..."
                        value={searchQuery}
                        onChange={(e) => setSearchQuery(e.target.value)}
                    />
                    <button
                        type="submit"
                        className="btn-primary"
                        disabled={isSearching || searchQuery.length < 2}
                    >
                        {isSearching ? 'Searching...' : 'Search'}
                    </button>
                </form>

                {searchError && (
                    <div className="friends-error">{searchError}</div>
                )}

                {searchResults.length > 0 && (
                    <div className="friends-list">
                        {searchResults.map((user) => (
                            <div key={user.id} className="friend-card">
                                <div className="friend-info">
                                    {renderAvatar(user.avatarUrl, user.displayName || user.username)}
                                    <div className="friend-details">
                                        <span className="friend-name">{user.displayName || user.username}</span>
                                        <span className="friend-username">@{user.username}</span>
                                    </div>
                                </div>
                                <div className="friend-actions">
                                    <button
                                        className="btn-primary btn-sm"
                                        onClick={() => handleSendRequest(user.username)}
                                        disabled={sendRequest.isPending}
                                    >
                                        {sendRequest.isPending ? 'Sending...' : 'Add Friend'}
                                    </button>
                                </div>
                            </div>
                        ))}
                    </div>
                )}

                {searchQuery.length >= 2 && !isSearching && searchResults.length === 0 && !searchError && (
                    <div className="friends-empty">
                        <span className="friends-empty-icon">🔍</span>
                        <p>No users found matching "{searchQuery}"</p>
                    </div>
                )}
            </div>
        );
    };

    return (
        <div className="friends-page">
            <div className="friends-header">
                <h1>👥 Friends</h1>
            </div>

            <div className="friends-tabs">
                <button
                    className={`friends-tab ${activeTab === 'friends' ? 'active' : ''}`}
                    onClick={() => setActiveTab('friends')}
                >
                    Friends {friends.length > 0 && <span className="tab-badge">{friends.length}</span>}
                </button>
                <button
                    className={`friends-tab ${activeTab === 'requests' ? 'active' : ''}`}
                    onClick={() => setActiveTab('requests')}
                >
                    Requests {pendingRequests.length > 0 &&
                    <span className="tab-badge alert">{pendingRequests.length}</span>}
                </button>
                <button
                    className={`friends-tab ${activeTab === 'sent' ? 'active' : ''}`}
                    onClick={() => setActiveTab('sent')}
                >
                    Sent {sentRequests.length > 0 && <span className="tab-badge">{sentRequests.length}</span>}
                </button>
                <button
                    className={`friends-tab ${activeTab === 'search' ? 'active' : ''}`}
                    onClick={() => setActiveTab('search')}
                >
                    🔍 Find Friends
                </button>
            </div>

            <div className="friends-content">
                {activeTab === 'friends' && renderFriendsList()}
                {activeTab === 'requests' && renderPendingRequests()}
                {activeTab === 'sent' && renderSentRequests()}
                {activeTab === 'search' && renderSearch()}
            </div>
        </div>
    );
}
