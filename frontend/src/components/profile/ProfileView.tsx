import { useState } from 'react';
import { useProfile, useUpdateProfile } from '../../hooks';
import '../../styles/profile.css';

export const ProfileView = () => {
    const { data: profile, isLoading, error } = useProfile();
    const { mutateAsync: updateProfile, isPending: saving } = useUpdateProfile();
    const [isEditing, setIsEditing] = useState(false);
    const [editData, setEditData] = useState({ displayName: '', avatarUrl: '', bio: '' });

    if (isLoading) return <div className="profile-container"><div className="card loading">Loading...</div></div>;
    if (error) return <div className="profile-container"><div className="card error-card"><h2>Error</h2><p>{error.message}</p></div></div>;
    if (!profile) return null;

    if (isEditing) {
        return (
            <div className="profile-container">
                <div className="card profile-card">
                    <h2>Edit Profile</h2>
                    <div className="profile-edit-form">
                        <div className="form-group">
                            <label>Display Name</label>
                            <input
                                className="form-input"
                                value={editData.displayName}
                                onChange={(e) => setEditData({ ...editData, displayName: e.target.value })}
                            />
                        </div>
                        <div className="form-group">
                            <label>Avatar URL</label>
                            <input
                                className="form-input"
                                value={editData.avatarUrl}
                                onChange={(e) => setEditData({ ...editData, avatarUrl: e.target.value })}
                            />
                        </div>
                        <div className="form-group">
                            <label>Bio</label>
                            <textarea
                                className="form-textarea"
                                value={editData.bio}
                                onChange={(e) => setEditData({ ...editData, bio: e.target.value })}
                                rows={4}
                            />
                        </div>
                        <div className="profile-actions">
                            <button className="btn-secondary" onClick={() => setIsEditing(false)} disabled={saving}>Cancel</button>
                            <button className="btn-primary" onClick={async () => { await updateProfile(editData); setIsEditing(false); }} disabled={saving}>
                                {saving ? 'Saving...' : 'Save'}
                            </button>
                        </div>
                    </div>
                </div>
            </div>
        );
    }

    return (
        <div className="profile-container">
            <div className="card profile-card">
                <div className="profile-header">
                    {profile.avatarUrl ? (
                        <img className="profile-avatar-img" src={profile.avatarUrl} alt="Profile" />
                    ) : (
                        <div className="profile-avatar">{profile.username[0].toUpperCase()}</div>
                    )}
                    <div className="profile-header-info">
                        <h1>{profile.displayName || profile.username}</h1>
                        <p className="profile-username">@{profile.username}</p>
                    </div>
                </div>

                <div className="profile-details">
                    <div className="profile-detail-item">
                        <span className="detail-label">Username</span>
                        <span className="detail-value">{profile.username}</span>
                    </div>
                    <div className="profile-detail-item">
                        <span className="detail-label">Email</span>
                        <span className="detail-value">{profile.email}</span>
                    </div>
                    {profile.firstName && (
                        <div className="profile-detail-item">
                            <span className="detail-label">First Name</span>
                            <span className="detail-value">{profile.firstName}</span>
                        </div>
                    )}
                    {profile.lastName && (
                        <div className="profile-detail-item">
                            <span className="detail-label">Last Name</span>
                            <span className="detail-value">{profile.lastName}</span>
                        </div>
                    )}
                    <div className="profile-detail-item">
                        <span className="detail-label">Display Name</span>
                        <span className="detail-value">{profile.displayName || profile.username}</span>
                    </div>
                    <div className="profile-detail-item">
                        <span className="detail-label">Avatar URL</span>
                        <span className="detail-value">{profile.avatarUrl || 'Not set'}</span>
                    </div>
                    <div className="profile-detail-item">
                        <span className="detail-label">Bio</span>
                        <span className="detail-value">{profile.bio || 'No bio'}</span>
                    </div>
                </div>

                <button className="btn-primary" onClick={() => { 
                    setEditData({ displayName: profile.displayName || '', avatarUrl: profile.avatarUrl || '', bio: profile.bio || '' });
                    setIsEditing(true);
                }}>Edit Profile</button>
            </div>
        </div>
    );
};
