package com.rasju.backend.publicacoes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.rasju.backend.publicacoes.application.cadastro.PedidoCadastroPublicacao;
import com.rasju.backend.publicacoes.application.cadastro.PedidoCadastroPublicacao.Destino;
import com.rasju.backend.publicacoes.application.linkedin.PublicacaoNoLinkedinIndisponivelException;
import com.rasju.backend.publicacoes.application.cadastro.PublicacaoConsulta.PublicacaoListada;
import com.rasju.backend.publicacoes.application.cadastro.PublicacaoService;
import com.rasju.backend.publicacoes.domain.Publicacao;
import com.rasju.backend.publicacoes.domain.Publicacao.Origem;
import com.rasju.backend.publicacoes.domain.Publicacao.Tipo;
import com.rasju.backend.publicacoes.domain.PublicacaoImagem;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Usa o PostgreSQL do docker-compose. O @Transactional desfaz tudo no fim de cada teste. */
@SpringBootTest
@Transactional
class PublicacaoCadastroTests {

    @Autowired
    PublicacaoService publicacoes;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void cadastraSoNoSistemaComOrigemSistemaPorPadrao() {
        String usuario = criarConta();

        long id = publicacoes.cadastrar(usuario, new PedidoCadastroPublicacao(
                Tipo.PROPRIA, "Nova certificação", "https://www.linkedin.com/feed/update/x", null, null)).orElseThrow();

        Publicacao salva = encontrar(usuario, id);
        assertThat(salva.tipo()).isEqualTo(Tipo.PROPRIA);
        assertThat(salva.assunto()).isEqualTo("Nova certificação");
        assertThat(salva.url()).isEqualTo("https://www.linkedin.com/feed/update/x");
        assertThat(salva.origem()).isEqualTo(Origem.SISTEMA);
    }

    @Test
    void salvaAImagemNoBanco() {
        String usuario = criarConta();
        PublicacaoImagem imagem = new PublicacaoImagem("image/png", new byte[] {9, 8, 7});

        long id = publicacoes.cadastrar(usuario,
                new PedidoCadastroPublicacao(Tipo.PROPRIA, "Com foto", null, imagem, Destino.SOMENTE_SISTEMA)).orElseThrow();

        assertThat(encontrar(usuario, id).temImagem()).isTrue();
        assertThat(publicacoes.buscarImagem(usuario, id)).get()
                .satisfies(lida -> assertThat(lida.conteudo()).containsExactly(9, 8, 7));
    }

    @Test
    void jaNoLinkedinExigeLinkELegaOrigemLinkedin() {
        String usuario = criarConta();

        assertThatThrownBy(() -> publicacoes.cadastrar(usuario,
                new PedidoCadastroPublicacao(Tipo.PROPRIA, "Já postei", null, null, Destino.JA_NO_LINKEDIN)))
                .isInstanceOf(IllegalArgumentException.class);

        long id = publicacoes.cadastrar(usuario, new PedidoCadastroPublicacao(Tipo.PROPRIA, "Já postei",
                "https://www.linkedin.com/feed/update/y", null, Destino.JA_NO_LINKEDIN)).orElseThrow();
        assertThat(encontrar(usuario, id).origem()).isEqualTo(Origem.LINKEDIN);
    }

    @Test
    void publicarNoLinkedinSemConexaoNaoGrava() {
        String usuario = criarConta();

        assertThat(publicacoes.publicarNoLinkedinDisponivel(usuario)).isFalse();
        assertThatThrownBy(() -> publicacoes.cadastrar(usuario,
                new PedidoCadastroPublicacao(Tipo.PROPRIA, "Nova", null, null, Destino.PUBLICAR_NO_LINKEDIN)))
                .isInstanceOf(PublicacaoNoLinkedinIndisponivelException.class);
        assertThat(publicacoes.listar(usuario)).isEmpty();
    }

    @Test
    void linkVazioViraNulo() {
        String usuario = criarConta();

        long id = publicacoes.cadastrar(usuario,
                new PedidoCadastroPublicacao(Tipo.PROPRIA, "Sem link", "  ", null, null)).orElseThrow();

        assertThat(encontrar(usuario, id).url()).isNull();
    }

    @Test
    void recusaLinkSemHttps() {
        String usuario = criarConta();

        assertThatThrownBy(() -> publicacoes.cadastrar(usuario,
                new PedidoCadastroPublicacao(Tipo.PROPRIA, "Oi", "www.exemplo.com", null, null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void recusaImagemQueNaoEhFoto() {
        String usuario = criarConta();
        PublicacaoImagem texto = new PublicacaoImagem("text/plain", new byte[] {1});

        assertThatThrownBy(() -> publicacoes.cadastrar(usuario,
                new PedidoCadastroPublicacao(Tipo.PROPRIA, "Oi", null, texto, null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void semContaConectadaNaoCadastra() {
        assertThat(publicacoes.cadastrar("sem-conta-" + UUID.randomUUID(),
                new PedidoCadastroPublicacao(Tipo.PROPRIA, "Oi", null, null, null))).isEmpty();
    }

    private Publicacao encontrar(String usuario, long id) {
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
