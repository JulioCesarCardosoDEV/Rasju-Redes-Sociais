import { Plus } from 'lucide-react'
import { useState } from 'react'

import { buscarPublicacoes, excluirPublicacao, type Publicacao } from '@/compartilhado/dados/publicacoes'
import { usePublicacoes } from '@/compartilhado/dados/usePublicacoes'
import { useResultados } from '@/compartilhado/dados/useResultados'
import { ATALHOS, BarraFiltros, CabecalhoPagina, Carregando, DicaAtalho, GradeCards, useAtalho, useToast, type Filtro } from '@/compartilhado/interface'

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
    <section className={`${styles.secao} ${ocultarTitulo ? '' : styles.secaoComTitulo}`} aria-label={titulo}>
      {!ocultarTitulo && (
        <div className={styles.cabecalhoSecao}>
          <div className={styles.textosSecao}>
            <h2 className={styles.rotuloSecao}>
              {titulo} · {publicacoes.length}
            </h2>
            {descricao && <p className={styles.aviso}>{descricao}</p>}
          </div>
        </div>
      )}
      <GradeCards unidaAoTopo>
        {publicacoes.map((publicacao) => (
          <li key={publicacao.id}>
            <CardPublicacao publicacao={publicacao} onEditar={onEditar} onRemover={onRemover} />
          </li>
        ))}
      </GradeCards>
    </section>
  )
}

const FILTROS: Filtro[] = [
  {
    nome: 'tipo',
    rotulo: 'Todos os tipos',
    opcoes: [
      { valor: 'PROPRIA', rotulo: 'Suas publicações' },
      { valor: 'COMPARTILHADA', rotulo: 'Compartilhadas' },
    ],
  },
  {
    nome: 'comImagem',
    rotulo: 'Com e sem imagem',
    opcoes: [
      { valor: 'true', rotulo: 'Com imagem' },
      { valor: 'false', rotulo: 'Sem imagem' },
    ],
  },
  {
    nome: 'ordem',
    rotulo: 'Ordem original',
    opcoes: [
      { valor: 'CURTIDAS', rotulo: 'Mais curtidas' },
      { valor: 'COMENTARIOS', rotulo: 'Mais comentários' },
      { valor: 'COMPARTILHAMENTOS', rotulo: 'Mais compartilhamentos' },
      { valor: 'IMPRESSOES', rotulo: 'Mais impressões' },
    ],
  },
]

export function PaginaPublicacoes() {
  const { carregando, erro, publicacoes, recarregar } = usePublicacoes()
  const [cadastrando, setCadastrando] = useState(false)
  const [paraEditar, setParaEditar] = useState<Publicacao | null>(null)
  const [paraRemover, setParaRemover] = useState<Publicacao | null>(null)
  const [removendo, setRemovendo] = useState(false)
  const { mostrar } = useToast()
  const [valores, setValores] = useState<Record<string, string>>({})
  const resultado = useResultados(publicacoes, valores, buscarPublicacoes)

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

  const propriasVisiveis = resultado.itens.filter((p) => p.tipo === 'PROPRIA')

  let conteudo
  if (carregando) {
    conteudo = (
      <div className={styles.caixa}>
        <Carregando texto="Carregando publicações…" />
      </div>
    )
  } else if (erro || resultado.falhou) {
    conteudo = <p className={`${styles.avisoErro} ${styles.caixa}`}>Não foi possível carregar as publicações. Tente de novo.</p>
  } else if (resultado.itens.length === 0) {
    conteudo = <p className={`${styles.aviso} ${styles.caixa}`}>
      {resultado.filtrando ? 'Nenhuma publicação com esses filtros.' : 'Nenhuma publicação encontrada.'}
    </p>
  } else {
    conteudo = (
      <>
        <SecaoPublicacoes
          titulo="Suas publicações"
          ocultarTitulo
          publicacoes={propriasVisiveis}
          onEditar={setParaEditar}
          onRemover={setParaRemover}
        />
        <SecaoPublicacoes
          titulo="Compartilhadas por você"
          descricao="Os números são da publicação original."
          publicacoes={resultado.itens.filter((p) => p.tipo === 'COMPARTILHADA')}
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
          `${publicacoes.length} ${publicacoes.length === 1 ? 'publicação salva' : 'publicações salvas'}`
        }
        acao={
          <button type="button" className={styles.botaoNova} onClick={() => setCadastrando(true)} aria-keyshortcuts={teclasAtalho}>
            <Plus size={16} aria-hidden="true" />
            Nova publicação
            <DicaAtalho atalho={ATALHOS.acaoPrincipal} />
          </button>
        }
      >
        <BarraFiltros dica="Pesquisar no texto das publicações..." filtros={FILTROS} valores={valores} onMudar={setValores} />
      </CabecalhoPagina>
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
