package com.rasju.backend.linkedin.infrastructure.perfil;

import static org.assertj.core.api.Assertions.assertThat;

import com.rasju.backend.linkedin.application.perfil.LinkedinPerfilDadosConsulta;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Usa o PostgreSQL do docker-compose. O @Transactional desfaz tudo no fim de cada teste. */
@SpringBootTest
@Transactional
class LinkedinPerfilDadosConsultaJdbcTests {

    @Autowired
    LinkedinPerfilDadosConsulta consulta;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void leOsDadosImportadosDaConta() {
        UUID conta = criarConta();
        jdbc.update("INSERT INTO linkedin_habilidade (conta_id, nome) VALUES (?, 'Java')", conta);
        jdbc.update("INSERT INTO linkedin_idioma (conta_id, idioma, nivel) VALUES (?, 'Inglês', 'Básico')", conta);

        var perfil = consulta.ler(conta).orElseThrow();

        assertThat(perfil.habilidades()).containsExactly("Java");
        assertThat(perfil.idiomas()).extracting("idioma").containsExactly("Inglês");
        assertThat(perfil.experiencias()).isEmpty();
        assertThat(perfil.formacoes()).isEmpty();
        assertThat(perfil.certificacoes()).isEmpty();
        assertThat(perfil.projetos()).isEmpty();
    }

    @Test
    void contaSemFotoNaoTemFoto() {
        UUID conta = criarConta();

        assertThat(consulta.temFoto(conta)).isFalse();
        assertThat(consulta.lerFoto(conta)).isEmpty();
    }

    private UUID criarConta() {
        UUID conta = UUID.randomUUID();
        jdbc.update("INSERT INTO linkedin_conta (id, usuario_id, linkedin_id, conectada_em) VALUES (?, ?, ?, now())",
                conta, "teste-" + conta, "membro-" + conta);
        return conta;
    }
}
