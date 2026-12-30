import { useEffect, useId, useRef, type CSSProperties, type ReactNode } from 'react'
import { X } from 'lucide-react'

import styles from './Modal.module.css'

interface ModalProps {
  aberto: boolean
  titulo: string
  children: ReactNode
  onFechar: () => void
  largura?: string
  icone?: ReactNode
  corIcone?: string
  comBotaoFechar?: boolean
}

export function Modal({ aberto, titulo, children, onFechar, largura, icone, corIcone, comBotaoFechar }: ModalProps) {
  const dialogRef = useRef<HTMLDialogElement>(null)
  const idTitulo = useId()

  useEffect(() => {
    const dialog = dialogRef.current
    if (!dialog) return

    if (aberto && !dialog.open) dialog.showModal()
    if (!aberto && dialog.open) dialog.close()
  }, [aberto])

  function handleTeclado(evento: React.KeyboardEvent<HTMLDialogElement>) {
    if (evento.key !== 'Tab' || !dialogRef.current) return

    const focaveis = Array.from(
      dialogRef.current.querySelectorAll<HTMLElement>(
        'button:not([disabled]), a[href], input:not([disabled]), select:not([disabled]), textarea:not([disabled]), [tabindex]:not([tabindex="-1"])',
      ),
    )
    if (focaveis.length === 0) return

    const primeiro = focaveis[0]
    const ultimo = focaveis[focaveis.length - 1]
    const ativo = document.activeElement

    if (evento.shiftKey && (ativo === primeiro || !dialogRef.current.contains(ativo))) {
      evento.preventDefault()
      ultimo.focus()
    } else if (!evento.shiftKey && (ativo === ultimo || !dialogRef.current.contains(ativo))) {
      evento.preventDefault()
      primeiro.focus()
    }
  }

  return (
    <dialog
      ref={dialogRef}
      className={styles.dialog}
      style={largura ? { width: largura } : undefined}
      aria-labelledby={idTitulo}
      onKeyDown={handleTeclado}
      onCancel={(evento) => {
        evento.preventDefault()
        onFechar()
      }}
      onClick={(evento) => {
        if (evento.target === evento.currentTarget) onFechar()
      }}
    >
      <div className={styles.conteudo}>
        <div className={styles.cabecalho}>
          {icone && (
            <span
              className={styles.icone}
              style={corIcone ? ({ '--cor-icone': corIcone } as CSSProperties) : undefined}
              aria-hidden="true"
            >
              {icone}
            </span>
          )}
          <h2 id={idTitulo} className={styles.titulo}>
            {titulo}
          </h2>
          {comBotaoFechar && (
            <button type="button" className={styles.fechar} onClick={onFechar} aria-label="Fechar">
              <X size={18} />
            </button>
          )}
        </div>
        {children}
      </div>
    </dialog>
  )
}
