export function ProgressBar({ expected, received }) {
  const percentage = expected > 0 ? Math.min(100, Math.round((received / expected) * 100)) : 0
  return (
    <div className="progress-wrap">
      <div className="progress-meta"><span>{received}/{expected}</span><span>{percentage}%</span></div>
      <div className="progress-track"><div className="progress-fill" style={{ width: `${percentage}%` }} /></div>
    </div>
  )
}
