import { useState, useEffect } from 'react'
import { useAuth } from './context/AuthContext'
import { GameCatalog } from './components/gameCatalog/GameCatalog'
import { GameRegistrationForm } from './components/admin/GameRegistrationForm'
import { ProfileView } from './components/profile/ProfileView.tsx'
import LobbyPage from './pages/Lobby'
import ChatPage from './pages/ChatPage'
import { useProfile } from './hooks'
import { Overlay, GameHost } from './components/overlay'
import { useOverlay } from './context/OverlayContext'
import { useActiveGame } from './context/ActiveGameContext'
import './App.css'

type View = 'games' | 'register' | 'store' | 'friends' | 'lobby' | 'profile' | 'chat';

function App() {
  const { authenticated, user, login, logout, isAdmin } = useAuth()
  const { openOverlay } = useOverlay()
  const { activeGame, isGameActive, exitGame } = useActiveGame()
  const getInitialView = (): View => {
    const path = window.location.pathname;
    if (path.startsWith('/profile')) return 'profile';
    return 'games';
  };
  const [currentView, setCurrentView] = useState<View>(getInitialView);
  const [selectedGameId, setSelectedGameId] = useState<string | null>(null);
  const { data: profile } = useProfile();

  useEffect(() => {
    const handler = (e: Event) => {
      const detail = (e as CustomEvent).detail as View | undefined;
      if (!detail) return;
      const allowed: View[] = ['games', 'register', 'store', 'friends', 'lobby', 'profile', 'chat'];
      if (allowed.includes(detail)) {
        setCurrentView(detail);
      }
    };

    window.addEventListener('navigate', handler as EventListener);

    return () => window.removeEventListener('navigate', handler as EventListener);
  }, []);

  const handleGameSelect = (gameId: string) => {
    setSelectedGameId(gameId);
    setCurrentView('lobby');
  };

  const handleBackToGames = () => {
    setSelectedGameId(null);
    setCurrentView('games');
  };

  if (isGameActive && activeGame) {
    return (
      <GameHost
        gameUrl={activeGame.gameUrl}
        lobbyId={activeGame.lobbyId}
        gameName={activeGame.gameName}
        gameId={activeGame.gameId}
        participantIds={activeGame.participantIds}
        maxPlayers={activeGame.maxPlayers}
        onExit={exitGame}
      />
    );
  }

  if (!authenticated) {
    return (
      <div className="login-container">
        <div className="login-card card">
          <h1>🎮 Arc Platform</h1>
          <p>Board Game Platform</p>
          <button onClick={login} className="btn-primary">
            🔐 Login with Keycloak
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="app-layout">
      <Overlay />
      
      <aside className="app-sidebar">
        <div className="app-sidebar__header">
          <h2>≡ My dashboard</h2>
        </div>
        
        <nav className="app-sidebar__nav">
          <div 
            className={`nav-item ${currentView === 'games' ? 'active' : ''}`}
            onClick={() => setCurrentView('games')}
          >
            🎮 Game Catalog
          </div>
          
          {isAdmin() && (
            <div 
              className={`nav-item ${currentView === 'register' ? 'active' : ''}`}
              onClick={() => setCurrentView('register')}
            >
              ➕ Register Game
            </div>
          )}
          
          <div 
            className={`nav-item ${currentView === 'store' ? 'active' : ''}`}
            onClick={() => setCurrentView('store')}
          >
            🏪 Store
          </div>
          
          <div 
            className={`nav-item ${currentView === 'friends' ? 'active' : ''}`}
            onClick={() => setCurrentView('friends')}
          >
            👥 Friends
          </div>
          
          <div 
            className={`nav-item ${currentView === 'chat' ? 'active' : ''}`}
            onClick={() => setCurrentView('chat')}
          >
            💬 Chat
          </div>
          
          <div 
            className={`nav-item ${currentView === 'profile' ? 'active' : ''}`}
            onClick={() => setCurrentView('profile')}
          >
            👤 Profile
          </div>
        </nav>
      </aside>

      <main className="app-main">
        <header className="app-header">
          <div className="app-header__search">
            <input 
              type="search" 
              placeholder="🔍 Search..." 
              className="search-input"
            />
          </div>
          
          <div className="app-header__actions">
            <button
              className="overlay-hint-btn"
              onClick={openOverlay}
              title="Open Overlay (Shift+Tab)"
            >
              ⌨️ Shift+Tab
            </button>
            
            <button
              className="user-menu"
              onClick={() => setCurrentView('profile')}
              aria-label="Open profile"
            >
              {profile?.avatarUrl ? (
                <img 
                  className="user-menu__avatar-img" 
                  src={profile.avatarUrl} 
                  alt="Profile"
                />
              ) : (
                <div className="user-menu__avatar">
                  {user?.firstName?.[0] || user?.username?.[0] || 'U'}
                </div>
              )}
              <span className="user-menu__name">
                {profile?.displayName || user?.firstName || user?.username || 'User'}
              </span>
            </button>

            <button onClick={logout} className="btn-danger">
              Logout
            </button>
          </div>
        </header>

        <div className="app-content">
          {currentView === 'games' && <GameCatalog onGameSelect={handleGameSelect} />}
          {currentView === 'lobby' && selectedGameId && (
            <LobbyPage gameId={selectedGameId} onBack={handleBackToGames} />
          )}
          {currentView === 'register' && isAdmin() && <GameRegistrationForm />}
          {currentView === 'store' && (
            <div className="card">
              <h2>Store</h2>
              <p>Store coming soon...</p>
            </div>
          )}
          {currentView === 'friends' && (
            <div className="card">
              <h2>Friends</h2>
              <p>Friends list coming soon...</p>
            </div>
          )}
          {currentView === 'chat' && <ChatPage />}
          {currentView === 'profile' && <ProfileView />}
        </div>
      </main>
    </div>
  )
}

export default App
