package com.rasju.backend.vagas.domain;

import java.time.LocalDate;

/** Vaga de emprego no formato do sistema, independente da fonte que a encontrou. */
public record Vaga(
        String jobId,
        String titulo,
        String empresa,
        String localizacao,
        LocalDate publicadaEm,
        String link,
        String termoBusca) {
}
