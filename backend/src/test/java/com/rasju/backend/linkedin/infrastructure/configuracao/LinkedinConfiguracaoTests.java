package com.rasju.backend.linkedin.infrastructure.configuracao;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LinkedinConfiguracaoTests {

    @Test
    void permitePublicarSoComAPermissaoNosEscopos() {
        assertThat(comEscopos("openid profile w_member_social").permitePublicar()).isTrue();
        assertThat(comEscopos("openid profile email").permitePublicar()).isFalse();
        assertThat(comEscopos(null).permitePublicar()).isFalse();
    }

    private LinkedinConfiguracao comEscopos(String escopos) {
        return new LinkedinConfiguracao("id", "segredo", "https://retorno", escopos, "202610");
    }
}
