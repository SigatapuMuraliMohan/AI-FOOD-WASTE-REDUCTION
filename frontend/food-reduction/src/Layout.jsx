import { useState } from 'react'
import { Outlet, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from './AuthContext.jsx'

const NAV = [
  { path: '/dashboard',  label: 'Dashboard',  icon: '📊' },
  { path: '/inventory',  label: 'Inventory',  icon: '🥦' },
  { path: '/recipes',    label: 'Recipes',    icon: '👨‍🍳' },
  { path: '/prediction', label: 'Prediction', icon: '🔮' },
  { path: '/waste',      label: 'Waste Log',  icon: '📉' },
]

export default function Layout() {
  const { user, logout } = useAuth()
  const navigate         = useNavigate()
  const [collapsed, setCollapsed] = useState(false)

  const handleLogout = () => { logout(); navigate('/login') }

  return (
    <div className={`layout ${collapsed ? 'collapsed' : ''}`}>
      <aside className="sidebar">

        <div className="sidebar-header">
          <div className="logo">
            <span className="logo-icon">🌿</span>
            {!collapsed && <span className="logo-text">FoodGuard AI</span>}
          </div>
          <button className="collapse-btn" onClick={() => setCollapsed(!collapsed)}>
            {collapsed ? '→' : '←'}
          </button>
        </div>

        <nav className="sidebar-nav">
          {NAV.map(item => (
            <NavLink key={item.path} to={item.path}
              className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <span className="nav-icon">{item.icon}</span>
              {!collapsed && <span className="nav-label">{item.label}</span>}
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-footer">
          {!collapsed && (
            <div className="user-info">
              <div className="user-avatar">
                {user?.fullName?.[0]?.toUpperCase() || 'U'}
              </div>
              <div>
                <div className="user-name">{user?.fullName}</div>
                <div className="user-restaurant">{user?.restaurantName}</div>
              </div>
            </div>
          )}
          <button className="logout-btn" onClick={handleLogout}>
            <span>🚪</span>
            {!collapsed && <span>Logout</span>}
          </button>
        </div>

      </aside>
      <main className="main-content">
        <Outlet />
      </main>
    </div>
  )
}