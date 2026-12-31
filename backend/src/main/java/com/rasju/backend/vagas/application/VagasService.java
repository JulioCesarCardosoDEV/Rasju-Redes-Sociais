package com.rasju.backend.vagas.application;

import com.rasju.backend.vagas.domain.CriterioBusca;
import com.rasju.backend.vagas.domain.DetalheVaga;
import com.rasju.backend.vagas.domain.Empresa;
import com.rasju.backend.vagas.domain.FiltroVagas;
import com.rasju.backend.vagas.domain.Vaga;
import com.rasju.backend.vagas.domain.VagaComDetalhe;
import com.rasju.backend.vagas.domain.VagasRepositorio;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class VagasService {

    private final FonteDeVagas fonte;
    private final VagasRepositorio repositorio;
    private final Map<String, CompletableFuture<DetalheVaga>> consultasEmAndamento = new ConcurrentHashMap<>();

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

    public List<Vaga> listar(String usuarioId, FiltroVagas filtro) {
        return repositorio.listar(usuarioId, filtro);
    }

    public List<Empresa> listarEmpresas(String usuarioId) {
        return repositorio.listarEmpresas(usuarioId);
    }

    /** Devolve a vaga com detalhes. Só consulta a fonte na primeira vez, e guarda o resultado. */
    public VagaComDetalhe detalhar(String usuarioId, String jobId) {
        VagaComDetalhe guardada = repositorio.buscar(usuarioId, jobId)
                .orElseThrow(() -> new VagaNaoEncontradaException("Vaga não encontrada."));
        if (guardada.temDetalhe()) {
            return guardada;
        }
        return new VagaComDetalhe(guardada.vaga(), consultarUmaVez(usuarioId, jobId));
    }

    /** Pedidos da mesma vaga feitos durante uma consulta esperam o resultado dela, sem pagar outra. */
    private DetalheVaga consultarUmaVez(String usuarioId, String jobId) {
        String chave = usuarioId + "/" + jobId;
        CompletableFuture<DetalheVaga> consulta = new CompletableFuture<>();
        CompletableFuture<DetalheVaga> emAndamento = consultasEmAndamento.putIfAbsent(chave, consulta);
        if (emAndamento != null) {
            return aguardar(emAndamento);
        }
        try {
            DetalheVaga detalhe = fonte.buscarDetalhe(jobId);
            repositorio.salvarDetalhe(usuarioId, jobId, detalhe);
            consulta.complete(detalhe);
            return detalhe;
        } catch (RuntimeException | Error falha) {
            consulta.completeExceptionally(falha);
            throw falha;
        } finally {
            consultasEmAndamento.remove(chave, consulta);
        }
    }

    private static DetalheVaga aguardar(CompletableFuture<DetalheVaga> consulta) {
        try {
            return consulta.join();
        } catch (CompletionException falha) {
            if (falha.getCause() instanceof RuntimeException causa) {
                throw causa;
            }
            throw falha;
        }
    }
}
