import { createContext, useContext, useState, type ReactNode } from 'react'
import { post, setToken } from '../api/client'
import type { LoginResponse, Role } from '../api/types'

interface Session {
  name: string
  role: Role
}

interface AuthContextValue {
  session: Session | null
  login: (email: string, password: string) => Promise<void>
  logout: () => void
}

const SESSION_KEY = 'stcs.session'
const AuthContext = createContext<AuthContextValue | null>(null)

function loadSession(): Session | null {
  const raw = sessionStorage.getItem(SESSION_KEY)
  return raw ? (JSON.parse(raw) as Session) : null
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(loadSession)

  async function login(email: string, password: string) {
    const response = await post<LoginResponse>('/auth/login', { email, password })
    setToken(response.token)
    const next = { name: response.name, role: response.role }
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(next))
    setSession(next)
  }

  function logout() {
    setToken(null)
    sessionStorage.removeItem(SESSION_KEY)
    setSession(null)
  }

  return <AuthContext.Provider value={{ session, login, logout }}>{children}</AuthContext.Provider>
}

export function useAuth(): AuthContextValue {
  const value = useContext(AuthContext)
  if (!value) throw new Error('useAuth must be used inside AuthProvider')
  return value
}
