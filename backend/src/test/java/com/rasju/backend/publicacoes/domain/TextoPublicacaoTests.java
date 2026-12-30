package com.rasju.backend.publicacoes.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class TextoPublicacaoTests {

    @Test
    void removeEspacosDoTextoEDoLink() {
        TextoPublicacao texto = new TextoPublicacao("  Olá  ", "  https://exemplo.com  ");

        assertThat(texto.assunto()).isEqualTo("Olá");
        assertThat(texto.url()).isEqualTo("https://exemplo.com");
    }

    @Test
    void linkEmBrancoViraNulo() {
        assertThat(new TextoPublicacao("Olá", "  ").url()).isNull();
    }

    @Test
    void exigeTexto() {
        assertThatThrownBy(() -> new TextoPublicacao(null, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new TextoPublicacao("  ", null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void recusaLinkSemHttps() {
        assertThatThrownBy(() -> new TextoPublicacao("Olá", "http://exemplo.com"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
