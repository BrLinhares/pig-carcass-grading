import { NavLink, Outlet } from 'react-router'
import { useAuth } from '../auth/AuthContext'
import type { Role } from '../api/types'
import { roleLabel } from '../labels'

interface MenuItem {
  to: string
  label: string
  roles: Role[]
}

// Menu by profile (RF02). The backend checks the same rules on every route (RNF05).
const menu: MenuItem[] = [
  { to: '/painel', label: 'Painel de controle', roles: ['VETERINARIAN', 'MANAGER'] },
  { to: '/lotes', label: 'Recepção de lotes', roles: ['RECEPTION_OPERATOR', 'VETERINARIAN', 'MANAGER'] },
  { to: '/tipificacao', label: 'Linha de tipificação', roles: ['GRADING_OPERATOR'] },
  { to: '/fornecedores', label: 'Fornecedores', roles: ['ADMIN'] },
  { to: '/meus-lotes', label: 'Meus lotes', roles: ['PRODUCER'] },
  {
    to: '/manual',
    label: 'Manual de uso',
    roles: ['VETERINARIAN', 'RECEPTION_OPERATOR', 'GRADING_OPERATOR', 'MANAGER', 'ADMIN', 'PRODUCER'],
  },
]

export default function Layout() {
  const { session, logout } = useAuth()
  if (!session) return null

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="brand">Tipificação de Carcaças</div>
        <nav>
          {menu
            .filter((item) => item.roles.includes(session.role))
            .map((item) => (
              <NavLink key={item.to} to={item.to}>
                {item.label}
              </NavLink>
            ))}
        </nav>
        <div className="user">
          <strong>{session.name}</strong>
          <span>{roleLabel[session.role]}</span>
          <button className="link" onClick={logout}>
            Sair
          </button>
        </div>
      </aside>
      <main className="content">
        <Outlet />
      </main>
    </div>
  )
}
