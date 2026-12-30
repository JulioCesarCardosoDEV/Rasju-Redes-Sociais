import { useId, useState, type FormEvent } from 'react'
import { Pencil } from 'lucide-react'

import { atualizarPublicacao, type Publicacao } from '@/compartilhado/dados/publicacoes'
import { Modal, TextoModal } from '@/compartilhado/interface'

import styles from './ModalEditarPublicacao.module.css'

interface ModalEditarPublicacaoProps {
  publicacao: Publicacao | null
  onFechar: () => void
  onSalva: () => void
}

interface FormularioEdicaoProps {
  publicacao: Publicacao
  onFechar: () => void
  onSalva: () => void
}

function FormularioEdicao({ publicacao, onFechar, onSalva }: FormularioEdicaoProps) {
  const [assunto, setAssunto] = useState(publicacao.assunto ?? '')
  const [url, setUrl] = useState(publicacao.url ?? '')
  const [enviando, setEnviando] = useState(false)
  const [erro, setErro] = useState<string | null>(null)
  const idAssunto = useId()
  const idUrl = useId()

  async function enviar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    if (!assunto.trim()) {
      setErro('Escreva o texto da publicação.')
      return
    }

    setEnviando(true)
    setErro(null)
    try {
      await atualizarPublicacao(publicacao.id, { assunto, url: url.trim() })
      onSalva()
      onFechar()
    } catch (falha) {
      setErro(falha instanceof Error ? falha.message : 'Não foi possível salvar a publicação.')
    } finally {
      setEnviando(false)
    }
  }

  return (
    <form className={styles.form} onSubmit={enviar}>
      <TextoModal>
        A alteração vale só para o que está salvo no Rasju. O post no LinkedIn não muda, e as métricas continuam as da rede.
      </TextoModal>

      <div className={styles.campo}>
        <label htmlFor={idAssunto}>Texto</label>
        <textarea
          id={idAssunto}
          rows={4}
          value={assunto}
          onChange={(evento) => setAssunto(evento.target.value)}
          required
        />
      </div>

      <div className={styles.campo}>
        <label htmlFor={idUrl}>Link da publicação (opcional)</label>
        <input
          id={idUrl}
          type="url"
          placeholder="https://www.linkedin.com/feed/update/..."
          value={url}
          onChange={(evento) => setUrl(evento.target.value)}
        />
      </div>

      {erro && <p className={styles.erro} role="alert">{erro}</p>}

      <div className={styles.acoes}>
        <button type="button" className={styles.cancelar} onClick={onFechar}>
          Cancelar
        </button>
        <button type="submit" className={styles.salvar} disabled={enviando}>
          {enviando ? 'Salvando…' : 'Salvar'}
        </button>
      </div>
    </form>
  )
}

export function ModalEditarPublicacao({ publicacao, onFechar, onSalva }: ModalEditarPublicacaoProps) {
  return (
    <Modal
      aberto={publicacao !== null}
      titulo="Editar publicação"
      onFechar={onFechar}
      largura="min(560px, calc(100vw - 64px))"
      icone={<Pencil size={20} />}
    >
      {publicacao && <FormularioEdicao publicacao={publicacao} onFechar={onFechar} onSalva={onSalva} />}
    </Modal>
  )
}
