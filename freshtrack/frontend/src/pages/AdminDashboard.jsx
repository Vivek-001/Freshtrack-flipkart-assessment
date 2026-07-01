import { BarChart3, FileSpreadsheet, ScanLine, Users } from 'lucide-react'
import { useAuth } from '../auth/AuthContext.jsx'

export function AdminDashboard({ setActivePage }) {
  const { user } = useAuth()
  const cards = [
    { title: 'Upload Invoice', text: 'Upload CSV/XLSX vendor invoice lines and validate Target_Warehouse_ID before commit.', icon: FileSpreadsheet, page: 'upload' },
    { title: 'Map Users', text: 'Create Hub Users and map them to one or more physical warehouses.', icon: Users, page: 'users' },
    { title: 'Reconciliation', text: 'Download CSV/XLSX variance report by date range, warehouse, or vendor.', icon: BarChart3, page: 'reports' },
    { title: 'Scan Module', text: 'Open receiving workflow for a selected warehouse and active invoice.', icon: ScanLine, page: 'hub' }
  ]
  return (
    <div>
      <header className="page-header">
        <div>
          <p className="eyebrow">Central Admin</p>
          <h2>Welcome, {user?.username}</h2>
          <p>Global configuration, invoice ingestion, warehouse mapping, and cross-warehouse reporting.</p>
        </div>
      </header>
      <div className="quick-grid">
        {cards.map((card) => {
          const Icon = card.icon
          return (
            <button key={card.title} className="quick-card" onClick={() => setActivePage(card.page)}>
              <Icon size={28} />
              <strong>{card.title}</strong>
              <span>{card.text}</span>
            </button>
          )
        })}
      </div>
    </div>
  )
}
