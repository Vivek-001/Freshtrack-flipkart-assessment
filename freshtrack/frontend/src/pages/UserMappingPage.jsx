import { RefreshCw, Save, UserPlus } from 'lucide-react'
import { useEffect, useState } from 'react'
import { api } from '../api/http.js'
import { ErrorBanner, SuccessBanner } from '../components/Status.jsx'

export function UserMappingPage() {
  const [users, setUsers] = useState([])
  const [warehouses, setWarehouses] = useState([])
  const [form, setForm] = useState({ username: '', email: '', password: 'password', role: 'HUB_USER', warehouseIds: [] })
  const [selectedUserId, setSelectedUserId] = useState('')
  const [selectedWarehouses, setSelectedWarehouses] = useState([])
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)

  useEffect(() => { load() }, [])

  async function load() {
    setError('')
    try {
      const [userData, warehouseData] = await Promise.all([api.listUsers(), api.adminWarehouses()])
      setUsers(userData)
      setWarehouses(warehouseData)
    } catch (err) {
      setError(err.message)
    }
  }

  function toggleWarehouse(id, source = 'form') {
    const setter = source === 'form' ? (next) => setForm((current) => ({ ...current, warehouseIds: next })) : setSelectedWarehouses
    const current = source === 'form' ? form.warehouseIds : selectedWarehouses
    setter(current.includes(id) ? current.filter((item) => item !== id) : [...current, id])
  }

  async function createUser(event) {
    event.preventDefault()
    setError('')
    setSuccess('')
    if (!form.username.trim() || !form.email.trim() || !form.password.trim()) {
      setError('Username, email and password are required.')
      return
    }
    if (form.role === 'HUB_USER' && form.warehouseIds.length === 0) {
      setError('Map Hub User to at least one warehouse.')
      return
    }
    setLoading(true)
    try {
      await api.createUser(form)
      setSuccess('User created successfully.')
      setForm({ username: '', email: '', password: 'password', role: 'HUB_USER', warehouseIds: [] })
      await load()
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  async function assign(event) {
    event.preventDefault()
    setError('')
    setSuccess('')
    if (!selectedUserId || selectedWarehouses.length === 0) {
      setError('Select a user and at least one warehouse.')
      return
    }
    setLoading(true)
    try {
      await api.assignWarehouses(selectedUserId, selectedWarehouses)
      setSuccess('Warehouse mapping updated.')
      await load()
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div>
      <header className="page-header">
        <div>
          <p className="eyebrow">RBAC</p>
          <h2>User-to-Warehouse Mapping</h2>
          <p>Central Admin can map each Hub User to one or more warehouses for strict data isolation.</p>
        </div>
        <button className="ghost-button" onClick={load}><RefreshCw size={16} /> Refresh</button>
      </header>
      <ErrorBanner message={error} />
      <SuccessBanner message={success} />
      <div className="two-col">
        <form className="panel" onSubmit={createUser}>
          <h3>Create User</h3>
          <label>Username</label>
          <input value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} />
          <label>Email</label>
          <input value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
          <label>Password</label>
          <input value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
          <label>Role</label>
          <select value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value, warehouseIds: [] })}>
            <option value="HUB_USER">Hub User</option>
            <option value="CENTRAL_ADMIN">Central Admin</option>
          </select>
          {form.role === 'HUB_USER' && <WarehouseChecklist warehouses={warehouses} selected={form.warehouseIds} onToggle={(id) => toggleWarehouse(id, 'form')} />}
          <button className="primary-button" disabled={loading} type="submit"><UserPlus size={16} /> Create User</button>
        </form>

        <form className="panel" onSubmit={assign}>
          <h3>Update Warehouse Mapping</h3>
          <label>User</label>
          <select value={selectedUserId} onChange={(event) => {
            const id = event.target.value
            setSelectedUserId(id)
            const user = users.find((item) => String(item.id) === id)
            setSelectedWarehouses(user?.warehouses?.map((w) => w.warehouseId) || [])
          }}>
            <option value="">Select user</option>
            {users.map((user) => <option key={user.id} value={user.id}>{user.username} - {user.role}</option>)}
          </select>
          <WarehouseChecklist warehouses={warehouses} selected={selectedWarehouses} onToggle={(id) => toggleWarehouse(id, 'assign')} />
          <button className="primary-button" disabled={loading} type="submit"><Save size={16} /> Save Mapping</button>
        </form>
      </div>

      <section className="panel mt">
        <h3>Users</h3>
        <div className="table-wrap">
          <table>
            <thead><tr><th>User</th><th>Email</th><th>Role</th><th>Warehouses</th></tr></thead>
            <tbody>
              {users.map((user) => (
                <tr key={user.id}>
                  <td>{user.username}</td>
                  <td>{user.email}</td>
                  <td><span className="pill">{user.role}</span></td>
                  <td>{user.warehouses?.map((w) => w.warehouseId).join(', ') || '-'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  )
}

function WarehouseChecklist({ warehouses, selected, onToggle }) {
  return (
    <div className="checklist">
      <label>Warehouses</label>
      {warehouses.map((warehouse) => (
        <label key={warehouse.warehouseId} className="checkbox-row">
          <input type="checkbox" checked={selected.includes(warehouse.warehouseId)} onChange={() => onToggle(warehouse.warehouseId)} />
          <span>{warehouse.warehouseId} · {warehouse.name}</span>
        </label>
      ))}
    </div>
  )
}
