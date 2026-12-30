package com.rasju.backend.vagas.application;

import com.rasju.backend.vagas.domain.CriterioBusca;
import com.rasju.backend.vagas.domain.DetalheVaga;
import com.rasju.backend.vagas.domain.Vaga;
import com.rasju.backend.vagas.domain.VagaComDetalhe;
import com.rasju.backend.vagas.domain.VagasRepositorio;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class VagasService {

    private final FonteDeVagas fonte;
    private final VagasRepositorio repositorio;

    public VagasService(FonteDeVagas fonte, VagasRepositorio repositorio) {
        this.fonte = fonte;
        this.repositorio = repositorio;
    }

    /** Busca as vagas, guarda as novas e devolve o que a busca encontrou. */
    public List<Vaga> buscarESalvar(String usuarioId, String termo, String localizacao) {
        CriterioBusca criterio = new CriterioBusca(termo, localizacao);
        List<Vaga> encontradas = fonte.buscar(criterio.termo(), criterio.localizacao());
        repositorio.salvar(usuarioId, encontradas);
        return encontradas;
    }

    public List<Vaga> listar(String usuarioId) {
        return repositorio.listar(usuarioId);
    }

    /** Devolve a vaga com detalhes. Só consulta a fonte na primeira vez, e guarda o resultado. */
    public VagaComDetalhe detalhar(String usuarioId, String jobId) {
        VagaComDetalhe guardada = repositorio.buscar(usuarioId, jobId)
                .orElseThrow(() -> new VagaNaoEncontradaException("Vaga não encontrada."));
        if (guardada.temDetalhe()) {
            return guardada;
        }
        DetalheVaga detalhe = fonte.buscarDetalhe(jobId);
        repositorio.salvarDetalhe(usuarioId, jobId, detalhe);
        return new VagaComDetalhe(guardada.vaga(), detalhe);
    }
}
