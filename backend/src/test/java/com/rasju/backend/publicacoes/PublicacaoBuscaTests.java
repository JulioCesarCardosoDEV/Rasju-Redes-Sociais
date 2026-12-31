package com.rasju.backend.publicacoes;

import static org.assertj.core.api.Assertions.assertThat;

import com.rasju.backend.publicacoes.application.cadastro.FiltroPublicacoes;
import com.rasju.backend.publicacoes.application.cadastro.FiltroPublicacoes.Ordem;
import com.rasju.backend.publicacoes.application.cadastro.PublicacaoConsulta;
import com.rasju.backend.publicacoes.domain.Publicacao.Tipo;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Usa o PostgreSQL do docker-compose. O @Transactional desfaz tudo no fim de cada teste. */
@SpringBootTest
@Transactional
class PublicacaoBuscaTests {

    @Autowired
    PublicacaoConsulta consulta;

    @Autowired
    JdbcTemplate jdbc;

    private final UUID conta = UUID.randomUUID();
    private final String usuario = "teste-" + conta;

    @BeforeEach
    void criarPublicacoes() {
        jdbc.update("INSERT INTO linkedin_conta (id, usuario_id, linkedin_id, conectada_em) VALUES (?, ?, ?, now())",
                conta, usuario, "membro-" + conta);
        inserir("propria", "Programação em Java para iniciantes", 10);
        inserir("propria", "Vagas abertas para desenvolvedores", 50);
        inserir("compartilhada", "Evento de design", null);
    }

    @Test
    void achaSemAcentoPeloComecoDaPalavraEPeloRadical() {
        assertThat(assuntos("programacao", null, null)).containsExactly("Programação em Java para iniciantes");
        assertThat(assuntos("desenv", null, null)).containsExactly("Vagas abertas para desenvolvedores");
        assertThat(assuntos("vaga", null, null)).containsExactly("Vagas abertas para desenvolvedores");
    }

    @Test
    void exigeTodasAsPalavrasEIgnoraSimbolos() {
        assertThat(assuntos("java iniciantes", null, null)).hasSize(1);
        assertThat(assuntos("java design", null, null)).isEmpty();
        assertThat(assuntos("java & | ! ( ) ' :*", null, null)).hasSize(1);
    }

    @Test
    void filtraPorTipoEOrdenaPorCurtidas() {
        assertThat(assuntos(null, Tipo.COMPARTILHADA, null)).containsExactly("Evento de design");
        assertThat(assuntos(null, null, Ordem.CURTIDAS)).containsExactly(
                "Vagas abertas para desenvolvedores", "Programação em Java para iniciantes", "Evento de design");
    }

    private List<String> assuntos(String busca, Tipo tipo, Ordem ordem) {
        return consulta.pesquisar(usuario, new FiltroPublicacoes(busca, tipo, null, ordem)).stream()
                .map(item -> item.publicacao().assunto())
                .toList();
    }

    private void inserir(String tipo, String assunto, Integer curtidas) {
        jdbc.update("INSERT INTO linkedin_publicacao (conta_id, tipo, assunto, curtidas) VALUES (?, ?, ?, ?)",
                conta, tipo, assunto, curtidas);
    }
}
