package com.rasju.backend.linkedin.application;

import com.rasju.backend.linkedin.infrastructure.LinkedinOAuthClient;
import org.springframework.stereotype.Service;

/**
 * Caso de uso: começar a conexão com o LinkedIn para um usuário.
 * Gera o state, guarda a associação com o usuário e devolve a URL para onde ele deve ser enviado.
 */
@Service
public class LinkedinIniciarConexao {

    private final LinkedinEstadosConexao estados;
    private final LinkedinOAuthClient oauth;

    public LinkedinIniciarConexao(LinkedinEstadosConexao estados, LinkedinOAuthClient oauth) {
        this.estados = estados;
        this.oauth = oauth;
    }

    public String executar(String usuarioId) {
        if (usuarioId == null || usuarioId.isBlank()) {
            throw new IllegalArgumentException("usuarioId é obrigatório");
        }
        String state = estados.gerar(usuarioId);
        return oauth.urlDeAutorizacao(state);
    }
}
