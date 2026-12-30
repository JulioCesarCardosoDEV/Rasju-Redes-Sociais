package com.rasju.backend.publicacoes.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.rasju.backend.publicacoes.domain.Publicacao.Tipo;
import org.junit.jupiter.api.Test;

class ConteudoPublicacaoTests {

    @Test
    void exigeOTipo() {
        assertThatThrownBy(() -> ConteudoPublicacao.de(null, "Olá", null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aplicaAsRegrasDeTextoEImagem() {
        ConteudoPublicacao conteudo = ConteudoPublicacao.de(
                Tipo.PROPRIA, " Olá ", null, new PublicacaoImagem("image/png", new byte[0]));

        assertThat(conteudo.texto().assunto()).isEqualTo("Olá");
        assertThat(conteudo.imagem()).isNull();
    }
}
