package com.rasju.backend.linkedin.application;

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

    private final LinkedinEstadosConexao estados;
    private final LinkedinIntegracao linkedin;
    private final LinkedinContaRepositorio contas;

    public LinkedinConexaoService(LinkedinEstadosConexao estados,
                                  LinkedinIntegracao linkedin,
                                  LinkedinContaRepositorio contas) {
        this.estados = estados;
        this.linkedin = linkedin;
        this.contas = contas;
    }

    /** Inicia a conexão e devolve a URL para onde o usuário deve ser enviado. */
    public String iniciar(String usuarioId) {
        if (usuarioId == null || usuarioId.isBlank()) {
            throw new IllegalArgumentException("usuarioId é obrigatório");
        }
        String state = estados.gerar(usuarioId);
        return linkedin.urlDeAutorizacao(state);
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
     * Finaliza a conexão quando o LinkedIn devolve o usuário.
     * Confere o state, troca o código por token, busca o perfil e cria ou atualiza a conta.
     */
    @Transactional
    public void finalizarConexao(String codigo, String state) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("código ausente: o usuário pode ter recusado a autorização");
        }
        String usuarioId = estados.consumir(state)
                .orElseThrow(() -> new IllegalStateException("state inválido ou expirado"));

        LinkedinIntegracao.TokenLinkedin token = linkedin.trocarCodigoPorToken(codigo);
        LinkedinIntegracao.PerfilMembro perfil = linkedin.buscarPerfil(token.valor());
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
