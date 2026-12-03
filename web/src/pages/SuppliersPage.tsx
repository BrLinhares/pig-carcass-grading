import { useEffect, useState, type FormEvent } from 'react'
import { api, post } from '../api/client'
import type { Farm, Page, Supplier } from '../api/types'
import ErrorMessage from '../components/ErrorMessage'

// Pig suppliers and their farms (RF05).
export default function SuppliersPage() {
  const [suppliers, setSuppliers] = useState<Supplier[]>([])
  const [selected, setSelected] = useState<Supplier | null>(null)
  const [farms, setFarms] = useState<Farm[]>([])
  const [error, setError] = useState<unknown>(null)
  const [form, setForm] = useState({ legalName: '', taxId: '', address: '', phone: '', email: '' })
  const [farmForm, setFarmForm] = useState({ name: '', city: '', state: '' })

  const load = () =>
    api<Page<Supplier>>('/suppliers?sort=legalName,asc&size=100')
      .then((page) => setSuppliers(page.content))
      .catch(setError)

  useEffect(() => {
    load()
  }, [])

  useEffect(() => {
    if (selected) api<Farm[]>(`/suppliers/${selected.id}/farms`).then(setFarms).catch(setError)
  }, [selected])

  async function addSupplier(event: FormEvent) {
    event.preventDefault()
    setError(null)
    try {
      await post<Supplier>('/suppliers', { ...form, email: form.email || null })
      setForm({ legalName: '', taxId: '', address: '', phone: '', email: '' })
      await load()
    } catch (e) {
      setError(e)
    }
  }

  async function addFarm(event: FormEvent) {
    event.preventDefault()
    if (!selected) return
    setError(null)
    try {
      const farm = await post<Farm>(`/suppliers/${selected.id}/farms`, {
        ...farmForm,
        state: farmForm.state || null,
      })
      setFarms([...farms, farm])
      setFarmForm({ name: '', city: '', state: '' })
    } catch (e) {
      setError(e)
    }
  }

  return (
    <section>
      <h1>Fornecedores de suínos</h1>
      <ErrorMessage error={error} />
      <form className="card form-grid" onSubmit={addSupplier}>
        <h2>Novo fornecedor</h2>
        <label>
          Razão social
          <input value={form.legalName} onChange={(e) => setForm({ ...form, legalName: e.target.value })} required />
        </label>
        <label>
          CPF/CNPJ
          <input value={form.taxId} onChange={(e) => setForm({ ...form, taxId: e.target.value })} required />
        </label>
        <label>
          Logradouro
          <input value={form.address} onChange={(e) => setForm({ ...form, address: e.target.value })} />
        </label>
        <label>
          Telefone
          <input value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
        </label>
        <label>
          E-mail
          <input type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
        </label>
        <button type="submit">Cadastrar</button>
      </form>

      <table>
        <thead>
          <tr>
            <th>Razão social</th>
            <th>CPF/CNPJ</th>
            <th>Situação</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {suppliers.map((s) => (
            <tr key={s.id} className={selected?.id === s.id ? 'selected' : ''}>
              <td>{s.legalName}</td>
              <td>{s.taxId}</td>
              <td>{s.active ? 'Ativo' : 'Inativo'}</td>
              <td>
                <button className="link" onClick={() => setSelected(s)}>
                  Granjas
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {selected && (
        <div className="card">
          <h2>Granjas de {selected.legalName}</h2>
          <ul>
            {farms.map((f) => (
              <li key={f.id}>
                {f.name}
                {f.city ? ` (${f.city}${f.state ? '/' + f.state : ''})` : ''}
              </li>
            ))}
          </ul>
          <form className="form-grid" onSubmit={addFarm}>
            <label>
              Nome da granja
              <input value={farmForm.name} onChange={(e) => setFarmForm({ ...farmForm, name: e.target.value })} required />
            </label>
            <label>
              Município
              <input value={farmForm.city} onChange={(e) => setFarmForm({ ...farmForm, city: e.target.value })} />
            </label>
            <label>
              UF
              <input
                maxLength={2}
                value={farmForm.state}
                onChange={(e) => setFarmForm({ ...farmForm, state: e.target.value })}
              />
            </label>
            <button type="submit">Adicionar granja</button>
          </form>
        </div>
      )}
    </section>
  )
}
