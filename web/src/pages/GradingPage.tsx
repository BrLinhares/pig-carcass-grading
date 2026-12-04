import { useEffect, useState, type FormEvent } from 'react'
import { api, ApiError, patch, post, put } from '../api/client'
import type { Batch, Carcass, MeatQuality, Page, Pig } from '../api/types'
import { batchStatusLabel, formatNumber, meatClassLabel } from '../labels'
import ErrorMessage from '../components/ErrorMessage'

type Fields = Record<string, string>

// Field name in the API -> label on screen. Weights are of the left half carcass.
const carcassFields: [string, string][] = [
  ['hotWeightKg', 'Peso da meia carcaça quente (kg)'],
  ['chilledWeightKg', 'Peso da meia carcaça resfriada (kg)'],
  ['temperatureC', 'Temperatura (°C)'],
  ['backfatFirstRibMm', 'Toucinho na 1ª costela (mm)'],
  ['backfatLastRibMm', 'Toucinho na última costela (mm)'],
  ['backfatLumbarMm', 'Toucinho na vértebra lombar (mm)'],
  ['muscleDepthMm', 'Profundidade do músculo (mm)'],
  ['loinEyeAreaCm2', 'Área do longissimus dorsi (cm²)'],
  ['fatAreaCm2', 'Área de gordura (cm²)'],
]

const qualityFields: [string, string][] = [
  ['phInitial', 'pH inicial (45 min)'],
  ['phFinal', 'pH final (24 h)'],
  ['colorL', 'Cor L'],
  ['colorA', 'Cor a'],
  ['colorB', 'Cor b'],
  ['sampleInitialWeightG', 'Peso inicial da amostra (g)'],
  ['sampleFinalWeightG', 'Peso final da amostra (g)'],
]

function toNumbers(fields: Fields) {
  return Object.fromEntries(Object.entries(fields).map(([k, v]) => [k, v === '' ? null : Number(v.replace(',', '.'))]))
}

