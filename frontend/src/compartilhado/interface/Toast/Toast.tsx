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
  saindo: boolean
  onFechar: () => void
}

export function Toast({ mensagem, tipo, saindo, onFechar }: ToastProps) {
  const Icone = iconeToast[tipo]
  const classe = saindo ? `${classeToast[tipo]} ${styles.saindo}` : classeToast[tipo]

  return (
    <div className={classe} role={tipo === 'erro' ? 'alert' : 'status'} onClick={onFechar}>
      <Icone className={styles.icone} size={20} aria-hidden="true" />
      <p className={tipo === 'remocao' ? styles.mensagemDestaque : styles.mensagem}>{mensagem}</p>
      <button type="button" className={styles.fechar} aria-label="Fechar aviso">
        <X size={14} aria-hidden="true" />
      </button>
    </div>
  )
}
