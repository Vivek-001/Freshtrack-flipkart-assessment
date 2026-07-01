import { Boxes } from 'lucide-react'
import { useState } from 'react'
import { useAuth } from '../auth/AuthContext.jsx'
import { ErrorBanner, Loading } from '../components/Status.jsx'

export function LoginPage() {
  const { login } = useAuth()
  const [usernameOrEmail, setUsernameOrEmail] = useState('admin@freshtrack.com')
  const [password, setPassword] = useState('password')
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  async function submit(event) {
    event.preventDefault()
    setError('')
    if (!usernameOrEmail.trim() || !password.trim()) {
      setError('Email/username and password are required.')
      return
    }
    setLoading(true)
    try {
      await login(usernameOrEmail, password)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-page">
      <section className="login-hero">
        <Boxes size={44} />
        <h1>FreshTrack</h1>
        <p>Fast inbound receiving for fruits and vegetables. Scan, count, reconcile, and audit every delivery line.</p>
        <div className="demo-credentials">
          <strong>Demo credentials</strong>
          <span>Admin: admin@freshtrack.com / password</span>
          <span>Hub: hub.bangalore@freshtrack.com / password</span>
        </div>
      </section>
      <form className="login-card" onSubmit={submit}>
        <h2>Secure Login</h2>
        <p>Enter your email or username to continue.</p>
        <ErrorBanner message={error} />
        <label>Email or Username</label>
        <input value={usernameOrEmail} onChange={(e) => setUsernameOrEmail(e.target.value)} placeholder="admin@freshtrack.com" />
        <label>Password</label>
        <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} placeholder="password" />
        <button className="primary-button" disabled={loading} type="submit">{loading ? <Loading label="Signing in" /> : 'Login'}</button>
      </form>
    </div>
  )
}
