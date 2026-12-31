package com.rasju.backend.publicacoes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.rasju.backend.publicacoes.application.cadastro.PedidoCadastroPublicacao;
import com.rasju.backend.publicacoes.application.cadastro.PedidoCadastroPublicacao.Destino;
import com.rasju.backend.publicacoes.application.cadastro.PublicacaoConsulta.PublicacaoListada;
import com.rasju.backend.publicacoes.application.cadastro.PublicacaoService;
import com.rasju.backend.publicacoes.domain.Publicacao;
import com.rasju.backend.publicacoes.domain.Publicacao.Origem;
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
class PublicacaoEdicaoTests {

    @Autowired
    PublicacaoService publicacoes;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void alteraTextoELinkSemMexerNaOrigemNemNoVinculo() {
        String usuario = criarConta();
        long id = publicacoes.cadastrar(usuario,
                new PedidoCadastroPublicacao(Tipo.PROPRIA, "Texto antigo", null, null, Destino.SOMENTE_SISTEMA)).orElseThrow();

        assertThat(publicacoes.atualizar(usuario, id, "  Texto novo  ", "https://www.linkedin.com/feed/update/x")).isTrue();

        Publicacao editada = buscar(usuario, id);
        assertThat(editada.assunto()).isEqualTo("Texto novo");
        assertThat(editada.url()).isEqualTo("https://www.linkedin.com/feed/update/x");
        assertThat(editada.origem()).isEqualTo(Origem.SISTEMA);
        assertThat(editada.urnRede()).isNull();
    }

    @Test
    void linkEmBrancoViraNulo() {
        String usuario = criarConta();
        long id = publicacoes.cadastrar(usuario,
                new PedidoCadastroPublicacao(Tipo.PROPRIA, "Com link", "https://www.linkedin.com/feed/update/y", null,
                        Destino.SOMENTE_SISTEMA)).orElseThrow();

        publicacoes.atualizar(usuario, id, "Com link", "   ");

        assertThat(buscar(usuario, id).url()).isNull();
    }

    @Test
    void recusaTextoVazio() {
        String usuario = criarConta();
        long id = publicacoes.cadastrar(usuario,
                new PedidoCadastroPublicacao(Tipo.PROPRIA, "Original", null, null, Destino.SOMENTE_SISTEMA)).orElseThrow();

        assertThatThrownBy(() -> publicacoes.atualizar(usuario, id, "   ", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Informe o texto da publicação.");
        assertThat(buscar(usuario, id).assunto()).isEqualTo("Original");
    }

    @Test
    void recusaLinkSemHttps() {
        String usuario = criarConta();
        long id = publicacoes.cadastrar(usuario,
                new PedidoCadastroPublicacao(Tipo.PROPRIA, "Original", null, null, Destino.SOMENTE_SISTEMA)).orElseThrow();

        assertThatThrownBy(() -> publicacoes.atualizar(usuario, id, "Original", "http://exemplo.com"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("O link precisa começar com https://.");
    }

    @Test
    void naoAlteraPublicacaoDeOutroUsuario() {
        String dono = criarConta();
        String outro = criarConta();
        long id = publicacoes.cadastrar(dono,
                new PedidoCadastroPublicacao(Tipo.PROPRIA, "Do dono", null, null, Destino.SOMENTE_SISTEMA)).orElseThrow();

        assertThat(publicacoes.atualizar(outro, id, "Invadido", null)).isFalse();
        assertThat(buscar(dono, id).assunto()).isEqualTo("Do dono");
    }

    private Publicacao buscar(String usuario, long id) {
        return publicacoes.listar(usuario).stream().map(PublicacaoListada::publicacao).filter(p -> p.id() == id).findFirst().orElseThrow();
    }

    private String criarConta() {
        UUID conta = UUID.randomUUID();
        String usuario = "teste-" + conta;
        jdbc.update("INSERT INTO linkedin_conta (id, usuario_id, linkedin_id, conectada_em) VALUES (?, ?, ?, now())",
                conta, usuario, "membro-" + conta);
        return usuario;
    }
}
