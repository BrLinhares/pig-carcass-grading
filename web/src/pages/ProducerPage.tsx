import { useEffect, useState } from 'react'
import { api } from '../api/client'
import ErrorMessage from '../components/ErrorMessage'

interface ProducerBatch {
  id: number
  number: string
  date: string
  farmName: string
  feedback: { rating: 'POOR' | 'GOOD' | 'EXCELLENT' | null; status: string }
}

const ratingLabel = { POOR: 'Ruim: melhorar a produção', GOOD: 'Bom: pode melhorar', EXCELLENT: 'Ótimo: continue assim' }

// Producer area (RF36, RF37): read only, only the producer's own batches with an issued report.
export default function ProducerPage() {
  const [batches, setBatches] = useState<ProducerBatch[]>([])
  const [error, setError] = useState<unknown>(null)

  useEffect(() => {
    api<ProducerBatch[]>('/producer/batches').then(setBatches).catch(setError)
  }, [])

  return (
    <section>
      <h1>Meus lotes</h1>
      <ErrorMessage error={error} />
      {batches.length === 0 ? (
        <p className="muted">Nenhum lote com laudo emitido.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Lote</th>
              <th>Data</th>
              <th>Granja</th>
              <th>Retorno</th>
            </tr>
          </thead>
          <tbody>
            {batches.map((b) => (
              <tr key={b.id}>
                <td>{b.number}</td>
                <td>{new Date(b.date + 'T00:00').toLocaleDateString('pt-BR')}</td>
                <td>{b.farmName}</td>
                <td>{b.feedback.rating ? ratingLabel[b.feedback.rating] : 'Critérios em definição'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
