import { Modal } from './Modal'
import styles from './ModalConfirmacao.module.css'

interface ModalConfirmacaoProps {
  aberto: boolean
  titulo: string
  mensagem: string
  textoConfirmar: string
  onConfirmar: () => void
  onCancelar: () => void
}

export function ModalConfirmacao({
  aberto,
  titulo,
  mensagem,
  textoConfirmar,
  onConfirmar,
  onCancelar,
}: ModalConfirmacaoProps) {
  return (
    <Modal aberto={aberto} titulo={titulo} onFechar={onCancelar}>
      <p className={styles.mensagem}>{mensagem}</p>

      <div className={styles.acoes}>
        <button type="button" className={styles.botaoCancelar} onClick={onCancelar} autoFocus>
          Cancelar
        </button>
        <button type="button" className={styles.botaoPerigo} onClick={onConfirmar}>
          {textoConfirmar}
        </button>
      </div>
    </Modal>
  )
}
