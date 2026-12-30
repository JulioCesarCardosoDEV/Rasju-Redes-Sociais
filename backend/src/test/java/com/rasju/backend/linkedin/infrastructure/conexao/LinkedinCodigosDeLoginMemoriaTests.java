package com.rasju.backend.linkedin.infrastructure.conexao;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LinkedinCodigosDeLoginMemoriaTests {

    private final LinkedinCodigosDeLoginMemoria estados = new LinkedinCodigosDeLoginMemoria();

    @Test
    void stateValeUmaUnicaVez() {
        String estado = estados.gerar("usuario");

        assertThat(estados.consumir(estado)).contains("usuario");
        assertThat(estados.consumir(estado)).isEmpty();
    }

    @Test
    void cadaTentativaGeraUmStateDiferente() {
        assertThat(estados.gerar("usuario")).isNotEqualTo(estados.gerar("usuario"));
    }

    @Test
    void recusaStateDesconhecidoOuAusente() {
        assertThat(estados.consumir("inventado")).isEmpty();
        assertThat(estados.consumir(null)).isEmpty();
    }
}
