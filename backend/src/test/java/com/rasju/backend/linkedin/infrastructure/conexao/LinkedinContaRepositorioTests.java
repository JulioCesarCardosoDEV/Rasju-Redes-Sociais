package com.rasju.backend.linkedin.infrastructure.conexao;

import static org.assertj.core.api.Assertions.assertThat;

import com.rasju.backend.linkedin.domain.LinkedinConta;
import com.rasju.backend.linkedin.domain.LinkedinContaRepositorio;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** Usa o PostgreSQL do docker-compose. Sem @Transactional, para conferir o que foi mesmo gravado. */
@SpringBootTest
class LinkedinContaRepositorioTests {

    private final String usuario = "teste-conta-" + UUID.randomUUID();
    private final Instant agora = Instant.now().truncatedTo(ChronoUnit.MICROS);

    @Autowired
    LinkedinContaRepositorio contas;

    @Autowired
    JdbcTemplate jdbc;

    @AfterEach
    void apagar() {
        jdbc.update("DELETE FROM linkedin_conta WHERE usuario_id = ?", usuario);
    }

    @Test
    void gravaEDevolveTodosOsCampos() {
        LinkedinConta conta = LinkedinConta.conectar(usuario, "membro", "Nome", "a@b.com",
                "https://foto", "token", agora.plusSeconds(3600), agora);

        contas.salvar(conta);

        assertThat(contas.buscarPorUsuario(usuario)).get().usingRecursiveComparison().isEqualTo(conta);
    }

    @Test
    void salvarDeNovoAtualizaAMesmaLinhaEAceitaTokenNulo() {
        LinkedinConta conta = LinkedinConta.conectar(usuario, "membro", "Nome", "a@b.com",
                null, "token", agora.plusSeconds(3600), agora);
        contas.salvar(conta);

        conta.atualizarPerfil("Outro nome", null, "https://nova");
        conta.desconectar();
        contas.salvar(conta);

        assertThat(contas.buscarPorUsuario(usuario)).get().usingRecursiveComparison().isEqualTo(conta);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM linkedin_conta WHERE usuario_id = ?",
                Integer.class, usuario)).isEqualTo(1);
    }

    @Test
    void usuarioSemContaVemVazio() {
        assertThat(contas.buscarPorUsuario(usuario)).isEmpty();
    }
}
