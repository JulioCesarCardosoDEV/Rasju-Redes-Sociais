package com.rasju.backend.publicacoes.application;

import java.util.List;
import java.util.Optional;

/** Porta de leitura das publicações. A implementação fica na infraestrutura. */
public interface PublicacaoLeitura {

    /** Publicações do usuário. Lista vazia se não houver nenhuma. */
    List<Publicacao> listarPorUsuario(String usuarioId);

    /** Imagem da publicação. Vazio se ela não tiver imagem ou não for do usuário. */
    Optional<PublicacaoImagem> lerImagem(String usuarioId, long publicacaoId);
}
