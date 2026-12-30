package com.rasju.backend.publicacoes.domain;

import java.util.Optional;

/** Porta de acesso às publicações salvas. A implementação fica na infraestrutura. */
public interface PublicacaoRepositorio {

    /** A publicação do usuário. Vazio se ela não existir ou não for dele. */
    Optional<Publicacao> buscar(String usuarioId, long publicacaoId);

    /** Imagem da publicação. Vazio se ela não tiver imagem ou não for do usuário. */
    Optional<PublicacaoImagem> lerImagem(String usuarioId, long publicacaoId);

    /** Grava a publicação na conta do usuário. Vazio se o usuário não tiver conta conectada. */
    Optional<Long> criar(String usuarioId, PublicacaoParaSalvarNoSistema publicacao);

    /** Apaga a publicação do usuário, com a imagem. Falso se ela não existir para esse usuário. */
    boolean remover(String usuarioId, long publicacaoId);

    /** Altera só o texto e o link salvos aqui. Falso se a publicação não existir para esse usuário. */
    boolean atualizar(String usuarioId, long publicacaoId, String assunto, String url);
}
