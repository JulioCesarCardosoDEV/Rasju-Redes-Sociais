package com.rasju.backend.linkedin.infrastructure;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;

/**
 * Conhece os endereços e o formato do OAuth2 do LinkedIn.
 * Monta a URL para a qual o usuário é enviado para autorizar o app.
 */
@Component
public class LinkedinOAuthClient {

    private static final String URL_AUTORIZACAO = "https://www.linkedin.com/oauth/v2/authorization";

    // "openid" + "profile" + "email" são o escopo do login com OpenID Connect
    private static final String ESCOPOS = "openid profile email";

    private final LinkedinProperties props;

    public LinkedinOAuthClient(LinkedinProperties props) {
        this.props = props;
    }

    public String urlDeAutorizacao(String state) {
        return URL_AUTORIZACAO
                + "?response_type=code"
                + "&client_id=" + codificar(props.clientId())
                + "&redirect_uri=" + codificar(props.redirectUri())
                + "&state=" + codificar(state)
                + "&scope=" + codificar(ESCOPOS);
    }

    // URLEncoder usa "+" para espaço, mas em URLs o padrão é "%20"
    private static String codificar(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
