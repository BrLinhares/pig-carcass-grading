import { useEffect, useState } from 'react'
import { api } from '../api/client'
import type { Batch, Page } from '../api/types'
import { batchStatusLabel } from '../labels'
import ErrorMessage from '../components/ErrorMessage'

// Dashboard (RF18). The indicator cards and charts come with the /dashboard route;
// for now the page lists the batches waiting for validation.
export default function DashboardPage() {
  const [batches, setBatches] = useState<Batch[]>([])
  const [error, setError] = useState<unknown>(null)

  useEffect(() => {
    api<Page<Batch>>('/batches?status=GRADED&sort=date,desc')
      .then((page) => setBatches(page.content))
      .catch(setError)
  }, [])

  return (
    <section>
      <h1>Painel de controle</h1>
      <div className="cards">
        {['Lotes do dia', 'Carcaças tipificadas', 'Rendimento de carne médio', 'Taxa de condenação'].map((title) => (
          <div className="card stat" key={title}>
            <span>{title}</span>
            <strong>—</strong>
          </div>
        ))}
      </div>
      <p className="muted">Os indicadores e gráficos do painel ainda serão implementados.</p>
      <h2>Lotes aguardando validação</h2>
      <ErrorMessage error={error} />
      {batches.length === 0 ? (
        <p className="muted">Nenhum lote aguardando validação.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Lote</th>
              <th>Data</th>
              <th>Fornecedor</th>
              <th>Situação</th>
            </tr>
          </thead>
          <tbody>
            {batches.map((b) => (
              <tr key={b.id}>
                <td>{b.number}</td>
                <td>{new Date(b.date + 'T00:00').toLocaleDateString('pt-BR')}</td>
                <td>{b.supplierName}</td>
                <td>{batchStatusLabel[b.status]}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
