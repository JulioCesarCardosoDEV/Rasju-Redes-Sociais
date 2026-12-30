package com.rasju.backend.vagas.domain;

/** Vaga com os detalhes. O detalhe fica nulo enquanto ainda não foi buscado na fonte. */
public record VagaComDetalhe(Vaga vaga, DetalheVaga detalhe) {

    /** Diz se o detalhe já foi buscado na fonte. */
    public boolean temDetalhe() {
        return detalhe != null;
    }
}
