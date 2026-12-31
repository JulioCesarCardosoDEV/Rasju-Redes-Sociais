package com.rasju.backend.publicacoes.application.cadastro;

import com.rasju.backend.publicacoes.domain.Publicacao.Tipo;

/** O que o usuário quer ver entre as publicações. Campo nulo não filtra. */
public record FiltroPublicacoes(String busca, Tipo tipo, Boolean comImagem, Ordem ordem) {

    public enum Ordem {
        IMPORTACAO, CURTIDAS, COMENTARIOS, COMPARTILHAMENTOS, IMPRESSOES
    }

    public FiltroPublicacoes {
        ordem = ordem == null ? Ordem.IMPORTACAO : ordem;
    }

    public static FiltroPublicacoes vazio() {
        return new FiltroPublicacoes(null, null, null, null);
    }
}
