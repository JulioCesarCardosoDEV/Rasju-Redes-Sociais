package com.rasju.backend.linkedin.interfaces;

import com.rasju.backend.linkedin.domain.LinkedinConta;
import java.time.Instant;

/** O que o frontend recebe sobre a conta conectada. Não expõe o token. */
public record ContaLinkedinResposta(String nome, String email, Instant conectadaEm) {

    public static ContaLinkedinResposta de(LinkedinConta conta) {
        return new ContaLinkedinResposta(conta.nome(), conta.email(), conta.conectadaEm());
    }
}
