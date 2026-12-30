package com.rasju.backend.linkedin.application.conexao;

import com.rasju.backend.linkedin.application.conexao.LinkedinAutenticacao.PerfilMembro;
import com.rasju.backend.linkedin.application.conexao.LinkedinAutenticacao.TokenLinkedin;
import com.rasju.backend.linkedin.domain.LinkedinConta;
import com.rasju.backend.linkedin.domain.LinkedinContaRepositorio;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ponto único de entrada do fluxo de conexão com o LinkedIn (padrão Facade).
 * Quem usa a conexão chama esta classe, e ela coordena as portas por trás.
 */
@Service
public class LinkedinConexaoService {

    private final LinkedinCodigosDeLogin codigosDeLogin;
    private final LinkedinAutenticacao autenticacao;
    private final LinkedinContaRepositorio contas;

    public LinkedinConexaoService(LinkedinCodigosDeLogin codigosDeLogin,
                                  LinkedinAutenticacao autenticacao,
                                  LinkedinContaRepositorio contas) {
        this.codigosDeLogin = codigosDeLogin;
        this.autenticacao = autenticacao;
        this.contas = contas;
    }

    /** Devolve o endereço do LinkedIn para onde o usuário deve ir para autorizar o app. */
    public String gerarLinkDeAutorizacao(String usuarioId) {
        if (usuarioId == null || usuarioId.isBlank()) {
            throw new IllegalArgumentException("usuarioId é obrigatório");
        }
        String state = codigosDeLogin.gerar(usuarioId);
        return autenticacao.urlDeAutorizacao(state);
    }

    /** Devolve a conta do LinkedIn do usuário, se ela estiver conectada. Conta desconectada conta como ausente. */
    public Optional<LinkedinConta> buscarConta(String usuarioId) {
        return contas.buscarPorUsuario(usuarioId).filter(LinkedinConta::conectada);
    }

    /**
     * Desconecta a conta do LinkedIn: remove só o token, e mantém os dados pessoais para a próxima conexão.
     * Não há revogação no LinkedIn: o token continua válido lá até expirar.
     */
    @Transactional
    public void desconectar(String usuarioId) {
        contas.buscarPorUsuario(usuarioId).ifPresent(conta -> {
            conta.desconectar();
            contas.salvar(conta);
        });
    }

    /**
     * Conecta a conta quando o LinkedIn devolve o usuário, depois de ele autorizar o app.
     * Cria a conta na primeira vez, ou atualiza o token e o perfil da que já existe.
     */
    @Transactional
    public void conectarContaAutorizada(String codigo, String state) {
        exigirCodigo(codigo);
        String usuarioId = identificarUsuario(state);
        TokenLinkedin token = autenticacao.trocarCodigoPorToken(codigo);
        PerfilMembro perfil = autenticacao.buscarPerfil(token.valor());
        salvarConta(usuarioId, token, perfil);
    }

    /** O LinkedIn não manda o código quando o usuário recusa a autorização. */
    private void exigirCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("código ausente: o usuário pode ter recusado a autorização");
        }
    }

    /** Descobre quem começou o login a partir do state devolvido. */
    private String identificarUsuario(String state) {
        return codigosDeLogin.consumir(state)
                .orElseThrow(() -> new IllegalStateException("state inválido ou expirado"));
    }

    private void salvarConta(String usuarioId, TokenLinkedin token, PerfilMembro perfil) {
        Instant agora = Instant.now();

        LinkedinConta conta = contas.buscarPorUsuario(usuarioId)
                .map(existente -> {
                    existente.atualizarToken(token.valor(), token.expiraEm(), agora);
                    existente.atualizarPerfil(perfil.nome(), perfil.email(), perfil.urlFoto());
                    return existente;
                })
                .orElseGet(() -> LinkedinConta.conectar(usuarioId, perfil.linkedinId(), perfil.nome(),
                        perfil.email(), perfil.urlFoto(), token.valor(), token.expiraEm(), agora));

        contas.salvar(conta);
    }
}
