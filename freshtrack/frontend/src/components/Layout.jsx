import { BarChart3, Boxes, FileUp, LogOut, MapPinned, ScanLine, ShieldCheck, Users } from 'lucide-react'
import { useAuth } from '../auth/AuthContext.jsx'

export function Layout({ activePage, setActivePage, children }) {
  const { user, logout, isAdmin } = useAuth()
  const adminItems = [
    { id: 'admin-home', label: 'Admin Home', icon: ShieldCheck },
    { id: 'upload', label: 'Invoice Upload', icon: FileUp },
    { id: 'users', label: 'Users & Hubs', icon: Users },
    { id: 'warehouses', label: 'Warehouses', icon: MapPinned },
    { id: 'reports', label: 'Reports', icon: BarChart3 }
  ]
  const hubItems = [
    { id: 'hub', label: 'Scan & Count', icon: ScanLine }
  ]
  const items = isAdmin ? [...adminItems, ...hubItems] : hubItems

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <Boxes size={28} />
          <div>
            <h1>FreshTrack</h1>
            <p>Inbound Produce Receiving</p>
          </div>
        </div>
        <nav className="nav-list">
          {items.map((item) => {
            const Icon = item.icon
            return (
              <button
                key={item.id}
                className={`nav-item ${activePage === item.id ? 'active' : ''}`}
                onClick={() => setActivePage(item.id)}
              >
                <Icon size={18} />
                {item.label}
              </button>
            )
          })}
        </nav>
        <div className="sidebar-footer">
          <div className="user-card">
            <div className="avatar">{user?.username?.[0]?.toUpperCase() || 'U'}</div>
            <div>
              <strong>{user?.username}</strong>
              <span>{user?.role?.replace('_', ' ')}</span>
            </div>
          </div>
          <button className="ghost-button full" onClick={logout}><LogOut size={16} /> Logout</button>
        </div>
      </aside>
      <main className="main-content">{children}</main>
    </div>
  )
}
