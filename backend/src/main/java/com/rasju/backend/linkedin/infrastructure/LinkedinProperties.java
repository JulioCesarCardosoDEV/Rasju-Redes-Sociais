package com.rasju.backend.linkedin.infrastructure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configurações do LinkedIn lidas do application.properties (prefixo "linkedin").
 * clientId e clientSecret vêm do .env; redirectUri precisa ser igual ao cadastrado no portal do LinkedIn.
 */
@ConfigurationProperties(prefix = "linkedin")
public record LinkedinProperties(String clientId, String clientSecret, String redirectUri) {
}
