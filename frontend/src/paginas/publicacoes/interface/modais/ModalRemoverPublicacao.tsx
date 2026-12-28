import { Trash2 } from 'lucide-react'

import type { Publicacao } from '@/compartilhado/dados/publicacoes'
import { ModalConfirmacao } from '@/compartilhado/interface'

interface ModalRemoverPublicacaoProps {
  publicacao: Publicacao | null
  removendo: boolean
  onCancelar: () => void
  onConfirmar: () => void
}

export function ModalRemoverPublicacao({ publicacao, removendo, onCancelar, onConfirmar }: ModalRemoverPublicacaoProps) {
  const mensagem = publicacao?.urnRede
    ? 'A publicação será removida daqui e também do LinkedIn. Essa ação não pode ser desfeita.'
    : 'A publicação será removida só do sistema. Ela não tem vínculo com o LinkedIn.'

  return (
    <ModalConfirmacao
      aberto={publicacao !== null}
      titulo="Remover publicação"
      mensagem={mensagem}
      textoConfirmar={removendo ? 'Removendo…' : 'Remover'}
      icone={<Trash2 size={20} style={{ color: 'var(--color-danger)' }} />}
      onCancelar={onCancelar}
      onConfirmar={onConfirmar}
    />
  )
}
