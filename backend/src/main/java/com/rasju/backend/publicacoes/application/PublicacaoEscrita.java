package com.rasju.backend.publicacoes.application;

import java.util.Optional;

/** Porta de escrita das publicações. A implementação fica na infraestrutura. */
public interface PublicacaoEscrita {

    /** Grava a publicação na conta do usuário. Vazio se o usuário não tiver conta conectada. */
    Optional<Long> criar(String usuarioId, Gravacao gravacao);

    /** Apaga a publicação do usuário, com a imagem. Falso se ela não existir para esse usuário. */
    boolean remover(String usuarioId, long publicacaoId);

    /** Altera só o texto e o link salvos aqui. Falso se a publicação não existir para esse usuário. */
    boolean atualizar(String usuarioId, long publicacaoId, String assunto, String url);
}
