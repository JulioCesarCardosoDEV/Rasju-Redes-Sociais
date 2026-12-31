package com.rasju.backend.vagas.domain;

import java.util.List;
import java.util.Optional;

/** Guarda as vagas de cada usuário. Uma mesma vaga não é guardada duas vezes para o mesmo usuário. */
public interface VagasRepositorio {

    void salvar(String usuarioId, List<Vaga> vagas);

    default List<Vaga> listar(String usuarioId) {
        return listar(usuarioId, FiltroVagas.vazio());
    }

    /** Vagas guardadas do usuário que passam no filtro. */
    List<Vaga> listar(String usuarioId, FiltroVagas filtro);

    /** Vaga com os detalhes já guardados, ou vazio se a vaga não existe para este usuário. */
    Optional<VagaComDetalhe> buscar(String usuarioId, String jobId);

    void salvarDetalhe(String usuarioId, String jobId, DetalheVaga detalhe);

    /** Empresas das vagas guardadas, da que tem mais vagas para a que tem menos. */
    List<Empresa> listarEmpresas(String usuarioId);
}
