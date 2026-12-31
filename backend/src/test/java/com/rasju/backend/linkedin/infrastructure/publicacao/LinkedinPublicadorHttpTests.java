package com.rasju.backend.linkedin.infrastructure.publicacao;

import com.rasju.backend.linkedin.infrastructure.configuracao.LinkedinConfiguracao;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.rasju.backend.linkedin.domain.LinkedinConta;
import com.rasju.backend.linkedin.domain.LinkedinContaRepositorio;
import com.rasju.backend.publicacoes.application.linkedin.PublicacaoNoLinkedinIndisponivelException;
import com.rasju.backend.publicacoes.application.linkedin.PublicadorLinkedin.PublicacaoCriadaNoLinkedin;
import com.rasju.backend.publicacoes.domain.PublicacaoImagem;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

@ExtendWith(MockitoExtension.class)
class LinkedinPublicadorHttpTests {

    private static final String URL_POSTS = "https://api.linkedin.com/rest/posts";
    private static final String URL_POST_1 = URL_POSTS + "/urn%3Ali%3Ashare%3A1";

    @Mock
    LinkedinContaRepositorio contas;

    private LinkedinPublicadorHttp publicador;
    private MockRestServiceServer linkedin;

    @BeforeEach
    void simularOLinkedin() {
        publicador = publicadorComEscopos("openid w_member_social");
        RestClient.Builder builder = RestClient.builder();
        linkedin = MockRestServiceServer.bindTo(builder).build();
        ReflectionTestUtils.setField(publicador, "restClient", builder.build());
    }

    @Test
    void disponivelComPermissaoETokenValido() {
        conectar();

        assertThat(publicador.disponivel("usuario")).isTrue();
    }

    @Test
    void indisponivelSemPermissaoDePublicar() {
        assertThat(publicadorComEscopos("openid profile").disponivel("usuario")).isFalse();
    }

    @Test
    void indisponivelComContaDesconectada() {
        LinkedinConta conta = conta();
        conta.desconectar();
        when(contas.buscarPorUsuario("usuario")).thenReturn(Optional.of(conta));

        assertThat(publicador.disponivel("usuario")).isFalse();
    }

    @Test
    void publicaOTextoEDevolveOUrnEOLink() {
        conectar();
        linkedin.expect(requestTo(URL_POSTS))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer token"))
                .andExpect(header("LinkedIn-Version", "202610"))
                .andExpect(jsonPath("$.author").value("urn:li:person:membro"))
                .andExpect(jsonPath("$.commentary").value("Olá"))
                .andExpect(jsonPath("$.content").doesNotExist())
                .andRespond(criado("urn:li:share:1"));

        PublicacaoCriadaNoLinkedin criada = publicador.publicar("usuario", "Olá", null);

        assertThat(criada.urn()).isEqualTo("urn:li:share:1");
        assertThat(criada.link()).isEqualTo("https://www.linkedin.com/feed/update/urn%3Ali%3Ashare%3A1");
        linkedin.verify();
    }

    @Test
    void enviaAImagemAntesDePublicar() {
        conectar();
        linkedin.expect(requestTo("https://api.linkedin.com/rest/images?action=initializeUpload"))
                .andRespond(withSuccess(
                        "{\"value\":{\"uploadUrl\":\"https://upload.exemplo/1\",\"image\":\"urn:li:image:9\"}}",
                        MediaType.APPLICATION_JSON));
        linkedin.expect(requestTo("https://upload.exemplo/1"))
                .andExpect(method(HttpMethod.PUT))
                .andExpect(content().bytes(new byte[] {1, 2}))
                .andRespond(withSuccess());
        linkedin.expect(requestTo(URL_POSTS))
                .andExpect(jsonPath("$.content.media.id").value("urn:li:image:9"))
                .andRespond(criado("urn:li:share:1"));

        publicador.publicar("usuario", "Olá", new PublicacaoImagem("image/png", new byte[] {1, 2}));

        linkedin.verify();
    }

    @Test
    void recusaDePermissaoPedeParaReconectar() {
        conectar();
        linkedin.expect(requestTo(URL_POSTS)).andRespond(withStatus(HttpStatus.FORBIDDEN));

        assertThatThrownBy(() -> publicador.publicar("usuario", "Olá", null))
                .isInstanceOf(PublicacaoNoLinkedinIndisponivelException.class)
                .hasMessageContaining("Reconecte");
    }

    @Test
    void outroErroInformaOCodigo() {
        conectar();
        linkedin.expect(requestTo(URL_POSTS)).andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThatThrownBy(() -> publicador.publicar("usuario", "Olá", null))
                .isInstanceOf(PublicacaoNoLinkedinIndisponivelException.class)
                .hasMessageContaining("500");
    }

    @Test
    void respostaSemIdentificadorViraErro() {
        conectar();
        linkedin.expect(requestTo(URL_POSTS)).andRespond(withStatus(HttpStatus.CREATED));

        assertThatThrownBy(() -> publicador.publicar("usuario", "Olá", null))
                .isInstanceOf(PublicacaoNoLinkedinIndisponivelException.class)
                .hasMessageContaining("identificador");
    }

    @Test
    void publicarSemContaNaoChamaOLinkedin() {
        when(contas.buscarPorUsuario("usuario")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> publicador.publicar("usuario", "Olá", null))
                .isInstanceOf(PublicacaoNoLinkedinIndisponivelException.class);
        linkedin.verify();
    }

    @Test
    void removeOPostPeloUrn() {
        conectar();
        linkedin.expect(requestTo(URL_POST_1))
                .andExpect(method(HttpMethod.DELETE))
                .andRespond(withStatus(HttpStatus.NO_CONTENT));

        publicador.remover("usuario", "urn:li:share:1");

        linkedin.verify();
    }

    @Test
    void postQueJaNaoExisteContaComoRemovido() {
        conectar();
        linkedin.expect(requestTo(URL_POST_1)).andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatCode(() -> publicador.remover("usuario", "urn:li:share:1")).doesNotThrowAnyException();
    }

    @Test
    void recusaNaRemocaoViraErro() {
        conectar();
        linkedin.expect(requestTo(URL_POST_1)).andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertThatThrownBy(() -> publicador.remover("usuario", "urn:li:share:1"))
                .isInstanceOf(PublicacaoNoLinkedinIndisponivelException.class);
    }

    @Test
    void removerSemContaNaoChamaOLinkedin() {
        when(contas.buscarPorUsuario("usuario")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> publicador.remover("usuario", "urn:li:share:1"))
                .isInstanceOf(PublicacaoNoLinkedinIndisponivelException.class);
        linkedin.verify();
    }

    private LinkedinPublicadorHttp publicadorComEscopos(String escopos) {
        return new LinkedinPublicadorHttp(contas,
                new LinkedinConfiguracao("id", "segredo", "https://retorno", escopos, "202610"));
    }

    private static org.springframework.test.web.client.ResponseCreator criado(String urn) {
        HttpHeaders cabecalhos = new HttpHeaders();
        cabecalhos.set("x-restli-id", urn);
        return withStatus(HttpStatus.CREATED).headers(cabecalhos);
    }

    private void conectar() {
        when(contas.buscarPorUsuario("usuario")).thenReturn(Optional.of(conta()));
    }

    private LinkedinConta conta() {
        Instant agora = Instant.now();
        return LinkedinConta.conectar("usuario", "membro", null, null, null, "token", agora.plusSeconds(60), agora);
    }
}
