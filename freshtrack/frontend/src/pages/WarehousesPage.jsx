import { Plus, RefreshCw } from 'lucide-react'
import { useEffect, useState } from 'react'
import { api } from '../api/http.js'
import { ErrorBanner, SuccessBanner } from '../components/Status.jsx'

export function WarehousesPage() {
  const [warehouses, setWarehouses] = useState([])
  const [form, setForm] = useState({ warehouseId: '', name: '', location: '', active: true })
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => { load() }, [])

  async function load() {
    try {
      setWarehouses(await api.adminWarehouses())
    } catch (err) {
      setError(err.message)
    }
  }

  async function submit(event) {
    event.preventDefault()
    setError('')
    setSuccess('')
    if (!form.warehouseId.trim() || !form.name.trim()) {
      setError('Warehouse_ID and name are required.')
      return
    }
    try {
      await api.createWarehouse(form)
      setSuccess('Warehouse created.')
      setForm({ warehouseId: '', name: '', location: '', active: true })
      await load()
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <div>
      <header className="page-header">
        <div>
          <p className="eyebrow">Warehouse Master</p>
          <h2>Warehouses</h2>
          <p>Target_Warehouse_ID values used in invoice upload must exist here first.</p>
        </div>
        <button className="ghost-button" onClick={load}><RefreshCw size={16} /> Refresh</button>
      </header>
      <ErrorBanner message={error} />
      <SuccessBanner message={success} />
      <div className="two-col">
        <form className="panel" onSubmit={submit}>
          <h3>Add Warehouse</h3>
          <label>Warehouse_ID</label>
          <input value={form.warehouseId} onChange={(e) => setForm({ ...form, warehouseId: e.target.value })} placeholder="WH-BLR-002" />
          <label>Name</label>
          <input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="Bengaluru Secondary Hub" />
          <label>Location</label>
          <input value={form.location} onChange={(e) => setForm({ ...form, location: e.target.value })} placeholder="City, State" />
          <button className="primary-button" type="submit"><Plus size={16} /> Add Warehouse</button>
        </form>
        <section className="panel">
          <h3>Active Warehouses</h3>
          <div className="table-wrap compact-table">
            <table><thead><tr><th>ID</th><th>Name</th><th>Location</th></tr></thead><tbody>
              {warehouses.map((warehouse) => <tr key={warehouse.warehouseId}><td>{warehouse.warehouseId}</td><td>{warehouse.name}</td><td>{warehouse.location}</td></tr>)}
            </tbody></table>
          </div>
        </section>
      </div>
    </div>
  )
}
