// User manual (RF23). The step-by-step content per screen and profile comes later.
export default function ManualPage() {
  return (
    <section>
      <h1>Manual de uso</h1>
      <div className="card">
        <h2>Fluxo do sistema</h2>
        <ol>
          <li>O operador de recepção registra a chegada do lote, com GTA e tamanho da carrada.</li>
          <li>O sistema calcula quantos animais marcar e sugere quais.</li>
          <li>Na linha, o operador de tipificação lança os pesos e as medidas de cada animal marcado.</li>
          <li>O sistema calcula os indicadores e a classe da carne (Premium, PSE, DFD ou RN).</li>
          <li>O veterinário revisa, valida o lote e assina o laudo.</li>
        </ol>
        <p className="muted">O passo a passo de cada tela por perfil será adicionado aqui.</p>
      </div>
    </section>
  )
}
