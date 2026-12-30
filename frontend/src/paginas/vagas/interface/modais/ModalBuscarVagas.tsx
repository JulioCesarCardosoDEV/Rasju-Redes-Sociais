import { Search } from 'lucide-react'
import { useId, useState, type FormEvent } from 'react'

import { buscarNovasVagas, type Vaga } from '@/compartilhado/dados/vagas'
import { Modal } from '@/compartilhado/interface'

import styles from './ModalBuscarVagas.module.css'

interface ModalBuscarVagasProps {
  aberto: boolean
  onFechar: () => void
  onBuscou: () => void
}

function FormularioBuscaVagas({ onBuscou }: { onBuscou: () => void }) {
  const idTermo = useId()
  const idLocal = useId()
  const [termo, setTermo] = useState('')
  const [localizacao, setLocalizacao] = useState('')
  const [buscando, setBuscando] = useState(false)
  const [erro, setErro] = useState<string | null>(null)
  const [encontradas, setEncontradas] = useState<Vaga[] | null>(null)

  async function enviar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    if (!termo.trim()) {
      setErro('Informe o que procurar.')
      return
    }
    setBuscando(true)
    setErro(null)
    try {
      const vagas = await buscarNovasVagas(termo.trim(), localizacao.trim())
      setEncontradas(vagas)
      onBuscou()
    } catch (falha) {
      setErro(falha instanceof Error ? falha.message : 'Não foi possível buscar vagas.')
    } finally {
      setBuscando(false)
    }
  }

  return (
    <form className={styles.form} onSubmit={enviar}>
      <div className={styles.campo}>
        <label htmlFor={idTermo}>O que procurar</label>
        <input
          id={idTermo}
          type="text"
          value={termo}
          onChange={(evento) => setTermo(evento.target.value)}
          placeholder="Ex.: desenvolvedor java júnior"
          maxLength={500}
          autoFocus
        />
      </div>

      <div className={styles.campo}>
        <label htmlFor={idLocal}>Local (opcional)</label>
        <input
          id={idLocal}
          type="text"
          value={localizacao}
          onChange={(evento) => setLocalizacao(evento.target.value)}
          placeholder="Ex.: São Paulo ou Brazil"
          maxLength={500}
        />
      </div>

      {erro && <p className={styles.erro} role="alert">{erro}</p>}

      <div className={styles.acoes}>
        <button type="submit" className={styles.buscar} disabled={buscando}>
          <Search size={16} aria-hidden="true" />
          {buscando ? 'Buscando…' : 'Buscar'}
        </button>
      </div>

      {encontradas && (
        <section className={styles.resultado} aria-label="Resultado da busca">
          <h3 className={styles.rotulo}>
            {encontradas.length === 0
              ? 'Nenhuma vaga encontrada'
              : `${encontradas.length} vagas encontradas e salvas`}
          </h3>
          <ul className={styles.lista}>
            {encontradas.map((vaga) => (
              <li key={vaga.jobId} className={styles.item}>
                <span className={styles.itemTitulo}>{vaga.titulo}</span>
                <span className={styles.itemDetalhe}>
                  {vaga.empresa}
                  {vaga.localizacao && ` · ${vaga.localizacao}`}
                </span>
              </li>
            ))}
          </ul>
        </section>
      )}
    </form>
  )
}

export function ModalBuscarVagas({ aberto, onFechar, onBuscou }: ModalBuscarVagasProps) {
  return (
    <Modal aberto={aberto} titulo="Buscar vagas" onFechar={onFechar} largura="min(560px, calc(100vw - 64px))">
      {aberto && <FormularioBuscaVagas onBuscou={onBuscou} />}
    </Modal>
  )
}
