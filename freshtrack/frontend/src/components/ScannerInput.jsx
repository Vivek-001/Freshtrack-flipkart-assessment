import { Camera, ScanBarcode } from 'lucide-react'
import { useEffect, useRef, useState } from 'react'

export function ScannerInput({ disabled, onScan }) {
  const [value, setValue] = useState('')
  const inputRef = useRef(null)

  useEffect(() => {
    if (!disabled) inputRef.current?.focus()
  }, [disabled])

  function submit(event) {
    event.preventDefault()
    const sku = value.trim()
    if (!sku) return
    onScan(sku)
    setValue('')
    requestAnimationFrame(() => inputRef.current?.focus())
  }

  return (
    <form className="scanner-panel" onSubmit={submit}>
      <div>
        <label>Scanner Input</label>
        <p>Keep this field focused. Hardware scanner Enter key will receive one unit.</p>
      </div>
      <div className="scanner-input-row">
        <ScanBarcode />
        <input
          ref={inputRef}
          disabled={disabled}
          value={value}
          onChange={(event) => setValue(event.target.value)}
          placeholder="Scan or type Item_SKU, then press Enter"
          autoComplete="off"
        />
        <button disabled={disabled || !value.trim()} type="submit">Receive +1</button>
      </div>
      <CameraScanner disabled={disabled} onDetected={onScan} />
    </form>
  )
}

function CameraScanner({ disabled, onDetected }) {
  const [enabled, setEnabled] = useState(false)
  const [message, setMessage] = useState('Optional camera mode uses the browser BarcodeDetector API when available.')
  const videoRef = useRef(null)
  const streamRef = useRef(null)
  const lastScanRef = useRef({ code: '', at: 0 })

  useEffect(() => {
    if (!enabled || disabled) return
    let cancelled = false
    async function start() {
      if (!('BarcodeDetector' in window)) {
        setMessage('Camera barcode detection is not supported by this browser. Hardware scanner input remains active.')
        setEnabled(false)
        return
      }
      try {
        const stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } })
        streamRef.current = stream
        if (videoRef.current) {
          videoRef.current.srcObject = stream
          await videoRef.current.play()
        }
        const detector = new window.BarcodeDetector({ formats: ['code_128', 'qr_code', 'ean_13', 'ean_8', 'upc_a', 'upc_e'] })
        setMessage('Camera scanner active. Point at Item_SKU barcode.')
        const loop = async () => {
          if (cancelled || !videoRef.current) return
          try {
            const codes = await detector.detect(videoRef.current)
            if (codes.length > 0) {
              const code = codes[0].rawValue?.trim()
              const now = Date.now()
              if (code && (lastScanRef.current.code !== code || now - lastScanRef.current.at > 1000)) {
                lastScanRef.current = { code, at: now }
                onDetected(code)
              }
            }
          } catch (_) {}
          requestAnimationFrame(loop)
        }
        loop()
      } catch (error) {
        setMessage(error.message || 'Camera permission was denied.')
        setEnabled(false)
      }
    }
    start()
    return () => {
      cancelled = true
      streamRef.current?.getTracks()?.forEach((track) => track.stop())
      streamRef.current = null
    }
  }, [enabled, disabled, onDetected])

  return (
    <div className="camera-box">
      <button type="button" className="ghost-button" disabled={disabled} onClick={() => setEnabled((current) => !current)}>
        <Camera size={16} /> {enabled ? 'Stop Camera' : 'Use Camera'}
      </button>
      <span>{message}</span>
      {enabled && <video ref={videoRef} className="camera-preview" muted playsInline />}
    </div>
  )
}
