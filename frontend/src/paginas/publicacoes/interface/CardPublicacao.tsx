import { ChartNoAxesColumn, MessageCircle, Repeat2, ThumbsUp } from 'lucide-react'

import { urlImagemPublicacao, type Publicacao } from '@/compartilhado/dados/publicacoes'
import { IconeLinkedin } from '@/compartilhado/interface'

import styles from './CardPublicacao.module.css'

/** Uma publicação em formato de post. Sem imagem, o assunto ocupa a capa. */
export function CardPublicacao({ publicacao }: { publicacao: Publicacao }) {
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
        <img className={styles.imagem} src={urlImagemPublicacao(publicacao.id)} alt="" loading="lazy" />
      ) : (
        <div className={styles.capa}>
          <h3 className={styles.assuntoCapa}>{assunto}</h3>
        </div>
      )}

      <div className={styles.corpo}>
        {publicacao.temImagem && <h3 className={styles.assunto}>{assunto}</h3>}

        <span className={styles.origem}>
          <IconeLinkedin size={14} />
          LinkedIn
          {publicacao.publicadoEmRelativo && ` · ${publicacao.publicadoEmRelativo}`}
        </span>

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
      </div>
    </article>
  )
}
