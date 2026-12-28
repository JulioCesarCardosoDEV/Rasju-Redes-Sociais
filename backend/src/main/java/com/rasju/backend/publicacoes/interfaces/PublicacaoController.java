package com.rasju.backend.publicacoes.interfaces;

import com.rasju.backend.publicacoes.application.Publicacao;
import com.rasju.backend.publicacoes.application.PublicacaoService;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    /** Lista as publicações do usuário. Responde 200 com lista vazia se não houver nenhuma. */
    @GetMapping
    public List<Publicacao> listar() {
        return publicacoes.listar(usuarioDeTeste);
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
