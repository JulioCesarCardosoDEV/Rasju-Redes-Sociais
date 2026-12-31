const FIOS = 7
const PASSO = 14
const INCLINACAO = 0.35
const ALCANCE_PONTEIRO = 120
const FORCA_PONTEIRO = 42
const RASTRO = 130
const FIOS_POR_LATERAL = 2
const ESPACO_LATERAL = 9

export function animarFios(tela: HTMLCanvasElement) {
  const contexto = tela.getContext('2d')
  if (!contexto) return () => {}

  const semMovimento = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  const estilo = getComputedStyle(tela)
  const corFio = estilo.getPropertyValue('--color-linha-fundo').trim()
  const corPulso = estilo.getPropertyValue('--color-primary').trim()

  let largura = 0
  let altura = 0
  let quadro = 0
  const ponteiro = { x: -1000, y: -1000 }
  const suave = { x: -1000, y: -1000 }

  function alturaDoFio(indice: number, x: number, segundos: number) {
    const base = altura * (0.12 + indice * 0.2) - x * INCLINACAO + largura * INCLINACAO * 0.4
    const onda =
      Math.sin(x * 0.004 + segundos * 0.35 + indice * 1.7) * 38 +
      Math.sin(x * 0.0095 - segundos * 0.22 + indice * 3.1) * 16
    const y = base + onda

    const distanciaX = x - suave.x
    const distanciaY = y - suave.y
    const proximidade = Math.exp(-(distanciaX ** 2 + distanciaY ** 2) / (2 * ALCANCE_PONTEIRO ** 2))

    return y + Math.sign(distanciaY) * proximidade * FORCA_PONTEIRO
  }

  function tracar(indice: number, inicio: number, fim: number, segundos: number) {
    contexto!.beginPath()
    for (let x = inicio; x < fim; x += PASSO) contexto!.lineTo(x, alturaDoFio(indice, x, segundos))
    contexto!.lineTo(fim, alturaDoFio(indice, fim, segundos))
    contexto!.stroke()
  }

  function desenharPulso(indice: number, segundos: number) {
    const percurso = (segundos * (0.05 + (indice % 3) * 0.018) + indice * 0.37) % 1
    const x = percurso * (largura + RASTRO * 2) - RASTRO
    const y = alturaDoFio(indice, x, segundos)
    const degrade = contexto!.createLinearGradient(x - RASTRO, 0, x, 0)
    degrade.addColorStop(0, 'transparent')
    degrade.addColorStop(1, corPulso)

    contexto!.globalAlpha = 0.35
    contexto!.strokeStyle = degrade
    contexto!.lineWidth = 1.5
    tracar(indice, x - RASTRO, x, segundos)

    contexto!.fillStyle = corPulso
    contexto!.beginPath()
    contexto!.arc(x, y, 2, 0, Math.PI * 2)
    contexto!.fill()
    contexto!.globalAlpha = 1
  }

  /** Fios verticais nas margens, com luzes subindo. */
  function desenharLateral(lado: 0 | 1, indice: number, segundos: number) {
    const distancia = 7 + indice * ESPACO_LATERAL
    const base = lado === 0 ? distancia : largura - distancia
    const larguraDoFio = (y: number) => base + Math.sin(y * 0.014 + segundos * 0.9 + indice * 2 + lado * 3) * 4

    function tracarTrecho(inicio: number, fim: number) {
      contexto!.beginPath()
      for (let y = inicio; y < fim; y += PASSO) contexto!.lineTo(larguraDoFio(y), y)
      contexto!.lineTo(larguraDoFio(fim), fim)
      contexto!.stroke()
    }

    contexto!.strokeStyle = corPulso
    contexto!.globalAlpha = 0.22
    contexto!.lineWidth = 1
    tracarTrecho(0, altura)
    contexto!.globalAlpha = 1
    if (semMovimento) return

    const percurso = (segundos * (0.11 + indice * 0.035) + indice * 0.33 + lado * 0.5) % 1
    const y = altura + RASTRO - percurso * (altura + RASTRO * 2)
    const degrade = contexto!.createLinearGradient(0, y + RASTRO, 0, y)
    degrade.addColorStop(0, 'transparent')
    degrade.addColorStop(1, corPulso)

    contexto!.strokeStyle = degrade
    contexto!.lineWidth = 3
    tracarTrecho(y, y + RASTRO)

    contexto!.fillStyle = corPulso
    contexto!.shadowColor = corPulso
    contexto!.shadowBlur = 12
    contexto!.beginPath()
    contexto!.arc(larguraDoFio(y), y, 3.5, 0, Math.PI * 2)
    contexto!.fill()
    contexto!.shadowBlur = 0
  }

  function desenhar(instante: number) {
    const segundos = instante / 1000
    suave.x += (ponteiro.x - suave.x) * 0.08
    suave.y += (ponteiro.y - suave.y) * 0.08
    contexto!.clearRect(0, 0, largura, altura)

    for (let indice = 0; indice < FIOS; indice++) {
      contexto!.strokeStyle = corFio
      contexto!.lineWidth = 1
      tracar(indice, 0, largura, segundos)
      if (!semMovimento) desenharPulso(indice, segundos)
    }

    for (let indice = 0; indice < FIOS_POR_LATERAL; indice++) {
      desenharLateral(0, indice, segundos)
      desenharLateral(1, indice, segundos)
    }

    if (!semMovimento) quadro = requestAnimationFrame(desenhar)
  }

  function redimensionar() {
    const densidade = window.devicePixelRatio || 1
    largura = tela.clientWidth
    altura = tela.clientHeight
    tela.width = largura * densidade
    tela.height = altura * densidade
    contexto!.setTransform(densidade, 0, 0, densidade, 0, 0)
    cancelAnimationFrame(quadro)
    desenhar(performance.now())
  }

  function acompanharPonteiro(evento: PointerEvent) {
    const area = tela.getBoundingClientRect()
    ponteiro.x = evento.clientX - area.left
    ponteiro.y = evento.clientY - area.top
  }

  const observador = new ResizeObserver(redimensionar)
  observador.observe(tela)
  if (!semMovimento) window.addEventListener('pointermove', acompanharPonteiro, { passive: true })

  return () => {
    cancelAnimationFrame(quadro)
    observador.disconnect()
    window.removeEventListener('pointermove', acompanharPonteiro)
  }
}
