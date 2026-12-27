package com.rasju.backend.linkedin.application;

import java.util.Optional;

/**
 * Porta da aplicação para guardar os "state" das tentativas de conexão.
 * A implementação fica na infraestrutura (LinkedinEstadosConexaoMemoria).
 */
public interface LinkedinEstadosConexao {

    /** Gera um state associado ao usuário que iniciou a conexão. */
    String gerar(String usuarioId);

    /** Confere e consome o state (uso único). Vazio se for desconhecido ou expirado. */
    Optional<String> consumir(String estado);
}
