package com.rasju.backend.linkedin.interfaces;

import com.rasju.backend.linkedin.domain.LinkedinConta;
import java.time.Instant;

/** O que o frontend recebe sobre a conta conectada. Não expõe o token. */
public record ContaLinkedinResposta(String nome, String email, String urlFoto, Instant conectadaEm) {

    public static ContaLinkedinResposta de(LinkedinConta conta, String urlFoto) {
        return new ContaLinkedinResposta(conta.nome(), conta.email(), urlFoto, conta.conectadaEm());
    }
}
