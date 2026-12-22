package com.rasju.backend.linkedin.application;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Guarda o "state" de cada tentativa de conexão até o LinkedIn devolver o usuário.
 * Cada state vale uma única vez e expira em pouco tempo.
 *
 * Limitação atual: fica em memória, então some se a aplicação reiniciar.
 * Serve para o começo; depois vamos mover para um lugar persistente.
 */
@Component
public class LinkedinEstadosConexao {

    private static final Duration VALIDADE = Duration.ofMinutes(10);

    private final SecureRandom random = new SecureRandom();
    private final Map<String, Registro> estados = new ConcurrentHashMap<>();

    private record Registro(String usuarioId, Instant criadoEm) {
    }

    /** Gera um state aleatório e não previsível, associado ao usuário que iniciou a conexão. */
    public String gerar(String usuarioId) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String estado = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        estados.put(estado, new Registro(usuarioId, Instant.now()));
        return estado;
    }

    /**
     * Confere o state que voltou do LinkedIn. Remove o registro (uso único),
     * então o mesmo state não serve duas vezes. Vazio se for desconhecido ou expirado.
     */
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
}
