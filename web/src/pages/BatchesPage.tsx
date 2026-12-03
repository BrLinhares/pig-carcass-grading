import { useEffect, useState, type FormEvent } from 'react'
import { api, post } from '../api/client'
import type { Batch, Farm, Page, SampleResponse, Supplier } from '../api/types'
import { useAuth } from '../auth/AuthContext'
import { batchStatusLabel } from '../labels'
import ErrorMessage from '../components/ErrorMessage'

const today = () => new Date().toISOString().slice(0, 10)

// Pre-slaughter (UC02): batch reception and the sample size of the truckload (RF06, RF35).
export default function BatchesPage() {
  const { session } = useAuth()
  const canReceive = session?.role === 'RECEPTION_OPERATOR'
  const [batches, setBatches] = useState<Batch[]>([])
  const [suppliers, setSuppliers] = useState<Supplier[]>([])
  const [farms, setFarms] = useState<Farm[]>([])
  const [supplierId, setSupplierId] = useState('')
  const [form, setForm] = useState({ number: '', farmId: '', gta: '', date: today(), loadSize: '', truckPlate: '', driver: '' })
  const [sample, setSample] = useState<{ batch: Batch; data: SampleResponse } | null>(null)
  const [error, setError] = useState<unknown>(null)

  const load = () =>
    api<Page<Batch>>('/batches?sort=date,desc&size=50')
      .then((page) => setBatches(page.content))
      .catch(setError)

  useEffect(() => {
    load()
    if (canReceive) {
      api<Page<Supplier>>('/suppliers?sort=legalName,asc&size=200')
        .then((page) => setSuppliers(page.content.filter((s) => s.active)))
        .catch(setError)
    }
  }, [canReceive])

  useEffect(() => {
    setFarms([])
    setForm((f) => ({ ...f, farmId: '' }))
    if (supplierId) api<Farm[]>(`/suppliers/${supplierId}/farms`).then(setFarms).catch(setError)
  }, [supplierId])

  async function showSample(batch: Batch) {
    setError(null)
    try {
      setSample({ batch, data: await api<SampleResponse>(`/batches/${batch.id}/sample`) })
    } catch (e) {
      setError(e)
    }
  }

  async function receive(event: FormEvent) {
    event.preventDefault()
    setError(null)
    try {
      const batch = await post<Batch>('/batches', {
        ...form,
        farmId: Number(form.farmId),
        loadSize: Number(form.loadSize),
        truckPlate: form.truckPlate || null,
        driver: form.driver || null,
      })
      setForm({ number: '', farmId: '', gta: '', date: today(), loadSize: '', truckPlate: '', driver: '' })
      await load()
      await showSample(batch)
    } catch (e) {
      setError(e)
    }
  }

  return (
    <section>
      <h1>Recepção de lotes</h1>
      <ErrorMessage error={error} />

      {canReceive && (
        <form className="card form-grid" onSubmit={receive}>
          <h2>Nova recepção</h2>
          <label>
            Fornecedor
            <select value={supplierId} onChange={(e) => setSupplierId(e.target.value)} required>
              <option value="">Selecione</option>
              {suppliers.map((s) => (
                <option key={s.id} value={s.id}>
                  {s.legalName}
                </option>
              ))}
            </select>
          </label>
          <label>
            Granja
            <select value={form.farmId} onChange={(e) => setForm({ ...form, farmId: e.target.value })} required>
              <option value="">Selecione</option>
              {farms.map((f) => (
                <option key={f.id} value={f.id}>
                  {f.name}
                </option>
              ))}
            </select>
          </label>
          <label>
            Número do lote
            <input value={form.number} onChange={(e) => setForm({ ...form, number: e.target.value })} required />
          </label>
          <label>
            GTA
            <input value={form.gta} onChange={(e) => setForm({ ...form, gta: e.target.value })} required />
          </label>
          <label>
            Data
            <input type="date" value={form.date} onChange={(e) => setForm({ ...form, date: e.target.value })} required />
          </label>
          <label>
            Tamanho da carrada (animais)
            <input
              type="number"
              min={1}
              value={form.loadSize}
              onChange={(e) => setForm({ ...form, loadSize: e.target.value })}
              required
            />
          </label>
          <label>
            Placa
            <input value={form.truckPlate} onChange={(e) => setForm({ ...form, truckPlate: e.target.value })} />
          </label>
          <label>
            Motorista
            <input value={form.driver} onChange={(e) => setForm({ ...form, driver: e.target.value })} />
          </label>
          <button type="submit">Registrar recepção</button>
        </form>
      )}

      {sample && (
        <div className="card highlight">
          <h2>Amostra do lote {sample.batch.number}</h2>
          <p>
            Carrada de <strong>{sample.data.loadSize}</strong> animais: marcar <strong>{sample.data.sampleSize}</strong>{' '}
            animais, um a cada {sample.data.interval}, começando pelo nº {sample.data.start} (confiança de{' '}
            {sample.data.confidence * 100}% e margem de {sample.data.marginOfError * 100}%).
          </p>
          <p className="muted">Animais sugeridos: {sample.data.suggestedAnimals.join(', ')}</p>
          <p>Já marcados: {sample.data.markedAnimals}</p>
        </div>
      )}

      <table>
        <thead>
          <tr>
            <th>Lote</th>
            <th>Data</th>
            <th>Fornecedor</th>
            <th>Granja</th>
            <th>Carrada</th>
            <th>Amostra</th>
            <th>Situação</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {batches.map((b) => (
            <tr key={b.id}>
              <td>{b.number}</td>
              <td>{new Date(b.date + 'T00:00').toLocaleDateString('pt-BR')}</td>
              <td>{b.supplierName}</td>
              <td>{b.farmName}</td>
              <td>{b.loadSize}</td>
              <td>{b.sampleSize ?? '—'}</td>
              <td>{batchStatusLabel[b.status]}</td>
              <td>
                <button className="link" onClick={() => showSample(b)}>
                  Ver amostra
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
