package com.rasju.backend.publicacoes.domain;

import com.rasju.backend.publicacoes.domain.Publicacao.Tipo;
import java.util.Objects;

/** O que o usuário quer publicar ou cadastrar, já validado. A imagem é nula quando não enviada. */
public record ConteudoPublicacao(Tipo tipo, TextoPublicacao texto, PublicacaoImagem imagem) {

    public ConteudoPublicacao {
        Objects.requireNonNull(tipo, "tipo");
        Objects.requireNonNull(texto, "texto");
        imagem = PublicacaoImagem.validarEnvio(imagem);
    }

    public static ConteudoPublicacao de(Tipo tipo, String assunto, String url, PublicacaoImagem imagem) {
        if (tipo == null) {
            throw new IllegalArgumentException("Informe se a publicação é sua ou compartilhada.");
        }
        return new ConteudoPublicacao(tipo, new TextoPublicacao(assunto, url), imagem);
    }
}
