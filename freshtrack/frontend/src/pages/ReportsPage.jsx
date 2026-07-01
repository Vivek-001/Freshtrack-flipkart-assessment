import { Download, Search } from 'lucide-react'
import { useEffect, useState } from 'react'
import { api } from '../api/http.js'
import { ErrorBanner } from '../components/Status.jsx'

export function ReportsPage() {
  const [warehouses, setWarehouses] = useState([])
  const [filters, setFilters] = useState({ fromDate: '', toDate: '', warehouseId: '', vendorName: '' })
  const [rows, setRows] = useState([])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    api.adminWarehouses().then(setWarehouses).catch((err) => setError(err.message))
    search()
  }, [])

  async function search(event) {
    event?.preventDefault()
    setError('')
    setLoading(true)
    try {
      setRows(await api.reconciliation(filters))
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  async function download(format) {
    setError('')
    try {
      const blob = await api.exportReconciliation({ ...filters, format })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = format === 'xlsx' ? 'reconciliation-report.xlsx' : 'reconciliation-report.csv'
      a.click()
      URL.revokeObjectURL(url)
    } catch (err) {
      setError(err.message)
    }
  }

  const totals = rows.reduce((acc, row) => {
    acc.expected += row.expectedQuantity
    acc.received += row.receivedQuantity
    acc.variance += row.variance
    return acc
  }, { expected: 0, received: 0, variance: 0 })

  return (
    <div>
      <header className="page-header">
        <div>
          <p className="eyebrow">Reporting & Analytics</p>
          <h2>Reconciliation Report</h2>
          <p>Variance is calculated dynamically as Expected_Quantity - Received_Quantity.</p>
        </div>
        <div className="header-actions">
          <button className="ghost-button" onClick={() => download('csv')}><Download size={16} /> CSV</button>
          <button className="ghost-button" onClick={() => download('xlsx')}><Download size={16} /> Excel</button>
        </div>
      </header>
      <ErrorBanner message={error} />
      <form className="panel filter-grid" onSubmit={search}>
        <label>From Date<input type="date" value={filters.fromDate} onChange={(e) => setFilters({ ...filters, fromDate: e.target.value })} /></label>
        <label>To Date<input type="date" value={filters.toDate} onChange={(e) => setFilters({ ...filters, toDate: e.target.value })} /></label>
        <label>Warehouse<select value={filters.warehouseId} onChange={(e) => setFilters({ ...filters, warehouseId: e.target.value })}>
          <option value="">All warehouses</option>
          {warehouses.map((warehouse) => <option key={warehouse.warehouseId} value={warehouse.warehouseId}>{warehouse.warehouseId}</option>)}
        </select></label>
        <label>Vendor<input value={filters.vendorName} onChange={(e) => setFilters({ ...filters, vendorName: e.target.value })} placeholder="Vendor name" /></label>
        <button className="primary-button" disabled={loading} type="submit"><Search size={16} /> {loading ? 'Searching...' : 'Apply Filters'}</button>
      </form>

      <section className="metric-row mt">
        <div><strong>{rows.length}</strong><span>Delivery lines</span></div>
        <div><strong>{totals.expected}</strong><span>Expected</span></div>
        <div><strong>{totals.received}</strong><span>Received</span></div>
        <div><strong>{totals.variance}</strong><span>Variance</span></div>
      </section>

      <section className="panel mt">
        <div className="table-wrap">
          <table>
            <thead><tr><th>Invoice_ID</th><th>Vendor_Name</th><th>Warehouse_ID</th><th>Item_SKU</th><th>Item_Name</th><th>Expected</th><th>Received</th><th>Variance</th></tr></thead>
            <tbody>
              {rows.map((row) => (
                <tr key={`${row.invoiceId}-${row.warehouseId}-${row.itemSku}`}>
                  <td>{row.invoiceId}</td>
                  <td>{row.vendorName}</td>
                  <td>{row.warehouseId}</td>
                  <td>{row.itemSku}</td>
                  <td>{row.itemName}</td>
                  <td>{row.expectedQuantity}</td>
                  <td>{row.receivedQuantity}</td>
                  <td className={row.variance === 0 ? 'ok-text' : row.variance > 0 ? 'warn-text' : 'over-text'}>{row.variance}</td>
                </tr>
              ))}
              {rows.length === 0 && <tr><td colSpan="8" className="empty-cell">No report data found.</td></tr>}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  )
}