// Grading line (UC03, UC11): keyboard only, Enter saves; the API returns the calculated values.
export default function GradingPage() {
  const [batches, setBatches] = useState<Batch[]>([])
  const [batch, setBatch] = useState<Batch | null>(null)
  const [pigs, setPigs] = useState<Pig[]>([])
  const [pig, setPig] = useState<Pig | null>(null)
  const [newPig, setNewPig] = useState({ number: '', liveWeightKg: '' })
  const [measures, setMeasures] = useState<Fields>({})
  const [quality, setQuality] = useState<Fields>({})
  const [carcass, setCarcass] = useState<Carcass | null>(null)
  const [meat, setMeat] = useState<MeatQuality | null>(null)
  const [confirmRange, setConfirmRange] = useState(false)
  const [error, setError] = useState<unknown>(null)

  const loadBatches = () =>
    api<Page<Batch>>('/batches?sort=date,desc&size=50')
      .then((page) => setBatches(page.content.filter((b) => b.status === 'RECEIVED' || b.status === 'IN_SLAUGHTER')))
      .catch(setError)

  useEffect(() => {
    loadBatches()
  }, [])

  useEffect(() => {
    setPig(null)
    setPigs([])
    if (batch) api<Pig[]>(`/batches/${batch.id}/pigs`).then(setPigs).catch(setError)
  }, [batch])

  function selectPig(p: Pig) {
    setPig(p)
    setMeasures({})
    setQuality({})
    setCarcass(null)
    setMeat(null)
    setConfirmRange(false)
  }

  async function startSlaughter() {
    if (!batch) return
    try {
      setBatch(await patch<Batch>(`/batches/${batch.id}/status`, { action: 'START_SLAUGHTER' }))
      await loadBatches()
    } catch (e) {
      setError(e)
    }
  }

  async function markPig(event: FormEvent) {
    event.preventDefault()
    if (!batch) return
    setError(null)
    try {
      const created = await post<Pig>(`/batches/${batch.id}/pigs`, {
        number: Number(newPig.number),
        liveWeightKg: newPig.liveWeightKg ? Number(newPig.liveWeightKg.replace(',', '.')) : null,
      })
      setPigs([...pigs, created])
      setNewPig({ number: '', liveWeightKg: '' })
      selectPig(created)
    } catch (e) {
      setError(e)
    }
  }

  async function saveCarcass(event: FormEvent) {
    event.preventDefault()
    if (!pig) return
    setError(null)
    try {
      setCarcass(await put<Carcass>(`/pigs/${pig.id}/carcass`, { ...toNumbers(measures), confirmOutOfRange: confirmRange }))
    } catch (e) {
      if (e instanceof ApiError && e.rule === 'RN03') setConfirmRange(true)
      setError(e)
    }
  }

  async function saveQuality(event: FormEvent) {
    event.preventDefault()
    if (!carcass) return
    setError(null)
    try {
      setMeat(await put<MeatQuality>(`/carcasses/${carcass.id}/quality`, toNumbers(quality)))
    } catch (e) {
      setError(e)
    }
  }

  return (
    <section>
      <h1>Linha de tipificação</h1>
      <ErrorMessage error={error} />

      <div className="card form-grid">
        <label>
          Lote
          <select
            value={batch?.id ?? ''}
            onChange={(e) => setBatch(batches.find((b) => b.id === Number(e.target.value)) ?? null)}
          >
            <option value="">Selecione</option>
            {batches.map((b) => (
              <option key={b.id} value={b.id}>
                {b.number} · {b.supplierName} · {batchStatusLabel[b.status]}
              </option>
            ))}
          </select>
        </label>
        {batch?.status === 'RECEIVED' && <button onClick={startSlaughter}>Iniciar abate</button>}
      </div>

      {batch && (
        <div className="card">
          <h2>Animais marcados</h2>
          <div className="chips">
            {pigs.map((p) => (
              <button key={p.id} className={pig?.id === p.id ? 'chip active' : 'chip'} onClick={() => selectPig(p)}>
                nº {p.number}
              </button>
            ))}
          </div>
          <form className="form-grid" onSubmit={markPig}>
            <label>
              Número do animal
              <input
                type="number"
                min={1}
                value={newPig.number}
                onChange={(e) => setNewPig({ ...newPig, number: e.target.value })}
                required
              />
            </label>
            <label>
              Peso vivo (kg)
              <input
                inputMode="decimal"
                value={newPig.liveWeightKg}
                onChange={(e) => setNewPig({ ...newPig, liveWeightKg: e.target.value })}
              />
            </label>
            <button type="submit">Marcar animal</button>
          </form>
        </div>
      )}

      {pig && (
        <div className="grading">
          <form className="card form-grid big" onSubmit={saveCarcass}>
            <h2>Carcaça do animal nº {pig.number}</h2>
            {carcassFields.map(([name, label]) => (
              <label key={name}>
                {label}
                <input
                  inputMode="decimal"
                  value={measures[name] ?? ''}
                  onChange={(e) => setMeasures({ ...measures, [name]: e.target.value })}
                />
              </label>
            ))}
            {confirmRange && (
              <label className="inline">
                <input type="checkbox" checked={confirmRange} onChange={(e) => setConfirmRange(e.target.checked)} />
                Confirmo os valores fora da faixa
              </label>
            )}
            <button type="submit">Salvar e calcular</button>
          </form>

          {carcass && (
            <div className="card result">
              <h2>Resultado</h2>
              <dl>
                <dt>Gordura média</dt>
                <dd>{formatNumber(carcass.averageBackfatMm)} mm</dd>
                <dt>Rendimento da carcaça</dt>
                <dd>{formatNumber(carcass.carcassYieldPct)}%</dd>
                <dt>Carcaça total</dt>
                <dd>{formatNumber(carcass.totalCarcassKg)} kg</dd>
                <dt>Perda no resfriamento</dt>
                <dd>{formatNumber(carcass.chillingLossPct)}%</dd>
                <dt>Rendimento de carne (RCMR)</dt>
                <dd>{formatNumber(carcass.leanMeatYieldPct)}%</dd>
                <dt>Carne resfriada</dt>
                <dd>{formatNumber(carcass.chilledLeanMeatKg)} kg</dd>
                <dt>Relação carne:gordura</dt>
                <dd>{formatNumber(carcass.leanToFatRatio)}</dd>
              </dl>
            </div>
          )}

          {carcass && (
            <form className="card form-grid big" onSubmit={saveQuality}>
              <h2>Qualidade da carne</h2>
              {qualityFields.map(([name, label]) => (
                <label key={name}>
                  {label}
                  <input
                    inputMode="decimal"
                    value={quality[name] ?? ''}
                    onChange={(e) => setQuality({ ...quality, [name]: e.target.value })}
                  />
                </label>
              ))}
              <button type="submit">Salvar e classificar</button>
            </form>
          )}

          {meat && (
            <div className={`card result class-${meat.meatClass.toLowerCase()}`}>
              <h2>Classe: {meatClassLabel[meat.meatClass]}</h2>
              {meat.needsReview && <p>Destacada para revisão do veterinário.</p>}
              <dl>
                <dt>ΔpH</dt>
                <dd>{formatNumber(meat.deltaPh)}</dd>
                <dt>Tonalidade</dt>
                <dd>{formatNumber(meat.hueDegrees)}°</dd>
                <dt>Croma</dt>
                <dd>{formatNumber(meat.chroma)}</dd>
                <dt>Perda de água</dt>
                <dd>{formatNumber(meat.waterLossPct)}%</dd>
              </dl>
            </div>
          )}
        </div>
      )}
    </section>
  )
}
