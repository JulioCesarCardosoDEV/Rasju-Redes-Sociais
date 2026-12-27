package com.rasju.backend.linkedin.infrastructure;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.rasju.backend.linkedin.application.LinkedinIntegracao;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

/**
 * Conhece os endereços e o formato do OAuth2 do LinkedIn.
 * Monta a URL de autorização e faz as chamadas servidor a servidor (troca do código e perfil).
 */
@Component
public class LinkedinOAuthClient implements LinkedinIntegracao {

    private static final String URL_AUTORIZACAO = "https://www.linkedin.com/oauth/v2/authorization";
    private static final String URL_TOKEN = "https://www.linkedin.com/oauth/v2/accessToken";
    private static final String URL_PERFIL = "https://api.linkedin.com/v2/userinfo";

    // "openid" + "profile" + "email" são o escopo do login com OpenID Connect
    private static final String ESCOPOS = "openid profile email";

    private final LinkedinProperties props;
    private final RestClient restClient;

    public LinkedinOAuthClient(LinkedinProperties props) {
        this.props = props;
        this.restClient = RestClient.create();
    }

    @Override
    public String urlDeAutorizacao(String state) {
        return URL_AUTORIZACAO
                + "?response_type=code"
                + "&client_id=" + codificar(props.clientId())
                + "&redirect_uri=" + codificar(props.redirectUri())
                + "&state=" + codificar(state)
                + "&scope=" + codificar(ESCOPOS);
    }

    /** Troca o código devolvido pelo LinkedIn por um token de acesso. Usa o client_secret. */
    @Override
    public TokenLinkedin trocarCodigoPorToken(String codigo) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "authorization_code");
        form.add("code", codigo);
        form.add("redirect_uri", props.redirectUri());
        form.add("client_id", props.clientId());
        form.add("client_secret", props.clientSecret());

        RespostaToken resposta = restClient.post()
                .uri(URL_TOKEN)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(RespostaToken.class);

        // O LinkedIn informa a validade em segundos a partir de agora; guardamos a data exata
        return new TokenLinkedin(resposta.accessToken(), Instant.now().plusSeconds(resposta.expiresIn()));
    }

    /** Busca nome, e-mail e foto do membro usando o token de acesso. */
    @Override
    public PerfilMembro buscarPerfil(String tokenAcesso) {
        PerfilLinkedin perfil = restClient.get()
                .uri(URL_PERFIL)
                .headers(h -> h.setBearerAuth(tokenAcesso))
                .retrieve()
                .body(PerfilLinkedin.class);

        return new PerfilMembro(perfil.sub(), perfil.nome(), perfil.email(), perfil.urlFoto());
    }

    // URLEncoder usa "+" para espaço, mas em URLs o padrão é "%20"
    private static String codificar(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8).replace("+", "%20");
    }

    /** Resposta do LinkedIn ao trocar o código pelo token. Formato do LinkedIn, fica só aqui. */
    public record RespostaToken(
            @JsonProperty("access_token") String accessToken,
            @JsonProperty("expires_in") long expiresIn) {
    }

    /** Dados do membro devolvidos pelo endpoint userinfo. Formato do LinkedIn, fica só aqui. */
    public record PerfilLinkedin(
            @JsonProperty("sub") String sub,
            @JsonProperty("name") String nome,
            @JsonProperty("email") String email,
            @JsonProperty("picture") String urlFoto) {
    }
}
