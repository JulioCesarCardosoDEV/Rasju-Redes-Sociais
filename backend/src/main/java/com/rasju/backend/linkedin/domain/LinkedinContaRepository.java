package com.rasju.backend.linkedin.domain;

import java.util.Optional;

/** Porta de persistência do aggregate LinkedinConta. A implementação com JPA fica em infrastructure. */
public interface LinkedinContaRepository {

    Optional<LinkedinConta> buscarPorUsuario(String usuarioId);

    void salvar(LinkedinConta conta);
}
