package com.rasju.backend.linkedin.interfaces;

import com.rasju.backend.linkedin.application.conexao.LinkedinConexaoService;
import com.rasju.backend.linkedin.application.perfil.LinkedinPerfilDadosImportados;
import com.rasju.backend.linkedin.application.perfil.LinkedinPerfilDadosService;
import com.rasju.backend.linkedin.domain.LinkedinConta;
import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Camada de entrada da integração com o LinkedIn: recebe as requisições HTTP
 * e delega ao serviço de aplicação. Não contém regra de negócio.
 */
@RestController
@RequestMapping("/linkedin")
public class LinkedinConexaoController {

    private static final Logger log = LoggerFactory.getLogger(LinkedinConexaoController.class);

    private final LinkedinConexaoService conexao;
    private final LinkedinPerfilDadosService perfil;
    private final String usuarioDeTeste;
    private final String urlRetornoFrontend;

    public LinkedinConexaoController(LinkedinConexaoService conexao,
                                     LinkedinPerfilDadosService perfil,
                                     @Value("${linkedin.usuario-de-teste}") String usuarioDeTeste,
                                     @Value("${linkedin.url-retorno-frontend}") String urlRetornoFrontend) {
        this.conexao = conexao;
        this.perfil = perfil;
        this.usuarioDeTeste = usuarioDeTeste;
        this.urlRetornoFrontend = urlRetornoFrontend;
    }

    /** Redireciona o navegador para a tela de autorização do LinkedIn (HTTP 302). */
    @GetMapping("/conectar")
    public ResponseEntity<Void> conectar() {
        String urlAutorizacao = conexao.gerarLinkDeAutorizacao(usuarioDeTeste);
        return redirecionar(urlAutorizacao);
    }

    /** Diz se o usuário tem conta do LinkedIn conectada. 200 com os dados, ou 404 se não tiver. */
    @GetMapping("/conta")
    public ResponseEntity<ContaLinkedinResposta> conta() {
        return conexao.buscarConta(usuarioDeTeste)
                .map(conta -> ResponseEntity.ok(ContaLinkedinResposta.de(conta, urlDaFoto(conta))))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** Foto de perfil guardada no nosso banco. */
    @GetMapping("/foto")
    public ResponseEntity<byte[]> foto() {
        return perfil.buscarFoto(usuarioDeTeste)
                .map(foto -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(foto.tipo()))
                        .body(foto.conteudo()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** Resumo do perfil importado do LinkedIn. */
    @GetMapping("/perfil")
    public ResponseEntity<LinkedinPerfilDadosImportados> perfil() {
        return perfil.buscar(usuarioDeTeste)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** Desconecta a conta do LinkedIn: remove só o token, e mantém os dados pessoais. Responde 204 sempre. */
    @DeleteMapping("/conta")
    public ResponseEntity<Void> desconectar() {
        conexao.desconectar(usuarioDeTeste);
        return ResponseEntity.noContent().build();
    }

    /**
     * Recebe o retorno do LinkedIn. Conclui a conexão e redireciona o usuário de volta ao frontend,
     * com o resultado na URL. Se algo der errado, também redireciona, com "erro".
     */
    @GetMapping("/callback")
    public ResponseEntity<Void> callback(@RequestParam(required = false) String code,
                                         @RequestParam(required = false) String state) {
        try {
            conexao.conectarContaAutorizada(code, state);
            return redirecionar(urlRetornoFrontend + "?linkedin=conectado");
        } catch (RuntimeException e) {
            log.warn("Falha ao conectar a conta com o LinkedIn: {}", e.getMessage());
            return redirecionar(urlRetornoFrontend + "?linkedin=erro");
        }
    }

    /** Prefere a foto guardada. Sem ela, usa a do login, que vem em 100x100. */
    private String urlDaFoto(LinkedinConta conta) {
        return perfil.temFoto(conta.id()) ? "/linkedin/foto" : conta.urlFoto();
    }

    private ResponseEntity<Void> redirecionar(String url) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(url))
                .build();
    }
}
