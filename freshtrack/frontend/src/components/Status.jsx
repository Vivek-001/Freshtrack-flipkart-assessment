export function Loading({ label = 'Loading...' }) {
  return <div className="loading"><span className="spinner" /> {label}</div>
}

export function ErrorBanner({ message }) {
  if (!message) return null
  return <div className="error-banner">{message}</div>
}

export function SuccessBanner({ message }) {
  if (!message) return null
  return <div className="success-banner">{message}</div>
}
