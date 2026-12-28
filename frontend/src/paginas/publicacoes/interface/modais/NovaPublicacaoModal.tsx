import { useEffect, useId, useState, type FormEvent } from 'react'
import { Plus } from 'lucide-react'

import {
  buscarPublicarNoLinkedinDisponivel,
  cadastrarPublicacao,
  type DestinoPublicacao,
  type NovaPublicacaoDados,
} from '@/compartilhado/dados/publicacoes'
import { Modal } from '@/compartilhado/interface'

import styles from './NovaPublicacaoModal.module.css'

const opcoesDestino: { valor: DestinoPublicacao; titulo: string; descricao: string }[] = [
  {
    valor: 'SOMENTE_SISTEMA',
    titulo: 'Só no sistema',
    descricao: 'Fica salva aqui e não tem ligação com o LinkedIn.',
  },
  {
    valor: 'JA_NO_LINKEDIN',
    titulo: 'Já está no LinkedIn',
    descricao: 'A publicação já existe na rede. Informe o link dela.',
  },
  {
    valor: 'PUBLICAR_NO_LINKEDIN',
    titulo: 'Publicar no LinkedIn agora',
    descricao: 'O sistema publica na sua conta e guarda o link.',
  },
]

interface NovaPublicacaoModalProps {
  aberto: boolean
  onFechar: () => void
  onCadastrada: () => void
}

interface FormularioNovaPublicacaoProps {
  onFechar: () => void
  onCadastrada: () => void
}

function FormularioNovaPublicacao({ onFechar, onCadastrada }: FormularioNovaPublicacaoProps) {
  const [dados, setDados] = useState<NovaPublicacaoDados>({
    tipo: 'PROPRIA',
    assunto: '',
    url: '',
    imagem: null,
    destino: 'SOMENTE_SISTEMA',
  })
  const [previa, setPrevia] = useState<string | null>(null)
  const [publicarDisponivel, setPublicarDisponivel] = useState(false)
  const [enviando, setEnviando] = useState(false)
  const [erro, setErro] = useState<string | null>(null)
  const idTipo = useId()
  const idAssunto = useId()
  const idUrl = useId()
  const idImagem = useId()

  useEffect(() => {
    let cancelado = false
    buscarPublicarNoLinkedinDisponivel().then((disponivel) => {
      if (!cancelado) setPublicarDisponivel(disponivel)
    })
    return () => {
      cancelado = true
    }
  }, [])

  function escolherImagem(arquivo: File | null) {
    if (previa) URL.revokeObjectURL(previa)
    setPrevia(arquivo ? URL.createObjectURL(arquivo) : null)
    setDados({ ...dados, imagem: arquivo })
  }

  async function enviar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    if (!dados.assunto.trim()) {
      setErro('Escreva o texto da publicação.')
      return
    }
    if (dados.destino === 'JA_NO_LINKEDIN' && !dados.url.trim()) {
      setErro('Informe o link da publicação que já está no LinkedIn.')
      return
    }

    setEnviando(true)
    setErro(null)
    try {
      await cadastrarPublicacao(dados)
      onCadastrada()
      onFechar()
    } catch (falha) {
      setErro(falha instanceof Error ? falha.message : 'Não foi possível cadastrar a publicação.')
    } finally {
      setEnviando(false)
    }
  }

  return (
    <form className={styles.form} onSubmit={enviar}>
      <fieldset className={styles.grupo}>
        <legend className={styles.legenda}>Onde essa publicação está?</legend>
        {opcoesDestino.map((opcao) => {
          const desabilitada = opcao.valor === 'PUBLICAR_NO_LINKEDIN' && !publicarDisponivel
          return (
            <label key={opcao.valor} className={styles.opcao} data-desabilitada={desabilitada || undefined}>
              <input
                type="radio"
                name="destino"
                value={opcao.valor}
                checked={dados.destino === opcao.valor}
                disabled={desabilitada}
                onChange={() => setDados({ ...dados, destino: opcao.valor })}
              />
              <span>
                <strong>{opcao.titulo}</strong>
                <span className={styles.descricao}>
                  {desabilitada
                    ? 'Indisponível: falta a permissão de publicação do LinkedIn.'
                    : opcao.descricao}
                </span>
              </span>
            </label>
          )
        })}
      </fieldset>
  
      <div className={styles.campo}>
        <label htmlFor={idTipo}>Tipo</label>
        <select
          id={idTipo}
          value={dados.tipo}
          onChange={(evento) => setDados({ ...dados, tipo: evento.target.value as NovaPublicacaoDados['tipo'] })}
        >
          <option value="PROPRIA">Publicação sua</option>
          <option value="COMPARTILHADA">Compartilhada por você</option>
        </select>
      </div>
  
      <div className={styles.campo}>
        <label htmlFor={idAssunto}>Texto</label>
        <textarea
          id={idAssunto}
          rows={4}
          value={dados.assunto}
          onChange={(evento) => setDados({ ...dados, assunto: evento.target.value })}
          required
        />
      </div>
  
      <div className={styles.campo}>
        <label htmlFor={idUrl}>
          {dados.destino === 'JA_NO_LINKEDIN' ? 'Link da publicação' : 'Link da publicação (opcional)'}
        </label>
        <input
          id={idUrl}
          type="url"
          placeholder="https://www.linkedin.com/feed/update/..."
          value={dados.url}
          onChange={(evento) => setDados({ ...dados, url: evento.target.value })}
          required={dados.destino === 'JA_NO_LINKEDIN'}
        />
      </div>
  
      <div className={styles.campo}>
        <label htmlFor={idImagem}>Imagem (opcional)</label>
        <input
          id={idImagem}
          type="file"
          accept="image/png,image/jpeg,image/webp"
          onChange={(evento) => escolherImagem(evento.target.files?.[0] ?? null)}
        />
        {dados.imagem && previa && (
          <img className={styles.previa} src={previa} alt="Pré-visualização da imagem" />
        )}
      </div>
  
      {erro && <p className={styles.erro} role="alert">{erro}</p>}
  
      <div className={styles.acoes}>
        <button type="button" className={styles.cancelar} onClick={onFechar}>
          Cancelar
        </button>
        <button type="submit" className={styles.salvar} disabled={enviando}>
          {enviando ? 'Salvando…' : 'Salvar'}
        </button>
      </div>
    </form>
  )
}

export function NovaPublicacaoModal({ aberto, onFechar, onCadastrada }: NovaPublicacaoModalProps) {
  return (
    <Modal
      aberto={aberto}
      titulo="Nova publicação"
      onFechar={onFechar}
      largura="min(560px, calc(100vw - 64px))"
      icone={<Plus size={20} />}
    >
      {aberto && <FormularioNovaPublicacao onFechar={onFechar} onCadastrada={onCadastrada} />}
    </Modal>
  )
}
