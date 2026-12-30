package com.rasju.backend.vagas.infrastructure;

import com.rasju.backend.vagas.application.FonteDeVagas;
import com.rasju.backend.vagas.application.VagaBuscaIndisponivelException;
import com.rasju.backend.vagas.domain.DetalheVaga;
import com.rasju.backend.vagas.domain.Vaga;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.JsonNode;

/**
 * Busca vagas e detalhes pela API Monid, usando os endpoints de LinkedIn Jobs da Litescrape.
 * A busca devolve até 10 vagas, o detalhe custa uma chamada por vaga, e a chave fica só no servidor.
 */
@Component
public class MonidFonteDeVagas implements FonteDeVagas {

    private static final String URL_BASE = "https://api.monid.ai";

    private final RestClient restClient;
    private final String chave;
    private final double custoMaximoUsd;

    public MonidFonteDeVagas(@Value("${monid.api-key:}") String chave,
                             @Value("${monid.custo-maximo-usd}") double custoMaximoUsd) {
        this.chave = chave;
        this.custoMaximoUsd = custoMaximoUsd;
        this.restClient = RestClient.builder().baseUrl(URL_BASE).build();
    }

    @Override
    public List<Vaga> buscar(String termo, String localizacao) {
        Map<String, Object> parametros = new LinkedHashMap<>();
        parametros.put("q", termo);
        if (localizacao != null) {
            parametros.put("location", localizacao);
        }
        parametros.put("remote", "all");

        JsonNode resposta = chamar("/linkedin/jobs", parametros, "vagas",
                "A busca de vagas falhou na Monid. Tente de novo.");
        return lerVagas(resposta, termo);
    }

    @Override
    public DetalheVaga buscarDetalhe(String jobId) {
        JsonNode resposta = chamar("/linkedin/job", Map.of("job_id", jobId), "vagas-detalhe",
                "A busca dos detalhes da vaga falhou na Monid. Tente de novo.");
        return lerDetalhe(resposta);
    }

    private JsonNode chamar(String endpoint, Map<String, ?> parametros, String marcador, String mensagemDeFalha) {
        if (chave == null || chave.isBlank()) {
            throw new VagaBuscaIndisponivelException("A chave da Monid não está configurada no backend/.env.");
        }

        Map<String, Object> corpo = Map.of(
                "provider", "litescrape",
                "endpoint", endpoint,
                "input", Map.of("queryParams", parametros),
                "maxCost", custoMaximoUsd,
                "tag", marcador);

        try {
            return restClient.post()
                    .uri("/v1/run")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + chave)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(corpo)
                    .retrieve()
                    .body(JsonNode.class);
        } catch (RestClientException falha) {
            throw new VagaBuscaIndisponivelException(mensagemDeFalha, falha);
        }
    }

    /** Converte a resposta da Monid em vagas. Pública e estática para ser testada sem rede. */
    public static List<Vaga> lerVagas(JsonNode resposta, String termo) {
        if (!concluida(resposta)) {
            throw new VagaBuscaIndisponivelException("A Monid não concluiu a busca de vagas.");
        }

        List<Vaga> vagas = new ArrayList<>();
        for (JsonNode job : resposta.path("output").path("jobs")) {
            String jobId = texto(job, "job_id");
            if (jobId == null) {
                continue;
            }
            vagas.add(new Vaga(
                    jobId,
                    texto(job, "title"),
                    texto(job, "company"),
                    texto(job, "location"),
                    data(texto(job, "posted_at")),
                    texto(job, "link"),
                    termo));
        }
        return vagas;
    }

    /** Converte a resposta da Monid no detalhe da vaga. Pública e estática para ser testada sem rede. */
    public static DetalheVaga lerDetalhe(JsonNode resposta) {
        if (!concluida(resposta)) {
            throw new VagaBuscaIndisponivelException("A Monid não concluiu a busca dos detalhes da vaga.");
        }
        JsonNode job = resposta.path("output").path("job");
        return new DetalheVaga(
                texto(job, "description"),
                texto(job, "seniority"),
                texto(job, "employment_type"),
                texto(job, "industries"),
                texto(job, "applicants"),
                texto(job, "salary"),
                texto(job, "company_logo"),
                texto(job, "company_url"));
    }

    private static boolean concluida(JsonNode resposta) {
        return resposta != null && "COMPLETED".equals(resposta.path("status").asText());
    }

    /** Valores simples viram texto. Objetos e listas viram o JSON como texto, para não perder a informação. */
    private static String texto(JsonNode no, String campo) {
        JsonNode valor = no.path(campo);
        if (valor.isNull() || valor.isMissingNode()) {
            return null;
        }
        return valor.isValueNode() ? valor.asText() : valor.toString();
    }

    private static LocalDate data(String valor) {
        if (valor == null || valor.length() < 10) {
            return null;
        }
        try {
            return LocalDate.parse(valor.substring(0, 10));
        } catch (DateTimeParseException formatoDesconhecido) {
            return null;
        }
    }
}
