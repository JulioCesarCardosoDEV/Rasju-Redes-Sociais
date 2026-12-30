package com.rasju.backend.linkedin.infrastructure.conexao;

import com.rasju.backend.linkedin.application.conexao.LinkedinCodigosDeLogin;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Guarda os códigos de login na memória da aplicação. Cada código tem 32 bytes aleatórios,
 * vale uma única vez e vence em 10 minutos.
 *
 * Limitações: se a aplicação reiniciar, os logins em andamento se perdem e o usuário precisa clicar em
 * conectar de novo. Também não funciona com mais de uma instância do backend, e códigos de logins
 * abandonados ficam na memória até o reinício.
 */
@Component
public class LinkedinCodigosDeLoginMemoria implements LinkedinCodigosDeLogin {

    private static final Duration VALIDADE = Duration.ofMinutes(10);

    private final SecureRandom random = new SecureRandom();
    private final Map<String, Login> logins = new ConcurrentHashMap<>();

    @Override
    public String gerar(String usuarioId) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String state = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        logins.put(state, new Login(usuarioId, Instant.now()));
        return state;
    }

    @Override
    public Optional<String> consumir(String state) {
        if (state == null) {
            return Optional.empty();
        }
        Login login = logins.remove(state);
        if (login == null || Instant.now().isAfter(login.criadoEm().plus(VALIDADE))) {
            return Optional.empty();
        }
        return Optional.of(login.usuarioId());
    }

    private record Login(String usuarioId, Instant criadoEm) {
    }
}
