import { ChartNoAxesColumn, ExternalLink, MessageCircle, Repeat2, ThumbsUp, Trash2 } from 'lucide-react'
import { useState } from 'react'

import { excluirPublicacao, urlImagemPublicacao, type Publicacao } from '@/compartilhado/dados/publicacoes'
import { IconeLinkedin, Modal, ModalConfirmacao } from '@/compartilhado/interface'

import styles from './CardPublicacao.module.css'

interface CardPublicacaoProps {
  publicacao: Publicacao
  onRemovida: () => void
}

export function CardPublicacao({ publicacao, onRemovida }: CardPublicacaoProps) {
  const [imagemAberta, setImagemAberta] = useState(false)
  const [confirmandoRemocao, setConfirmandoRemocao] = useState(false)
  const [removendo, setRemovendo] = useState(false)
  const [erroRemocao, setErroRemocao] = useState<string | null>(null)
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
          <Modal
            aberto={imagemAberta}
            titulo={assunto}
            onFechar={() => setImagemAberta(false)}
            largura="min(960px, calc(100vw - 64px))"
          >
            <img className={styles.imagemAmpliada} src={urlImagemPublicacao(publicacao.id)} alt={assunto} />
          </Modal>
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

        <button
          type="button"
          className={styles.botaoRemover}
          onClick={() => {
            setErroRemocao(null)
            setConfirmandoRemocao(true)
          }}
        >
          <Trash2 size={14} aria-hidden="true" />
          Remover
        </button>

        {erroRemocao && <p className={styles.erroRemocao} role="alert">{erroRemocao}</p>}
      </div>

      <ModalConfirmacao
        aberto={confirmandoRemocao}
        titulo="Remover publicação"
        mensagem={
          publicacao.urnRede
            ? 'A publicação será removida daqui e também do LinkedIn. Essa ação não pode ser desfeita.'
            : 'A publicação será removida só do sistema. Ela não tem vínculo com o LinkedIn.'
        }
        textoConfirmar={removendo ? 'Removendo…' : 'Remover'}
        onCancelar={() => setConfirmandoRemocao(false)}
        onConfirmar={async () => {
          setRemovendo(true)
          try {
            await excluirPublicacao(publicacao.id)
            setConfirmandoRemocao(false)
            onRemovida()
          } catch (falha) {
            setConfirmandoRemocao(false)
            setErroRemocao(falha instanceof Error ? falha.message : 'Não foi possível remover a publicação.')
          } finally {
            setRemovendo(false)
          }
        }}
      />
    </article>
  )
}
