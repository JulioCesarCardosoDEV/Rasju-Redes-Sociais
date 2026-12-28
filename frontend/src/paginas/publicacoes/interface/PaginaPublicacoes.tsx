import { Plus } from 'lucide-react'
import { useState } from 'react'

import { excluirPublicacao, type Publicacao } from '@/compartilhado/dados/publicacoes'
import { usePublicacoes } from '@/compartilhado/dados/usePublicacoes'
import { Carregando, ModalConfirmacao } from '@/compartilhado/interface'

import { CardPublicacao } from './CardPublicacao'
import { NovaPublicacaoModal } from './NovaPublicacaoModal'
import styles from './PaginaPublicacoes.module.css'

interface SecaoPublicacoesProps {
  titulo: string
  descricao?: string
  publicacoes: Publicacao[]
  onRemover: (publicacao: Publicacao) => void
}

function SecaoPublicacoes({ titulo, descricao, publicacoes, onRemover }: SecaoPublicacoesProps) {
  if (publicacoes.length === 0) return null

  return (
    <section className={styles.secao} aria-label={titulo}>
      <h2 className={styles.rotuloSecao}>
        {titulo} · {publicacoes.length}
      </h2>
      {descricao && <p className={styles.aviso}>{descricao}</p>}
      <ul className={styles.lista}>
        {publicacoes.map((publicacao) => (
          <li key={publicacao.id}>
            <CardPublicacao publicacao={publicacao} onRemover={onRemover} />
          </li>
        ))}
      </ul>
    </section>
  )
}

export function PaginaPublicacoes() {
  const { carregando, erro, publicacoes, recarregar } = usePublicacoes()
  const [cadastrando, setCadastrando] = useState(false)
  const [paraRemover, setParaRemover] = useState<Publicacao | null>(null)
  const [removendo, setRemovendo] = useState(false)
  const [erroRemocao, setErroRemocao] = useState<string | null>(null)

  async function confirmarRemocao() {
    if (!paraRemover) return
    setRemovendo(true)
    setErroRemocao(null)
    try {
      await excluirPublicacao(paraRemover.id)
      setParaRemover(null)
      recarregar()
    } catch (falha) {
      setParaRemover(null)
      setErroRemocao(falha instanceof Error ? falha.message : 'Não foi possível remover a publicação.')
    } finally {
      setRemovendo(false)
    }
  }

  let conteudo
  if (carregando) {
    conteudo = <Carregando texto="Carregando publicações…" />
  } else if (erro) {
    conteudo = <p className={styles.avisoErro}>Não foi possível carregar as publicações. Tente de novo.</p>
  } else if (publicacoes.length === 0) {
    conteudo = <p className={styles.aviso}>Nenhuma publicação encontrada.</p>
  } else {
    conteudo = (
      <>
        <SecaoPublicacoes
          titulo="Suas publicações"
          publicacoes={publicacoes.filter((p) => p.tipo === 'PROPRIA')}
          onRemover={setParaRemover}
        />
        <SecaoPublicacoes
          titulo="Compartilhadas por você"
          descricao="Os números são da publicação original."
          publicacoes={publicacoes.filter((p) => p.tipo === 'COMPARTILHADA')}
          onRemover={setParaRemover}
        />
      </>
    )
  }

  const mensagemRemocao = paraRemover?.urnRede
    ? 'A publicação será removida daqui e também do LinkedIn. Essa ação não pode ser desfeita.'
    : 'A publicação será removida só do sistema. Ela não tem vínculo com o LinkedIn.'

  return (
    <section className={styles.root}>
      <div className={styles.cabecalho}>
        <h1 className={styles.title}>Publicações</h1>
        <button type="button" className={styles.botaoNova} onClick={() => setCadastrando(true)}>
          <Plus size={16} aria-hidden="true" />
          Nova publicação
        </button>
      </div>
      {erroRemocao && <p className={styles.avisoErro} role="alert">{erroRemocao}</p>}
      {conteudo}
      {cadastrando && (
        <NovaPublicacaoModal onFechar={() => setCadastrando(false)} onCadastrada={recarregar} />
      )}
      <ModalConfirmacao
        aberto={paraRemover !== null}
        titulo="Remover publicação"
        mensagem={mensagemRemocao}
        textoConfirmar={removendo ? 'Removendo…' : 'Remover'}
        onCancelar={() => setParaRemover(null)}
        onConfirmar={confirmarRemocao}
      />
    </section>
  )
}
