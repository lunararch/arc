import { useState } from 'react'
import { useAuth } from './context/AuthContext'
import reactLogo from './assets/react.svg'
import viteLogo from '/vite.svg'
import './App.css'

function App() {
  const [count, setCount] = useState(0)
  const { authenticated, user, login, logout, isAdmin, isPlayer } = useAuth()

  return (
    <>
      <div>
        <a href="https://vite.dev" target="_blank">
          <img src={viteLogo} className="logo" alt="Vite logo" />
        </a>
        <a href="https://react.dev" target="_blank">
          <img src={reactLogo} className="logo react" alt="React logo" />
        </a>
      </div>
      <h1>Board Game Platform - Arc</h1>
      
      {/* Authentication Section */}
      <div className="card" style={{ marginBottom: '20px' }}>
        {!authenticated ? (
          <div>
            <h2>Welcome! Please login</h2>
            <button onClick={login} style={{ padding: '10px 20px', fontSize: '16px' }}>
              🔐 Login with Keycloak
            </button>
          </div>
        ) : (
          <div>
            <h2>Welcome, {user?.firstName || user?.username || 'User'}! 👋</h2>
            <p>Email: {user?.email}</p>
            <p>
              Roles: 
              {isPlayer() && <span style={{ color: 'green' }}> Player ✓</span>}
              {isAdmin() && <span style={{ color: 'blue' }}> Admin ✓</span>}
            </p>
            <button onClick={logout} style={{ padding: '10px 20px', fontSize: '16px', backgroundColor: '#d9534f' }}>
              🚪 Logout
            </button>
          </div>
        )}
      </div>

      {/* Only show this if authenticated */}
      {authenticated && (
        <div className="card">
          <button onClick={() => setCount((count) => count + 1)}>
            count is {count}
          </button>
          <p>
            Edit <code>src/App.tsx</code> and save to test HMR
          </p>
        </div>
      )}

      {!authenticated && (
        <p className="read-the-docs">
          You need to login to access the platform features
        </p>
      )}
    </>
  )
}

export default App
