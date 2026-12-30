package com.rasju.backend.vagas.domain;

/** O que procurar e onde, já limpos. O local é nulo quando não informado. */
public record CriterioBusca(String termo, String localizacao) {

    public CriterioBusca {
        if (termo == null || termo.isBlank()) {
            throw new IllegalArgumentException("Informe o que procurar.");
        }
        termo = termo.strip();
        localizacao = localizacao == null || localizacao.isBlank() ? null : localizacao.strip();
    }
}
