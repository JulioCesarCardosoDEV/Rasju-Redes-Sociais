package com.rasju.backend.linkedin.infrastructure.publicacao;

import com.rasju.backend.linkedin.infrastructure.configuracao.LinkedinConfiguracao;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.rasju.backend.linkedin.domain.LinkedinConta;
import com.rasju.backend.linkedin.domain.LinkedinContaRepositorio;
import com.rasju.backend.publicacoes.application.linkedin.PublicacaoNoLinkedinIndisponivelException;
import com.rasju.backend.publicacoes.application.linkedin.PublicadorLinkedin;
import com.rasju.backend.publicacoes.domain.PublicacaoImagem;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * Publica no LinkedIn em nome do membro, pela API de Posts. Exige a permissão w_member_social
 * (produto "Share on LinkedIn" aprovado no portal e incluído em linkedin.escopos).
 */
@Component
public class LinkedinPublicadorHttp implements PublicadorLinkedin {

    private static final String URL_POSTS = "https://api.linkedin.com/rest/posts";
    private static final String URL_INICIAR_IMAGEM = "https://api.linkedin.com/rest/images?action=initializeUpload";
    private static final String URL_PUBLICACAO = "https://www.linkedin.com/feed/update/";

    private final LinkedinContaRepositorio contas;
    private final LinkedinConfiguracao props;
    private final RestClient restClient;

    public LinkedinPublicadorHttp(LinkedinContaRepositorio contas, LinkedinConfiguracao props) {
        this.contas = contas;
        this.props = props;
        this.restClient = RestClient.create();
    }

    @Override
    public boolean disponivel(String usuarioId) {
        return props.permitePublicar() && contaComToken(usuarioId).isPresent();
    }

    @Override
    public PublicacaoCriadaNoLinkedin publicar(String usuarioId, String texto, PublicacaoImagem imagem) {
        LinkedinConta conta = contaComToken(usuarioId)
                .orElseThrow(() -> new PublicacaoNoLinkedinIndisponivelException(
                        "Conecte sua conta do LinkedIn antes de publicar."));
        String token = conta.tokenAcesso();
        String autor = "urn:li:person:" + conta.linkedinId();

        try {
            String urnImagem = imagem == null ? null : enviarImagem(token, autor, imagem);

            Map<String, Object> corpo = new LinkedHashMap<>();
            corpo.put("author", autor);
            corpo.put("commentary", texto);
            corpo.put("visibility", "PUBLIC");
            corpo.put("distribution", Map.of(
                    "feedDistribution", "MAIN_FEED",
                    "targetEntities", List.of(),
                    "thirdPartyDistributionChannels", List.of()));
            if (urnImagem != null) {
                corpo.put("content", Map.of("media", Map.of("id", urnImagem)));
            }
            corpo.put("lifecycleState", "PUBLISHED");
            corpo.put("isReshareDisabledByAuthor", false);

            String idDaPublicacao = restClient.post()
                    .uri(URL_POSTS)
                    .headers(cabecalhos(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(corpo)
                    .retrieve()
                    .toBodilessEntity()
                    .getHeaders()
                    .getFirst("x-restli-id");

            if (idDaPublicacao == null || idDaPublicacao.isBlank()) {
                throw new PublicacaoNoLinkedinIndisponivelException(
                        "O LinkedIn publicou, mas não devolveu o identificador do post. Cadastre o link manualmente.");
            }
            return new PublicacaoCriadaNoLinkedin(idDaPublicacao,
                    URL_PUBLICACAO + URLEncoder.encode(idDaPublicacao, StandardCharsets.UTF_8));
        } catch (RestClientResponseException erro) {
            throw traduzirErro(erro);
        }
    }

    /** Remove o post pelo URN. Se ele já não existir (404), considera removido. */
    @Override
    public void remover(String usuarioId, String urn) {
        LinkedinConta conta = contaComToken(usuarioId)
                .orElseThrow(() -> new PublicacaoNoLinkedinIndisponivelException(
                        "Conecte sua conta do LinkedIn para remover a publicação da rede."));
        try {
            restClient.delete()
                    .uri(URI.create(URL_POSTS + "/" + URLEncoder.encode(urn, StandardCharsets.UTF_8)))
                    .headers(cabecalhos(conta.tokenAcesso()))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException erro) {
            if (erro.getStatusCode().value() == 404) {
                return;
            }
            throw traduzirErro(erro);
        }
    }

    /** Envia a imagem em duas etapas: pede o endereço de upload e depois envia os bytes. Devolve o URN da imagem. */
    private String enviarImagem(String token, String autor, PublicacaoImagem imagem) {
        RespostaIniciarUpload inicio = restClient.post()
                .uri(URL_INICIAR_IMAGEM)
                .headers(cabecalhos(token))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("initializeUploadRequest", Map.of("owner", autor)))
                .retrieve()
                .body(RespostaIniciarUpload.class);

        restClient.put()
                .uri(URI.create(inicio.value().uploadUrl()))
                .contentType(MediaType.parseMediaType(imagem.tipo()))
                .body(imagem.conteudo())
                .retrieve()
                .toBodilessEntity();

        return inicio.value().image();
    }

    private Consumer<HttpHeaders> cabecalhos(String token) {
        return headers -> {
            headers.setBearerAuth(token);
            headers.set("LinkedIn-Version", props.versaoApi());
            headers.set("X-Restli-Protocol-Version", "2.0.0");
        };
    }

    private static PublicacaoNoLinkedinIndisponivelException traduzirErro(RestClientResponseException erro) {
        int status = erro.getStatusCode().value();
        if (status == 401 || status == 403) {
            return new PublicacaoNoLinkedinIndisponivelException(
                    "O LinkedIn recusou a publicação. Reconecte a conta com a permissão de publicação.");
        }
        String detalhe = erro.getResponseBodyAsString();
        return new PublicacaoNoLinkedinIndisponivelException(
                "O LinkedIn não aceitou a publicação agora (código " + status + ")."
                        + (detalhe == null || detalhe.isBlank() ? "" : " Resposta: " + detalhe));
    }

    private Optional<LinkedinConta> contaComToken(String usuarioId) {
        return contas.buscarPorUsuario(usuarioId)
                .filter(conta -> conta.tokenValido(Instant.now()));
    }

    /** Resposta da API de imagens. Formato do LinkedIn, fica só aqui. */
    public record RespostaIniciarUpload(@JsonProperty("value") Valor value) {
    }

    /** Endereço para enviar os bytes e o URN da imagem já criada. */
    public record Valor(@JsonProperty("uploadUrl") String uploadUrl, @JsonProperty("image") String image) {
    }
}
