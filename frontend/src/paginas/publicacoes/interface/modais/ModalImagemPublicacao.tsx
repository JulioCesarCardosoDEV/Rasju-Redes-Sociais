import { Modal } from '@/compartilhado/interface'

import styles from './ModalImagemPublicacao.module.css'

interface ModalImagemPublicacaoProps {
  aberto: boolean
  titulo: string
  src: string
  onFechar: () => void
}

export function ModalImagemPublicacao({ aberto, titulo, src, onFechar }: ModalImagemPublicacaoProps) {
  return (
    <Modal
      aberto={aberto}
      titulo={titulo}
      onFechar={onFechar}
      largura="min(960px, calc(100vw - 64px))"
      comBotaoFechar
    >
      <img className={styles.imagem} src={src} alt={titulo} />
    </Modal>
  )
}
