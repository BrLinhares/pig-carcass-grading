// Thin wrapper around fetch for the REST API (/api/v1). Errors come as Problem Details (RFC 7807).

const TOKEN_KEY = 'stcs.token'

export function getToken(): string | null {
  return sessionStorage.getItem(TOKEN_KEY)
}

export function setToken(token: string | null) {
  if (token) sessionStorage.setItem(TOKEN_KEY, token)
  else sessionStorage.removeItem(TOKEN_KEY)
}

export class ApiError extends Error {
  status: number
  rule?: string
  errors?: Record<string, string>

  constructor(status: number, message: string, rule?: string, errors?: Record<string, string>) {
    super(message)
    this.status = status
    this.rule = rule
    this.errors = errors
  }
}

export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers)
  headers.set('Content-Type', 'application/json')
  const token = getToken()
  if (token) headers.set('Authorization', `Bearer ${token}`)

  const response = await fetch(`/api/v1${path}`, { ...options, headers })
  if (response.status === 401 && token) {
    setToken(null)
    window.location.assign('/login')
  }
  if (!response.ok) {
    const problem = await response.json().catch(() => ({}))
    const message = problem.detail ?? 'Não foi possível concluir a operação.'
    throw new ApiError(response.status, message, problem.rule, problem.errors)
  }
  if (response.status === 204) return undefined as T
  return response.json() as Promise<T>
}

export const post = <T>(path: string, body: unknown) =>
  api<T>(path, { method: 'POST', body: JSON.stringify(body) })

export const put = <T>(path: string, body: unknown) =>
  api<T>(path, { method: 'PUT', body: JSON.stringify(body) })

export const patch = <T>(path: string, body: unknown) =>
  api<T>(path, { method: 'PATCH', body: JSON.stringify(body) })
