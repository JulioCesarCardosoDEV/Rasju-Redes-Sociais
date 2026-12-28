import { ChartNoAxesColumn, ExternalLink, MessageCircle, Pencil, Repeat2, ThumbsUp, Trash2 } from 'lucide-react'
import { useState } from 'react'

import { urlImagemPublicacao, type Publicacao } from '@/compartilhado/dados/publicacoes'
import { IconeLinkedin } from '@/compartilhado/interface'

import { ModalImagemPublicacao } from './modais/ModalImagemPublicacao'
import styles from './CardPublicacao.module.css'

interface CardPublicacaoProps {
  publicacao: Publicacao
  onEditar: (publicacao: Publicacao) => void
  onRemover: (publicacao: Publicacao) => void
}

export function CardPublicacao({ publicacao, onEditar, onRemover }: CardPublicacaoProps) {
  const [imagemAberta, setImagemAberta] = useState(false)
  const assunto = publicacao.assunto ?? 'Sem assunto'
  const metricas = [
    { singular: 'curtida', plural: 'curtidas', valor: publicacao.curtidas, icone: ThumbsUp },
    { singular: 'comentário', plural: 'comentários', valor: publicacao.comentarios, icone: MessageCircle },
    { singular: 'compartilhamento', plural: 'compartilhamentos', valor: publicacao.compartilhamentos, icone: Repeat2 },
    { singular: 'impressão', plural: 'impressões', valor: publicacao.impressoes, icone: ChartNoAxesColumn },
  ].filter((metrica) => metrica.valor !== null)

  return (
    <article className={styles.root}>
      {publicacao.temImagem ? (
        <>
          <button
            type="button"
            className={styles.botaoImagem}
            onClick={() => setImagemAberta(true)}
            aria-label={`Ampliar imagem: ${assunto}`}
          >
            <img className={styles.imagem} src={urlImagemPublicacao(publicacao.id)} alt="" loading="lazy" />
          </button>
          <ModalImagemPublicacao
            aberto={imagemAberta}
            titulo={assunto}
            src={urlImagemPublicacao(publicacao.id)}
            onFechar={() => setImagemAberta(false)}
          />
        </>
      ) : (
        <div className={styles.capa}>
          <h3 className={styles.assuntoCapa}>{assunto}</h3>
        </div>
      )}

      <div className={styles.corpo}>
        {publicacao.temImagem && <h3 className={styles.assunto}>{assunto}</h3>}

        <span className={styles.origem}>
          {publicacao.origem === 'LINKEDIN' && <IconeLinkedin size={14} />}
          {publicacao.origem === 'LINKEDIN' ? 'LinkedIn' : 'Sistema'}
          {publicacao.publicadoEmRelativo && ` · ${publicacao.publicadoEmRelativo}`}
        </span>

        {publicacao.url && (
          <a className={styles.link} href={publicacao.url} target="_blank" rel="noopener noreferrer">
            <ExternalLink size={14} aria-hidden="true" />
            Abrir no LinkedIn
          </a>
        )}

        {metricas.length > 0 ? (
          <ul className={styles.metricas}>
            {metricas.map(({ singular, plural, valor, icone: Icone }) => {
              const rotulo = valor === 1 ? singular : plural
              return (
                <li key={plural} className={styles.metrica} title={rotulo}>
                  <Icone size={14} aria-hidden="true" />
                  {valor?.toLocaleString('pt-BR')}
                  <span className={styles.textoOculto}> {rotulo}</span>
                </li>
              )
            })}
          </ul>
        ) : (
          <span className={styles.semMetricas}>Sem métricas</span>
        )}

        <div className={styles.acoes}>
          <button type="button" className={styles.botaoAcao} onClick={() => onEditar(publicacao)}>
            <Pencil size={14} aria-hidden="true" />
            Editar
          </button>
          <button type="button" className={`${styles.botaoAcao} ${styles.botaoPerigo}`} onClick={() => onRemover(publicacao)}>
            <Trash2 size={14} aria-hidden="true" />
            Remover
          </button>
        </div>
      </div>
    </article>
  )
}
