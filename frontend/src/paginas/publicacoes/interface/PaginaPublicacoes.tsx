import { Plus } from 'lucide-react'
import { useState } from 'react'

import { excluirPublicacao, type Publicacao } from '@/compartilhado/dados/publicacoes'
import { usePublicacoes } from '@/compartilhado/dados/usePublicacoes'
import { ATALHOS, CabecalhoPagina, Carregando, DicaAtalho, useAtalho, useToast } from '@/compartilhado/interface'

import { CardPublicacao } from './CardPublicacao'
import { ModalEditarPublicacao } from './modais/ModalEditarPublicacao'
import { ModalRemoverPublicacao } from './modais/ModalRemoverPublicacao'
import { NovaPublicacaoModal } from './modais/NovaPublicacaoModal'
import styles from './PaginaPublicacoes.module.css'

interface SecaoPublicacoesProps {
  titulo: string
  descricao?: string
  ocultarTitulo?: boolean
  publicacoes: Publicacao[]
  onEditar: (publicacao: Publicacao) => void
  onRemover: (publicacao: Publicacao) => void
}

function SecaoPublicacoes({ titulo, descricao, ocultarTitulo, publicacoes, onEditar, onRemover }: SecaoPublicacoesProps) {
  if (publicacoes.length === 0) return null

  return (
    <section className={styles.secao} aria-label={titulo}>
      {!ocultarTitulo && (
        <h2 className={styles.rotuloSecao}>
          {titulo} · {publicacoes.length}
        </h2>
      )}
      {descricao && <p className={styles.aviso}>{descricao}</p>}
      <ul className={styles.lista}>
        {publicacoes.map((publicacao) => (
          <li key={publicacao.id}>
            <CardPublicacao publicacao={publicacao} onEditar={onEditar} onRemover={onRemover} />
          </li>
        ))}
      </ul>
    </section>
  )
}

export function PaginaPublicacoes() {
  const { carregando, erro, publicacoes, recarregar } = usePublicacoes()
  const [cadastrando, setCadastrando] = useState(false)
  const [paraEditar, setParaEditar] = useState<Publicacao | null>(null)
  const [paraRemover, setParaRemover] = useState<Publicacao | null>(null)
  const [removendo, setRemovendo] = useState(false)
  const { mostrar } = useToast()

  const teclasAtalho = useAtalho(ATALHOS.acaoPrincipal, () => setCadastrando(true))

  function publicacaoCadastrada() {
    recarregar()
    mostrar('Publicação cadastrada.')
  }

  async function confirmarRemocao() {
    if (!paraRemover) return
    setRemovendo(true)
    try {
      await excluirPublicacao(paraRemover.id)
      setParaRemover(null)
      recarregar()
      mostrar('Publicação removida.', 'remocao')
    } catch (falha) {
      setParaRemover(null)
      mostrar(falha instanceof Error ? falha.message : 'Não foi possível remover a publicação.', 'erro')
    } finally {
      setRemovendo(false)
    }
  }

  const proprias = publicacoes.filter((p) => p.tipo === 'PROPRIA')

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
          ocultarTitulo
          publicacoes={proprias}
          onEditar={setParaEditar}
          onRemover={setParaRemover}
        />
        <SecaoPublicacoes
          titulo="Compartilhadas por você"
          descricao="Os números são da publicação original."
          publicacoes={publicacoes.filter((p) => p.tipo === 'COMPARTILHADA')}
          onEditar={setParaEditar}
          onRemover={setParaRemover}
        />
      </>
    )
  }

  return (
    <section className={styles.root}>
      <CabecalhoPagina
        titulo="Publicações"
        subtitulo={
          !carregando &&
          !erro &&
          `${proprias.length} ${proprias.length === 1 ? 'publicação salva' : 'publicações salvas'}`
        }
        acao={
          <button type="button" className={styles.botaoNova} onClick={() => setCadastrando(true)} aria-keyshortcuts={teclasAtalho}>
            <Plus size={16} aria-hidden="true" />
            Nova publicação
            <DicaAtalho atalho={ATALHOS.acaoPrincipal} />
          </button>
        }
      />
      {conteudo}
      <ModalEditarPublicacao
        publicacao={paraEditar}
        onFechar={() => setParaEditar(null)}
        onSalva={() => {
          recarregar()
          mostrar('Publicação atualizada.')
        }}
      />
      <NovaPublicacaoModal
        aberto={cadastrando}
        onFechar={() => setCadastrando(false)}
        onCadastrada={publicacaoCadastrada}
      />
      <ModalRemoverPublicacao
        publicacao={paraRemover}
        removendo={removendo}
        onCancelar={() => setParaRemover(null)}
        onConfirmar={confirmarRemocao}
      />
    </section>
  )
}
