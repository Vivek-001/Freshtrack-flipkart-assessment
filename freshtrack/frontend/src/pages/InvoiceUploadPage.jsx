import { Download, FileUp } from 'lucide-react'
import { useState } from 'react'
import { api } from '../api/http.js'
import { ErrorBanner, SuccessBanner } from '../components/Status.jsx'

export function InvoiceUploadPage() {
  const [file, setFile] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [result, setResult] = useState(null)

  async function submit(event) {
    event.preventDefault()
    setError('')
    setResult(null)
    if (!file) {
      setError('Please select a CSV, XLS, or XLSX invoice file.')
      return
    }
    setLoading(true)
    try {
      const response = await api.uploadInvoice(file)
      setResult(response)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  function downloadTemplate() {
    const csv = 'Invoice_ID,Vendor_Name,Target_Warehouse_ID,Item_SKU,Item_Name,Expected_Quantity\nINV-BLR-1002,Green Valley Farms,WH-BLR-001,POTATO-AGRA-1KG,Potato Agra 1kg,60\n'
    const blob = new Blob([csv], { type: 'text/csv' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = 'freshtrack-invoice-template.csv'
    a.click()
    URL.revokeObjectURL(url)
  }

  return (
    <div>
      <header className="page-header">
        <div>
          <p className="eyebrow">Central Inbound Planning</p>
          <h2>Invoice Ingestion</h2>
          <p>Upload master invoices with exact required columns: Invoice_ID, Vendor_Name, Target_Warehouse_ID, Item_SKU, Item_Name, Expected_Quantity.</p>
        </div>
        <button className="ghost-button" onClick={downloadTemplate}><Download size={16} /> Template</button>
      </header>

      <form className="panel" onSubmit={submit}>
        <ErrorBanner message={error} />
        <SuccessBanner message={result ? `Upload complete. ${result.insertedRows} inserted, ${result.updatedRows} updated.` : ''} />
        <label>CSV / Excel invoice file</label>
        <input type="file" accept=".csv,.xls,.xlsx" onChange={(event) => setFile(event.target.files?.[0] || null)} />
        <button className="primary-button" disabled={loading} type="submit"><FileUp size={16} /> {loading ? 'Uploading...' : 'Upload Invoice'}</button>
      </form>

      {result && (
        <section className="panel mt">
          <h3>Upload Summary</h3>
          <div className="metric-row">
            <div><strong>{result.totalRows}</strong><span>Total rows</span></div>
            <div><strong>{result.insertedRows}</strong><span>Inserted</span></div>
            <div><strong>{result.updatedRows}</strong><span>Updated</span></div>
          </div>
          {result.warnings?.length > 0 && (
            <div className="warning-list">
              <strong>Warnings</strong>
              {result.warnings.map((warning) => <span key={warning}>{warning}</span>)}
            </div>
          )}
        </section>
      )}
    </div>
  )
}
