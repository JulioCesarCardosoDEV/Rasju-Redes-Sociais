package com.rasju.backend.linkedin.interfaces;

import com.rasju.backend.linkedin.application.LinkedinIniciarConexao;
import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Camada de entrada da integração com o LinkedIn: recebe as requisições HTTP
 * e delega ao caso de uso. Não contém regra de negócio.
 */
@RestController
@RequestMapping("/linkedin")
public class LinkedinConexaoController {

    private final LinkedinIniciarConexao iniciarConexao;
    private final String usuarioDeTeste;

    public LinkedinConexaoController(LinkedinIniciarConexao iniciarConexao,
                                     @Value("${linkedin.usuario-de-teste}") String usuarioDeTeste) {
        this.iniciarConexao = iniciarConexao;
        this.usuarioDeTeste = usuarioDeTeste;
    }

    /** Redireciona o navegador para a tela de autorização do LinkedIn (HTTP 302). */
    @GetMapping("/conectar")
    public ResponseEntity<Void> conectar() {
        String urlAutorizacao = iniciarConexao.executar(usuarioDeTeste);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(urlAutorizacao))
                .build();
    }
}
