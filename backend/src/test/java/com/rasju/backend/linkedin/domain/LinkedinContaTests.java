package com.rasju.backend.linkedin.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class LinkedinContaTests {

    private final Instant agora = Instant.parse("2026-01-01T12:00:00Z");

    @Test
    void conectarCriaContaConectadaComOsDadosInformados() {
        LinkedinConta conta = conta();

        assertThat(conta.id()).isNotNull();
        assertThat(conta.conectada()).isTrue();
        assertThat(conta.conectadaEm()).isEqualTo(agora);
        assertThat(conta.nome()).isEqualTo("Ana");
        assertThat(conta.tokenAcesso()).isEqualTo("token");
    }

    @Test
    void conectarExigeUsuarioMembroEToken() {
        Instant expira = agora.plusSeconds(60);

        assertThatThrownBy(() -> LinkedinConta.conectar(" ", "membro", null, null, null, "token", expira, agora))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> LinkedinConta.conectar("usuario", null, null, null, null, "token", expira, agora))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> LinkedinConta.conectar("usuario", "membro", null, null, null, "", expira, agora))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void conectarRecusaTokenJaExpirado() {
        assertThatThrownBy(() -> LinkedinConta.conectar("usuario", "membro", null, null, null, "token", agora, agora))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void tokenValeSoEnquantoNaoExpira() {
        LinkedinConta conta = conta();

        assertThat(conta.tokenValido(agora)).isTrue();
        assertThat(conta.tokenValido(agora.plusSeconds(60))).isFalse();
    }

    @Test
    void desconectarApagaSoOToken() {
        LinkedinConta conta = conta();

        conta.desconectar();

        assertThat(conta.conectada()).isFalse();
        assertThat(conta.tokenValido(agora)).isFalse();
        assertThat(conta.tokenAcesso()).isNull();
        assertThat(conta.tokenExpiraEm()).isNull();
        assertThat(conta.nome()).isEqualTo("Ana");
        assertThat(conta.email()).isEqualTo("ana@exemplo.com");
    }

    @Test
    void atualizarTokenTrocaOTokenEAValidade() {
        LinkedinConta conta = conta();

        conta.atualizarToken("novo", agora.plusSeconds(120), agora);

        assertThat(conta.tokenAcesso()).isEqualTo("novo");
        assertThat(conta.tokenExpiraEm()).isEqualTo(agora.plusSeconds(120));
    }

    @Test
    void atualizarTokenRecusaDadosInvalidosEMantemOAtual() {
        LinkedinConta conta = conta();

        assertThatThrownBy(() -> conta.atualizarToken(" ", agora.plusSeconds(120), agora))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> conta.atualizarToken("novo", agora, agora))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(conta.tokenAcesso()).isEqualTo("token");
    }

    private LinkedinConta conta() {
        return LinkedinConta.conectar("usuario", "membro", "Ana", "ana@exemplo.com", null,
                "token", agora.plusSeconds(60), agora);
    }
}
