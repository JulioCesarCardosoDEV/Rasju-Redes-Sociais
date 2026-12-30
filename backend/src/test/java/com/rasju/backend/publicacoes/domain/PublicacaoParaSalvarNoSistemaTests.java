package com.rasju.backend.publicacoes.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.rasju.backend.publicacoes.domain.Publicacao.Origem;
import com.rasju.backend.publicacoes.domain.Publicacao.Tipo;
import org.junit.jupiter.api.Test;

class PublicacaoParaSalvarNoSistemaTests {

    private static final String LINK = "https://www.linkedin.com/feed/update/urn:li:share:1";

    @Test
    void somenteNoSistemaNaoTemVinculoComARede() {
        var publicacao = PublicacaoParaSalvarNoSistema.somenteNoSistema(conteudo(LINK));

        assertThat(publicacao.origem()).isEqualTo(Origem.SISTEMA);
        assertThat(publicacao.urn()).isNull();
        assertThat(publicacao.url()).isEqualTo(LINK);
    }

    @Test
    void jaExistenteNoLinkedinTiraOUrnDoLink() {
        var publicacao = PublicacaoParaSalvarNoSistema.jaExistenteNoLinkedin(conteudo(LINK));

        assertThat(publicacao.origem()).isEqualTo(Origem.LINKEDIN);
        assertThat(publicacao.urn()).isEqualTo("urn:li:share:1");
    }

    @Test
    void jaExistenteNoLinkedinExigeOLink() {
        assertThatThrownBy(() -> PublicacaoParaSalvarNoSistema.jaExistenteNoLinkedin(conteudo(null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void publicadaNoLinkedinUsaOLinkEOUrnDaRede() {
        var publicacao = PublicacaoParaSalvarNoSistema.publicadaNoLinkedin(
                conteudo(null), LINK, "urn:li:share:1");

        assertThat(publicacao.origem()).isEqualTo(Origem.LINKEDIN);
        assertThat(publicacao.url()).isEqualTo(LINK);
        assertThat(publicacao.urn()).isEqualTo("urn:li:share:1");
    }

    private ConteudoPublicacao conteudo(String url) {
        return ConteudoPublicacao.de(Tipo.PROPRIA, "Olá", url, null);
    }
}
