import { CircleAlert, CircleCheck, Trash2, X } from 'lucide-react'

import type { TipoToast } from './contextoToast'

import styles from './Toast.module.css'

const classeToast: Record<TipoToast, string> = {
  sucesso: styles.toast,
  erro: `${styles.toast} ${styles.erro}`,
  remocao: `${styles.toast} ${styles.remocao}`,
}

const iconeToast: Record<TipoToast, typeof CircleCheck> = {
  sucesso: CircleCheck,
  erro: CircleAlert,
  remocao: Trash2,
}

interface ToastProps {
  mensagem: string
  tipo: TipoToast
  onFechar: () => void
}

export function Toast({ mensagem, tipo, onFechar }: ToastProps) {
  const Icone = iconeToast[tipo]

  return (
    <div className={classeToast[tipo]} role={tipo === 'erro' ? 'alert' : 'status'} onClick={onFechar}>
      <Icone className={styles.icone} size={20} aria-hidden="true" />
      <p className={tipo === 'remocao' ? styles.mensagemDestaque : styles.mensagem}>{mensagem}</p>
      <button type="button" className={styles.fechar} aria-label="Fechar aviso">
        <X size={14} aria-hidden="true" />
      </button>
    </div>
  )
}
