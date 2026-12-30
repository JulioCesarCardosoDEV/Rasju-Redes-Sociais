package com.rasju.backend.vagas.domain;

import java.util.List;
import java.util.Optional;

/** Guarda as vagas de cada usuário. Uma mesma vaga não é guardada duas vezes para o mesmo usuário. */
public interface VagasRepositorio {

    void salvar(String usuarioId, List<Vaga> vagas);

    List<Vaga> listar(String usuarioId);

    /** Vaga com os detalhes já guardados, ou vazio se a vaga não existe para este usuário. */
    Optional<VagaComDetalhe> buscar(String usuarioId, String jobId);

    void salvarDetalhe(String usuarioId, String jobId, DetalheVaga detalhe);
}
