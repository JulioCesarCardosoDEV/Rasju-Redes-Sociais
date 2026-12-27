import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router'

import { IconeLinkedin } from '@/compartilhado/interface'

import { buscarContaLinkedin, conectarLinkedin, type ContaLinkedin } from '../modelo/conexoes'
import { CartaoConexao } from './CartaoConexao'
import styles from './PaginaConfiguracoes.module.css'

type EstadoConexao =
  | { tipo: 'carregando' }
  | { tipo: 'erro' }
  | { tipo: 'ok'; conta: ContaLinkedin | null }

export function PaginaConfiguracoes() {
  const [estado, setEstado] = useState<EstadoConexao>({ tipo: 'carregando' })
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

  const detalhes = conta
    ? [
        { rotulo: 'Conta', valor: conta.nome },
        { rotulo: 'E-mail', valor: conta.email },
        { rotulo: 'Conectada em', valor: new Date(conta.conectadaEm).toLocaleDateString('pt-BR') },
      ]
    : []

  return (
    <section className={styles.root}>
      <h1 className={styles.title}>Configurações</h1>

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

        {estado.tipo === 'carregando' && <p className={styles.aviso}>Verificando conexões…</p>}
        {estado.tipo === 'erro' && (
          <p className={styles.avisoErro}>Não foi possível verificar a conexão com o LinkedIn.</p>
        )}

        {estado.tipo === 'ok' && (
          <ul className={styles.lista}>
            <li>
              <CartaoConexao
                icon={IconeLinkedin}
                nome="LinkedIn"
                conectada={conta !== null}
                detalhes={detalhes}
                onConectar={conectarLinkedin}
              />
            </li>
          </ul>
        )}
      </section>
    </section>
  )
}
