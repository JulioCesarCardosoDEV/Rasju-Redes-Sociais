import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router'

import {
  buscarContaLinkedin,
  conectarLinkedin,
  desconectarLinkedin,
  type ContaLinkedin,
} from '@/compartilhado/dados/conexoes'
import { CabecalhoPagina, Carregando, IconeLinkedin } from '@/compartilhado/interface'

import { CardAtalhos } from './CardAtalhos'
import { CardConexao } from './CardConexao'
import { ModalDesconectarLinkedin } from './modais/ModalDesconectarLinkedin'
import styles from './PaginaConfiguracoes.module.css'

type EstadoConexao =
  | { tipo: 'carregando' }
  | { tipo: 'erro' }
  | { tipo: 'ok'; conta: ContaLinkedin | null }

export function PaginaConfiguracoes() {
  const [estado, setEstado] = useState<EstadoConexao>({ tipo: 'carregando' })
  const [erroAcao, setErroAcao] = useState<string | null>(null)
  const [confirmandoDesconexao, setConfirmandoDesconexao] = useState(false)
  const [params] = useSearchParams()

  // Quando o backend devolve o usuário com ?linkedin=conectado ou ?linkedin=erro
  const retornoLinkedin = params.get('linkedin')

  useEffect(() => {
    let cancelado = false
    buscarContaLinkedin()
      .then((conta) => {
        if (!cancelado) setEstado({ tipo: 'ok', conta })
      })
      .catch(() => {
        if (!cancelado) setEstado({ tipo: 'erro' })
      })
    return () => {
      cancelado = true
    }
  }, [])

  const conta = estado.tipo === 'ok' ? estado.conta : null

  function handlePedirDesconexao() {
    setConfirmandoDesconexao(true)
  }

  function handleCancelarDesconexao() {
    setConfirmandoDesconexao(false)
  }

  async function handleDesconectar() {
    try {
      await desconectarLinkedin()
      setErroAcao(null)
      setEstado({ tipo: 'ok', conta: null })
    } catch {
      setErroAcao('Não foi possível desconectar o LinkedIn. Tente de novo.')
    }
  }

  const detalhes = conta
    ? [
        { rotulo: 'Conta', valor: conta.nome },
        { rotulo: 'E-mail', valor: conta.email },
        { rotulo: 'Conectada em', valor: new Date(conta.conectadaEm).toLocaleDateString('pt-BR') },
      ]
    : []

  return (
    <section className={styles.root}>
      <CabecalhoPagina titulo="Configurações" />

      <section className={styles.secao} aria-labelledby="configuracoes-conexoes">
        <h2 id="configuracoes-conexoes" className={styles.rotuloSecao}>
          Conexões
        </h2>

        {retornoLinkedin === 'conectado' && (
          <p className={styles.avisoSucesso}>LinkedIn conectado com sucesso.</p>
        )}
        {retornoLinkedin === 'erro' && (
          <p className={styles.avisoErro}>Não foi possível conectar com o LinkedIn. Tente de novo.</p>
        )}

        {estado.tipo === 'carregando' && <Carregando texto="Verificando conexões…" />}
        {estado.tipo === 'erro' && (
          <p className={styles.avisoErro}>Não foi possível verificar a conexão com o LinkedIn.</p>
        )}

        {estado.tipo === 'ok' && (
          <ul className={styles.lista}>
            <li>
              <CardConexao
                icon={IconeLinkedin}
                nome="LinkedIn"
                conectada={conta !== null}
                detalhes={detalhes}
                onConectar={conectarLinkedin}
                onDesconectar={handlePedirDesconexao}
              />
              {erroAcao && <p className={styles.avisoErro}>{erroAcao}</p>}
            </li>
          </ul>
        )}

        <ModalDesconectarLinkedin
          aberto={confirmandoDesconexao}
          onConfirmar={() => {
            setConfirmandoDesconexao(false)
            handleDesconectar()
          }}
          onCancelar={handleCancelarDesconexao}
        />
      </section>

      <section className={styles.secao} aria-labelledby="configuracoes-preferencias">
        <h2 id="configuracoes-preferencias" className={styles.rotuloSecao}>
          Preferências
        </h2>
        <CardAtalhos />
      </section>
    </section>
  )
}
