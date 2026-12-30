package com.rasju.backend.vagas.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class CriterioBuscaTests {

    @Test
    void removeEspacosELocalEmBrancoViraNulo() {
        assertThat(new CriterioBusca(" java ", " Curitiba ")).isEqualTo(new CriterioBusca("java", "Curitiba"));
        assertThat(new CriterioBusca("java", "  ").localizacao()).isNull();
    }

    @Test
    void exigeOTermo() {
        assertThatThrownBy(() -> new CriterioBusca(null, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new CriterioBusca(" ", null)).isInstanceOf(IllegalArgumentException.class);
    }
}
