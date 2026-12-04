import { Navigate, Route, Routes } from 'react-router'
import { useAuth } from './auth/AuthContext'
import type { Role } from './api/types'
import Layout from './components/Layout'
import LoginPage from './pages/LoginPage'
import DashboardPage from './pages/DashboardPage'
import SuppliersPage from './pages/SuppliersPage'
import BatchesPage from './pages/BatchesPage'
import GradingPage from './pages/GradingPage'
import ProducerPage from './pages/ProducerPage'
import ManualPage from './pages/ManualPage'

/** Where each profile lands after login. */
const home: Record<Role, string> = {
  VETERINARIAN: '/painel',
  MANAGER: '/painel',
  RECEPTION_OPERATOR: '/lotes',
  GRADING_OPERATOR: '/tipificacao',
  ADMIN: '/fornecedores',
  PRODUCER: '/meus-lotes',
}

export default function App() {
  const { session } = useAuth()

  if (!session) {
    return (
      <Routes>
        <Route path="*" element={<LoginPage />} />
      </Routes>
    )
  }

  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="/painel" element={<DashboardPage />} />
        <Route path="/fornecedores" element={<SuppliersPage />} />
        <Route path="/lotes" element={<BatchesPage />} />
        <Route path="/tipificacao" element={<GradingPage />} />
        <Route path="/meus-lotes" element={<ProducerPage />} />
        <Route path="/manual" element={<ManualPage />} />
        <Route path="*" element={<Navigate to={home[session.role]} replace />} />
      </Route>
    </Routes>
  )
}
