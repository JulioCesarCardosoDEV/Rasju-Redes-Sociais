package com.rasju.backend.linkedin.infrastructure.conexao;

import com.rasju.backend.linkedin.infrastructure.configuracao.LinkedinConfiguracao;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.rasju.backend.linkedin.application.conexao.LinkedinAutenticacao.PerfilMembro;
import com.rasju.backend.linkedin.application.conexao.LinkedinAutenticacao.TokenLinkedin;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

class LinkedinAutenticacaoHttpTests {

    private final LinkedinAutenticacaoHttp cliente = new LinkedinAutenticacaoHttp(new LinkedinConfiguracao(
            "meu-id", "segredo", "https://retorno", "openid profile", "202610"));

    private MockRestServiceServer linkedin;

    @BeforeEach
    void simularOLinkedin() {
        RestClient.Builder builder = RestClient.builder();
        linkedin = MockRestServiceServer.bindTo(builder).build();
        ReflectionTestUtils.setField(cliente, "restClient", builder.build());
    }

    @Test
    void urlDeAutorizacaoLevaOsParametrosCodificados() {
        assertThat(cliente.urlDeAutorizacao("abc"))
                .startsWith("https://www.linkedin.com/oauth/v2/authorization?response_type=code")
                .contains("client_id=meu-id", "redirect_uri=https%3A%2F%2Fretorno", "state=abc",
                        "scope=openid%20profile")
                .doesNotContain("segredo");
    }

    @Test
    void trocaOCodigoPorTokenComAValidade() {
        MultiValueMap<String, String> esperado = new LinkedMultiValueMap<>();
        esperado.add("grant_type", "authorization_code");
        esperado.add("code", "codigo");
        esperado.add("redirect_uri", "https://retorno");
        esperado.add("client_id", "meu-id");
        esperado.add("client_secret", "segredo");
        linkedin.expect(requestTo("https://www.linkedin.com/oauth/v2/accessToken"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().formData(esperado))
                .andRespond(withSuccess("{\"access_token\":\"t\",\"expires_in\":3600}", MediaType.APPLICATION_JSON));
        Instant antes = Instant.now();

        TokenLinkedin token = cliente.trocarCodigoPorToken("codigo");

        assertThat(token.valor()).isEqualTo("t");
        assertThat(token.expiraEm()).isBetween(antes.plusSeconds(3600), Instant.now().plusSeconds(3600));
        linkedin.verify();
    }

    @Test
    void buscaOPerfilComOToken() {
        linkedin.expect(requestTo("https://api.linkedin.com/v2/userinfo"))
                .andExpect(header("Authorization", "Bearer t"))
                .andRespond(withSuccess(
                        "{\"sub\":\"membro\",\"name\":\"Ana\",\"email\":\"a@exemplo.com\",\"picture\":\"https://foto\"}",
                        MediaType.APPLICATION_JSON));

        assertThat(cliente.buscarPerfil("t"))
                .isEqualTo(new PerfilMembro("membro", "Ana", "a@exemplo.com", "https://foto"));
        linkedin.verify();
    }
}
