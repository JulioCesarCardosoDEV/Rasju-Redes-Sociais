package com.rasju.backend.linkedin.application.conexao;

import java.time.Instant;

/**
 * Porta da aplicação para falar com o LinkedIn. A aplicação depende desta interface,
 * e a implementação com HTTP fica na infraestrutura (LinkedinAutenticacaoHttp).
 * Os tipos devolvidos são do nosso sistema, e não os formatos do LinkedIn.
 */
public interface LinkedinAutenticacao {

    /** Monta a URL para a qual o usuário é enviado para autorizar o app. */
    String urlDeAutorizacao(String state);

    /** Troca o código devolvido pelo LinkedIn por um token de acesso e a data em que ele expira. */
    TokenLinkedin trocarCodigoPorToken(String codigo);

    /** Busca os dados do membro usando o token de acesso. */
    PerfilMembro buscarPerfil(String tokenAcesso);

    /** Token de acesso já com a data de expiração calculada. */
    record TokenLinkedin(String valor, Instant expiraEm) {
    }

    /** Dados do membro do LinkedIn, no formato usado pelo sistema. */
    record PerfilMembro(String linkedinId, String nome, String email, String urlFoto) {
    }
}
