package com.rasju.backend.vagas.interfaces;

import com.rasju.backend.vagas.application.VagaBuscaIndisponivelException;
import com.rasju.backend.vagas.application.VagaNaoEncontradaException;
import com.rasju.backend.vagas.application.VagasService;
import com.rasju.backend.vagas.domain.FiltroVagas;
import com.rasju.backend.vagas.domain.FiltroVagas.Ordem;
import com.rasju.backend.vagas.domain.Vaga;
import com.rasju.backend.vagas.domain.VagaComDetalhe;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vagas")
public class VagaController {

    private final VagasService vagas;
    private final String usuarioDeTeste;

    public VagaController(VagasService vagas, @Value("${linkedin.usuario-de-teste}") String usuarioDeTeste) {
        this.vagas = vagas;
        this.usuarioDeTeste = usuarioDeTeste;
    }

    /** Lista as vagas guardadas do usuário, com busca, filtros e ordem opcionais. */
    @GetMapping
    public List<Vaga> listar(@RequestParam(required = false) String busca,
                             @RequestParam(required = false) String empresa,
                             @RequestParam(required = false) String localizacao,
                             @RequestParam(required = false) String termoBusca,
                             @RequestParam(required = false) Ordem ordem) {
        FiltroVagas filtro = new FiltroVagas(busca, empresa, localizacao, termoBusca, ordem);
        return vagas.listar(usuarioDeTeste, filtro);
    }

    /** Devolve uma vaga com os detalhes. Na primeira vez, consulta a fonte e guarda o resultado. */
    @GetMapping("/{jobId}")
    public VagaComDetalhe detalhar(@PathVariable String jobId) {
        return vagas.detalhar(usuarioDeTeste, jobId);
    }

    /** Busca vagas na fonte externa, guarda as novas e devolve as encontradas nesta busca. */
    @PostMapping("/busca")
    public List<Vaga> buscar(@RequestBody BuscaVagas busca) {
        return vagas.buscarESalvar(usuarioDeTeste, busca.termo(), busca.localizacao());
    }

    public record BuscaVagas(String termo, String localizacao) {
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> dadosInvalidos(IllegalArgumentException erro) {
        return ResponseEntity.badRequest().body(Map.of("erro", erro.getMessage()));
    }

    @ExceptionHandler(VagaNaoEncontradaException.class)
    public ResponseEntity<Map<String, String>> naoEncontrada(VagaNaoEncontradaException erro) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", erro.getMessage()));
    }

    @ExceptionHandler(VagaBuscaIndisponivelException.class)
    public ResponseEntity<Map<String, String>> buscaIndisponivel(VagaBuscaIndisponivelException erro) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("erro", erro.getMessage()));
    }
}
