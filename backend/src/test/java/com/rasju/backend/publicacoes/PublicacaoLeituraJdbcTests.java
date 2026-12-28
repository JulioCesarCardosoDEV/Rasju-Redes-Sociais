package com.rasju.backend.publicacoes;

import static org.assertj.core.api.Assertions.assertThat;

import com.rasju.backend.publicacoes.application.Publicacao;
import com.rasju.backend.publicacoes.application.Publicacao.Tipo;
import com.rasju.backend.publicacoes.application.PublicacaoLeitura;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Usa o PostgreSQL do docker-compose. O @Transactional desfaz tudo no fim de cada teste. */
@SpringBootTest
@Transactional
class PublicacaoLeituraJdbcTests {

    @Autowired
    PublicacaoLeitura leitura;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void listaSoAsPublicacoesDoUsuarioNaOrdemDaImportacao() {
        String usuario = criarContaComPublicacao("propria", "Primeira", 25);
        UUID conta = jdbc.queryForObject("SELECT id FROM linkedin_conta WHERE usuario_id = ?", UUID.class, usuario);
        inserirPublicacao(conta, "compartilhada", "Segunda", null);
        criarContaComPublicacao("propria", "De outro usuário", 1);

        var publicacoes = leitura.listarPorUsuario(usuario);

        assertThat(publicacoes).extracting(Publicacao::assunto).containsExactly("Primeira", "Segunda");
        assertThat(publicacoes).extracting(Publicacao::tipo).containsExactly(Tipo.PROPRIA, Tipo.COMPARTILHADA);
        // Métrica não informada continua nula, e não vira zero
        assertThat(publicacoes).extracting(Publicacao::curtidas).containsExactly(25, null);
    }

    @Test
    void devolveListaVaziaQuandoUsuarioNaoTemPublicacoes() {
        assertThat(leitura.listarPorUsuario("sem-publicacoes-" + UUID.randomUUID())).isEmpty();
    }

    @Test
    void entregaAImagemSoParaODonoDaPublicacao() {
        String dono = criarContaComPublicacao("propria", "Com imagem", 1);
        String outro = criarContaComPublicacao("propria", "Sem imagem", 1);
        long id = leitura.listarPorUsuario(dono).getFirst().id();
        jdbc.update("INSERT INTO linkedin_publicacao_imagem (publicacao_id, tipo, conteudo) VALUES (?, 'image/png', ?)",
                id, new byte[] {1, 2, 3});

        assertThat(leitura.listarPorUsuario(dono).getFirst().temImagem()).isTrue();
        assertThat(leitura.listarPorUsuario(outro).getFirst().temImagem()).isFalse();
        assertThat(leitura.lerImagem(dono, id)).get()
                .satisfies(imagem -> assertThat(imagem.conteudo()).containsExactly(1, 2, 3));
        assertThat(leitura.lerImagem(outro, id)).isEmpty();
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
