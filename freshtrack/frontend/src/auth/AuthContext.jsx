import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { api } from '../api/http.js'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [booting, setBooting] = useState(true)

  useEffect(() => {
    const token = localStorage.getItem('freshtrack.token')
    if (!token) {
      setBooting(false)
      return
    }
    api.me()
      .then(setUser)
      .catch(() => {
        localStorage.removeItem('freshtrack.token')
        setUser(null)
      })
      .finally(() => setBooting(false))
  }, [])

  async function login(usernameOrEmail, password) {
    const response = await api.login(usernameOrEmail, password)
    localStorage.setItem('freshtrack.token', response.token)
    setUser(response)
    return response
  }

  function logout() {
    localStorage.removeItem('freshtrack.token')
    setUser(null)
  }

  const value = useMemo(() => ({ user, booting, login, logout, isAdmin: user?.role === 'CENTRAL_ADMIN' }), [user, booting])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider')
  return ctx
}
