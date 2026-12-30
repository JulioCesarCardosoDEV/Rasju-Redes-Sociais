package com.rasju.backend.vagas.application;

import com.rasju.backend.vagas.domain.DetalheVaga;
import com.rasju.backend.vagas.domain.Vaga;
import java.util.List;

/**
 * Porta para a fonte externa de vagas. A implementação com HTTP fica na infraestrutura.
 * As duas operações lançam VagaBuscaIndisponivelException se a fonte falhar.
 */
public interface FonteDeVagas {

    /** Busca vagas pelo termo e, opcionalmente, pelo local. */
    List<Vaga> buscar(String termo, String localizacao);

    /** Busca os detalhes de uma vaga pelo id dela. */
    DetalheVaga buscarDetalhe(String jobId);
}
