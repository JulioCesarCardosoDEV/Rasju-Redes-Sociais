package com.rasju.backend.publicacoes;

import static org.assertj.core.api.Assertions.assertThat;

import com.rasju.backend.publicacoes.application.cadastro.PedidoCadastroPublicacao;
import com.rasju.backend.publicacoes.application.cadastro.PedidoCadastroPublicacao.Destino;
import com.rasju.backend.publicacoes.application.cadastro.PublicacaoService;
import com.rasju.backend.publicacoes.domain.Publicacao.Tipo;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Usa o PostgreSQL do docker-compose. O @Transactional desfaz tudo no fim de cada teste. */
@SpringBootTest
@Transactional
class PublicacaoRemocaoTests {

    @Autowired
    PublicacaoService publicacoes;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void removeSoDoSistemaQuandoNaoHaVinculoComARede() {
        String usuario = criarConta();
        long id = publicacoes.cadastrar(usuario,
                new PedidoCadastroPublicacao(Tipo.PROPRIA, "Só aqui", null, null, Destino.SOMENTE_SISTEMA)).orElseThrow();

        assertThat(publicacoes.remover(usuario, id)).isTrue();
        assertThat(publicacoes.listar(usuario)).isEmpty();
    }

    @Test
    void naoRemoveQuandoAPublicacaoNaoEhDoUsuario() {
        String dono = criarConta();
        String outro = criarConta();
        long id = publicacoes.cadastrar(dono,
                new PedidoCadastroPublicacao(Tipo.PROPRIA, "Do dono", null, null, Destino.SOMENTE_SISTEMA)).orElseThrow();

        assertThat(publicacoes.remover(outro, id)).isFalse();
        assertThat(publicacoes.listar(dono)).hasSize(1);
    }

    private String criarConta() {
        UUID conta = UUID.randomUUID();
        String usuario = "teste-" + conta;
        jdbc.update("INSERT INTO linkedin_conta (id, usuario_id, linkedin_id, conectada_em) VALUES (?, ?, ?, now())",
                conta, usuario, "membro-" + conta);
        return usuario;
    }
}
