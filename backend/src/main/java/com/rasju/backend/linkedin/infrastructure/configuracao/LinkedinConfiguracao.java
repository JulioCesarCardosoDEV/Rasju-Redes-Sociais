package com.rasju.backend.linkedin.infrastructure.configuracao;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configurações do LinkedIn lidas do application.properties (prefixo "linkedin").
 * clientId e clientSecret vêm do .env; redirectUri precisa ser igual ao cadastrado no portal do LinkedIn.
 * escopos são as permissões pedidas na conexão, separadas por espaço. Incluir "w_member_social" só depois
 * de o produto "Share on LinkedIn" estar aprovado no portal, senão o LinkedIn recusa a conexão.
 */
@ConfigurationProperties(prefix = "linkedin")
public record LinkedinConfiguracao(String clientId, String clientSecret, String redirectUri, String escopos, String versaoApi) {

    /** Diz se a conexão pede a permissão de publicar em nome do membro. */
    public boolean permitePublicar() {
        return escopos != null && java.util.Arrays.asList(escopos.split("\\s+")).contains("w_member_social");
    }
}
