package com.rasju.backend.linkedin.infrastructure;

import com.rasju.backend.linkedin.application.LinkedinEstadosConexao;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Implementação em memória dos states de conexão.
 * Cada state vale uma única vez e expira em 10 minutos.
 *
 * Limitação atual: some se a aplicação reiniciar. Depois vamos mover para um lugar persistente.
 */
@Component
public class LinkedinEstadosConexaoMemoria implements LinkedinEstadosConexao {

    private static final Duration VALIDADE = Duration.ofMinutes(10);

    private final SecureRandom random = new SecureRandom();
    private final Map<String, Registro> estados = new ConcurrentHashMap<>();

    @Override
    public String gerar(String usuarioId) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String estado = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        estados.put(estado, new Registro(usuarioId, Instant.now()));
        return estado;
    }

    @Override
    public Optional<String> consumir(String estado) {
        if (estado == null) {
            return Optional.empty();
        }
        Registro registro = estados.remove(estado);
        if (registro == null || Instant.now().isAfter(registro.criadoEm().plus(VALIDADE))) {
            return Optional.empty();
        }
        return Optional.of(registro.usuarioId());
    }

    private record Registro(String usuarioId, Instant criadoEm) {
    }
}
