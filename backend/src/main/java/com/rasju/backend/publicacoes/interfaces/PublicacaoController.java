package com.rasju.backend.publicacoes.interfaces;

import com.rasju.backend.publicacoes.application.cadastro.FiltroPublicacoes;
import com.rasju.backend.publicacoes.application.cadastro.FiltroPublicacoes.Ordem;
import com.rasju.backend.publicacoes.application.cadastro.PedidoCadastroPublicacao;
import com.rasju.backend.publicacoes.application.cadastro.PedidoCadastroPublicacao.Destino;
import com.rasju.backend.publicacoes.application.linkedin.PublicacaoNoLinkedinIndisponivelException;
import com.rasju.backend.publicacoes.application.cadastro.PublicacaoService;
import com.rasju.backend.publicacoes.domain.Publicacao.Tipo;
import com.rasju.backend.publicacoes.domain.PublicacaoImagem;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Usa o prefixo /api porque /publicacoes já é o endereço da tela no frontend. */
@RestController
@RequestMapping("/api/publicacoes")
public class PublicacaoController {

    private final PublicacaoService publicacoes;
    private final String usuarioDeTeste;

    public PublicacaoController(PublicacaoService publicacoes,
                                @Value("${linkedin.usuario-de-teste}") String usuarioDeTeste) {
        this.publicacoes = publicacoes;
        this.usuarioDeTeste = usuarioDeTeste;
    }

    /** Lista as publicações do usuário, com busca, filtros e ordem opcionais. Responde 200 mesmo se vazia. */
    @GetMapping
    public List<PublicacaoResposta> listar(@RequestParam(required = false) String busca,
                                           @RequestParam(required = false) Tipo tipo,
                                           @RequestParam(required = false) Boolean comImagem,
                                           @RequestParam(required = false) Ordem ordem) {
        FiltroPublicacoes filtro = new FiltroPublicacoes(busca, tipo, comImagem, ordem);
        return publicacoes.listar(usuarioDeTeste, filtro).stream().map(PublicacaoResposta::de).toList();
    }

    /** Diz se é possível publicar direto no LinkedIn agora. */
    @GetMapping("/destinos")
    public Map<String, Boolean> destinos() {
        return Map.of("publicarNoLinkedin", publicacoes.publicarNoLinkedinDisponivel(usuarioDeTeste));
    }

    /**
     * Cadastra uma publicação, com imagem e destino opcionais. Responde 201 com o id, 400 se faltar dado
     * ou o arquivo não for aceito, e 409 se não houver conta conectada ou se o LinkedIn recusar a publicação.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Long>> cadastrar(@RequestParam Tipo tipo,
                                                       @RequestParam String assunto,
                                                       @RequestParam(required = false) String url,
                                                       @RequestParam(required = false) Destino destino,
                                                       @RequestParam(required = false) MultipartFile imagem)
            throws IOException {
        PublicacaoImagem arquivo = imagem == null || imagem.isEmpty() ? null
                : new PublicacaoImagem(imagem.getContentType(), imagem.getBytes());
        PedidoCadastroPublicacao cadastro = new PedidoCadastroPublicacao(tipo, assunto, url, arquivo, destino);

        return publicacoes.cadastrar(usuarioDeTeste, cadastro)
                .map(id -> ResponseEntity.created(URI.create("/api/publicacoes/" + id)).body(Map.of("id", id)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT).build());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> dadosInvalidos(IllegalArgumentException erro) {
        return ResponseEntity.badRequest().body(Map.of("erro", erro.getMessage()));
    }

    @ExceptionHandler(PublicacaoNoLinkedinIndisponivelException.class)
    public ResponseEntity<Map<String, String>> noLinkedinIndisponivel(PublicacaoNoLinkedinIndisponivelException erro) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erro", erro.getMessage()));
    }

    /** Corpo da edição: só o texto e o link podem mudar. */
    public record EdicaoPublicacao(String assunto, String url) {}

    /** Altera o texto e o link da publicação. 204 se alterou, 400 se os dados forem inválidos, 404 se não existir. */
    @PutMapping("/{id}")
    public ResponseEntity<Void> atualizar(@PathVariable long id, @RequestBody EdicaoPublicacao edicao) {
        return publicacoes.atualizar(usuarioDeTeste, id, edicao.assunto(), edicao.url())
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    /** Remove a publicação daqui e, se houver vínculo, do LinkedIn. 204 se removeu, 404 se não existir. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable long id) {
        return publicacoes.remover(usuarioDeTeste, id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    /** Imagem da publicação, ou 404 se ela não tiver. */
    @GetMapping("/{id}/imagem")
    public ResponseEntity<byte[]> imagem(@PathVariable long id) {
        return publicacoes.buscarImagem(usuarioDeTeste, id)
                .map(imagem -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(imagem.tipo()))
                        .body(imagem.conteudo()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
