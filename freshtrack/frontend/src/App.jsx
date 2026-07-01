import { useEffect, useState } from 'react'
import { useAuth } from './auth/AuthContext.jsx'
import { Loading } from './components/Status.jsx'
import { Layout } from './components/Layout.jsx'
import { AdminDashboard } from './pages/AdminDashboard.jsx'
import { HubDashboard } from './pages/HubDashboard.jsx'
import { InvoiceUploadPage } from './pages/InvoiceUploadPage.jsx'
import { LoginPage } from './pages/LoginPage.jsx'
import { ReportsPage } from './pages/ReportsPage.jsx'
import { UserMappingPage } from './pages/UserMappingPage.jsx'
import { WarehousesPage } from './pages/WarehousesPage.jsx'

export default function App() {
  const { user, booting, isAdmin } = useAuth()
  const [activePage, setActivePage] = useState('hub')

  useEffect(() => {
    if (user?.role === 'CENTRAL_ADMIN') setActivePage('admin-home')
    if (user?.role === 'HUB_USER') setActivePage('hub')
  }, [user?.role])

  if (booting) return <div className="full-screen"><Loading label="Starting FreshTrack" /></div>
  if (!user) return <LoginPage />

  function renderPage() {
    if (!isAdmin) return <HubDashboard />
    switch (activePage) {
      case 'admin-home': return <AdminDashboard setActivePage={setActivePage} />
      case 'upload': return <InvoiceUploadPage />
      case 'users': return <UserMappingPage />
      case 'warehouses': return <WarehousesPage />
      case 'reports': return <ReportsPage />
      case 'hub': return <HubDashboard />
      default: return <AdminDashboard setActivePage={setActivePage} />
    }
  }

  return <Layout activePage={activePage} setActivePage={setActivePage}>{renderPage()}</Layout>
}
