import React from 'react';
import { useAuth } from '../context/AuthContext';

export const Navbar: React.FC = () => {
    const { authenticated, user, login, logout, isAdmin, isPlayer } = useAuth();

    return (
        <nav className="navbar">
            <div className="navbar-brand">
                <h1>Board Game Platform</h1>
            </div>

            <div className="navbar-menu">
                {authenticated ? (
                    <>
                        <span>Welcome, {user?.firstName || user?.username}!</span>

                        {isPlayer() && (
                            <>
                                <a href="/games">Games</a>
                                <a href="/lobby">Lobby</a>
                                <a href="/profile">Profile</a>
                                <a href="/friends">Friends</a>
                            </>
                        )}

                        {isAdmin() && (
                            <a href="/admin">Admin Dashboard</a>
                        )}

                        <button onClick={logout}>Logout</button>
                    </>
                ) : (
                    <button onClick={login}>Login</button>
                )}
            </div>
        </nav>
    );
};