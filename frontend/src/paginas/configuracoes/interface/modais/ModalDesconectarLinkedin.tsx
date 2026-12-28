import { ModalConfirmacao } from '@/compartilhado/interface'

interface ModalDesconectarLinkedinProps {
  aberto: boolean
  onConfirmar: () => void
  onCancelar: () => void
}

export function ModalDesconectarLinkedin({ aberto, onConfirmar, onCancelar }: ModalDesconectarLinkedinProps) {
  return (
    <ModalConfirmacao
      aberto={aberto}
      titulo="Desconectar o LinkedIn?"
      mensagem="Sua conta do LinkedIn deixa de ser conectada ao Rasju. Seus dados pessoais continuam salvos, e você pode conectar de novo quando quiser."
      textoConfirmar="Desconectar"
      onConfirmar={onConfirmar}
      onCancelar={onCancelar}
    />
  )
}
