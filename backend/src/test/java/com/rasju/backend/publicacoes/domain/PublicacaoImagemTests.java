package com.rasju.backend.publicacoes.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class PublicacaoImagemTests {

    private static final int CINCO_MB = 5 * 1024 * 1024;

    @Test
    void semImagemOuVaziaViraNulo() {
        assertThat(PublicacaoImagem.validarEnvio(null)).isNull();
        assertThat(PublicacaoImagem.validarEnvio(new PublicacaoImagem("image/png", null))).isNull();
        assertThat(PublicacaoImagem.validarEnvio(new PublicacaoImagem("image/png", new byte[0]))).isNull();
    }

    @Test
    void aceitaPngJpegEWebp() {
        for (String tipo : new String[] {"image/png", "image/jpeg", "image/webp"}) {
            PublicacaoImagem imagem = new PublicacaoImagem(tipo, new byte[] {1});

            assertThat(PublicacaoImagem.validarEnvio(imagem)).isSameAs(imagem);
        }
    }

    @Test
    void recusaOutrosTipos() {
        assertThatThrownBy(() -> PublicacaoImagem.validarEnvio(new PublicacaoImagem("image/gif", new byte[] {1})))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aceitaAteCincoMegasERecusaAcimaDisso() {
        PublicacaoImagem noLimite = new PublicacaoImagem("image/png", new byte[CINCO_MB]);

        assertThat(PublicacaoImagem.validarEnvio(noLimite)).isSameAs(noLimite);
        assertThatThrownBy(() -> PublicacaoImagem.validarEnvio(
                new PublicacaoImagem("image/png", new byte[CINCO_MB + 1])))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
