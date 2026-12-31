package com.rasju.backend.publicacoes;

import static org.assertj.core.api.Assertions.assertThat;

import com.rasju.backend.publicacoes.application.cadastro.PublicacaoConsulta;
import com.rasju.backend.publicacoes.application.cadastro.PublicacaoConsulta.PublicacaoListada;
import com.rasju.backend.publicacoes.domain.Publicacao;
import com.rasju.backend.publicacoes.domain.Publicacao.Tipo;
import com.rasju.backend.publicacoes.domain.PublicacaoRepositorio;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Usa o PostgreSQL do docker-compose. O @Transactional desfaz tudo no fim de cada teste. */
@SpringBootTest
@Transactional
class PublicacaoRepositorioJdbcTests {

    @Autowired
    PublicacaoRepositorio repositorio;

    @Autowired
    PublicacaoConsulta consulta;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void listaSoAsPublicacoesDoUsuarioNaOrdemDaImportacao() {
        String usuario = criarContaComPublicacao("propria", "Primeira", 25);
        UUID conta = jdbc.queryForObject("SELECT id FROM linkedin_conta WHERE usuario_id = ?", UUID.class, usuario);
        inserirPublicacao(conta, "compartilhada", "Segunda", null);
        criarContaComPublicacao("propria", "De outro usuário", 1);

        var publicacoes = consulta.listarPorUsuario(usuario).stream().map(PublicacaoListada::publicacao).toList();

        assertThat(publicacoes).extracting(Publicacao::assunto).containsExactly("Primeira", "Segunda");
        assertThat(publicacoes).extracting(Publicacao::tipo).containsExactly(Tipo.PROPRIA, Tipo.COMPARTILHADA);
        // Métrica não informada continua nula, e não vira zero
        assertThat(publicacoes).extracting(Publicacao::curtidas).containsExactly(25, null);
    }

    @Test
    void devolveListaVaziaQuandoUsuarioNaoTemPublicacoes() {
        assertThat(consulta.listarPorUsuario("sem-publicacoes-" + UUID.randomUUID())).isEmpty();
    }

    @Test
    void entregaAImagemSoParaODonoDaPublicacao() {
        String dono = criarContaComPublicacao("propria", "Com imagem", 1);
        String outro = criarContaComPublicacao("propria", "Sem imagem", 1);
        long id = consulta.listarPorUsuario(dono).getFirst().publicacao().id();
        jdbc.update("INSERT INTO linkedin_publicacao_imagem (publicacao_id, tipo, conteudo) VALUES (?, 'image/png', ?)",
                id, new byte[] {1, 2, 3});

        assertThat(consulta.listarPorUsuario(dono).getFirst().publicacao().temImagem()).isTrue();
        assertThat(consulta.listarPorUsuario(outro).getFirst().publicacao().temImagem()).isFalse();
        assertThat(repositorio.lerImagem(dono, id)).get()
                .satisfies(imagem -> assertThat(imagem.conteudo()).containsExactly(1, 2, 3));
        assertThat(repositorio.lerImagem(outro, id)).isEmpty();
    }

    private String criarContaComPublicacao(String tipo, String assunto, Integer curtidas) {
        UUID conta = UUID.randomUUID();
        String usuario = "teste-" + conta;
        jdbc.update("INSERT INTO linkedin_conta (id, usuario_id, linkedin_id, conectada_em) VALUES (?, ?, ?, now())",
                conta, usuario, "membro-" + conta);
        inserirPublicacao(conta, tipo, assunto, curtidas);
        return usuario;
    }

    private void inserirPublicacao(UUID conta, String tipo, String assunto, Integer curtidas) {
        jdbc.update("INSERT INTO linkedin_publicacao (conta_id, tipo, assunto, curtidas) VALUES (?, ?, ?, ?)",
                conta, tipo, assunto, curtidas);
    }
}
