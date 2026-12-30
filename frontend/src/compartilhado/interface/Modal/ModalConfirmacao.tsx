import type { ReactNode } from 'react'

import { Modal } from './Modal'
import { TextoModal } from './TextoModal'
import styles from './ModalConfirmacao.module.css'

interface ModalConfirmacaoProps {
  aberto: boolean
  titulo: string
  mensagem: string
  textoConfirmar: string
  onConfirmar: () => void
  onCancelar: () => void
  icone?: ReactNode
  corIcone?: string
}

export function ModalConfirmacao({
  aberto,
  titulo,
  mensagem,
  textoConfirmar,
  onConfirmar,
  onCancelar,
  icone,
  corIcone,
}: ModalConfirmacaoProps) {
  return (
    <Modal aberto={aberto} titulo={titulo} onFechar={onCancelar} icone={icone} corIcone={corIcone}>
      <TextoModal>{mensagem}</TextoModal>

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
