import { RefreshCw } from 'lucide-react'
import { useCallback, useEffect, useMemo, useState } from 'react'
import { api } from '../api/http.js'
import { ErrorBanner, SuccessBanner } from '../components/Status.jsx'
import { ProgressBar } from '../components/ProgressBar.jsx'
import { ScannerInput } from '../components/ScannerInput.jsx'

export function HubDashboard() {
  const [warehouses, setWarehouses] = useState([])
  const [warehouseId, setWarehouseId] = useState('')
  const [invoices, setInvoices] = useState([])
  const [invoiceId, setInvoiceId] = useState('')
  const [lines, setLines] = useState([])
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    api.myWarehouses()
      .then((data) => {
        setWarehouses(data)
        if (data.length > 0) setWarehouseId(data[0].warehouseId)
      })
      .catch((err) => setError(err.message))
  }, [])

  useEffect(() => {
    if (!warehouseId) return
    setInvoiceId('')
    setLines([])
    loadInvoices(warehouseId)
  }, [warehouseId])

  useEffect(() => {
    if (!warehouseId || !invoiceId) return
    loadLines(warehouseId, invoiceId)
  }, [warehouseId, invoiceId])

  async function loadInvoices(currentWarehouseId = warehouseId) {
    setError('')
    try {
      const data = await api.hubInvoices(currentWarehouseId)
      setInvoices(data)
      if (data.length > 0) setInvoiceId(data[0].invoiceId)
    } catch (err) {
      setError(err.message)
    }
  }

  async function loadLines(currentWarehouseId = warehouseId, currentInvoiceId = invoiceId) {
    setError('')
    try {
      setLines(await api.invoiceLines(currentWarehouseId, currentInvoiceId))
    } catch (err) {
      setError(err.message)
    }
  }

  const refresh = () => {
    if (warehouseId) loadInvoices(warehouseId)
    if (warehouseId && invoiceId) loadLines(warehouseId, invoiceId)
  }

  const updateLine = useCallback((updated) => {
    setLines((current) => current.map((line) => line.id === updated.id ? updated : line))
  }, [])

  const scan = useCallback(async (sku) => {
    if (!warehouseId || !invoiceId) {
      setError('Select warehouse and invoice before scanning.')
      return
    }
    setBusy(true)
    setError('')
    setSuccess('')
    try {
      const updated = await api.scan({ warehouseId, invoiceId, itemSku: sku })
      updateLine(updated)
      setSuccess(`Received +1 for ${updated.itemSku}`)
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }, [warehouseId, invoiceId, updateLine])

  async function manualPlus(line) {
    setBusy(true)
    setError('')
    try {
      updateLine(await api.adjust({ warehouseId, invoiceId, itemSku: line.itemSku, delta: 1, reason: 'Manual increment from UI' }))
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  async function override(line) {
    const value = prompt(`Override received quantity for ${line.itemSku}`, line.receivedQuantity)
    if (value === null) return
    const newQuantity = Number(value)
    if (!Number.isInteger(newQuantity) || newQuantity < 0) {
      setError('Override quantity must be a non-negative integer.')
      return
    }
    const reason = prompt('Reason for override') || 'Manual override from UI'
    setBusy(true)
    setError('')
    try {
      updateLine(await api.override({ warehouseId, invoiceId, itemSku: line.itemSku, newQuantity, reason }))
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  const totals = useMemo(() => lines.reduce((acc, line) => {
    acc.expected += line.expectedQuantity
    acc.received += line.receivedQuantity
    return acc
  }, { expected: 0, received: 0 }), [lines])

  return (
    <div>
      <header className="page-header warehouse-header">
        <div>
          <p className="eyebrow">Hub Receiving Workflow</p>
          <h2>Scan & Count</h2>
          <p>Select assigned Warehouse_ID and active Invoice_ID. Every scan, increment, and override is audited.</p>
        </div>
        <button className="ghost-button" onClick={refresh}><RefreshCw size={16} /> Refresh</button>
      </header>
      <ErrorBanner message={error} />
      <SuccessBanner message={success} />

      <section className="panel filter-grid receiving-controls">
        <label>Active Warehouse_ID<select value={warehouseId} onChange={(e) => setWarehouseId(e.target.value)}>
          {warehouses.map((warehouse) => <option key={warehouse.warehouseId} value={warehouse.warehouseId}>{warehouse.warehouseId} · {warehouse.name}</option>)}
        </select></label>
        <label>Active Invoice_ID<select value={invoiceId} onChange={(e) => setInvoiceId(e.target.value)}>
          {invoices.map((invoice) => <option key={invoice.invoiceId} value={invoice.invoiceId}>{invoice.invoiceId} · {invoice.vendorName}</option>)}
        </select></label>
        <div className="total-progress">
          <span>Overall Progress</span>
          <ProgressBar expected={totals.expected} received={totals.received} />
        </div>
      </section>

      <ScannerInput disabled={busy || !warehouseId || !invoiceId} onScan={scan} />

      <section className="panel mt">
        <div className="table-wrap">
          <table>
            <thead><tr><th>Item_SKU</th><th>Item_Name</th><th>Expected</th><th>Received</th><th>Variance</th><th>Progress</th><th>Actions</th></tr></thead>
            <tbody>
              {lines.map((line) => (
                <tr key={line.id}>
                  <td className="sku-cell">{line.itemSku}</td>
                  <td>{line.itemName}</td>
                  <td>{line.expectedQuantity}</td>
                  <td>{line.receivedQuantity}</td>
                  <td className={line.variance === 0 ? 'ok-text' : line.variance > 0 ? 'warn-text' : 'over-text'}>{line.variance}</td>
                  <td><ProgressBar expected={line.expectedQuantity} received={line.receivedQuantity} /></td>
                  <td className="row-actions"><button onClick={() => manualPlus(line)} disabled={busy}>+1</button><button onClick={() => override(line)} disabled={busy}>Override</button></td>
                </tr>
              ))}
              {lines.length === 0 && <tr><td colSpan="7" className="empty-cell">No invoice selected or no invoice lines available.</td></tr>}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  )
}
