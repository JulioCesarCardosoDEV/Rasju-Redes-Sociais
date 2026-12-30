package com.rasju.backend.vagas.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.rasju.backend.vagas.application.VagaBuscaIndisponivelException;
import com.rasju.backend.vagas.domain.DetalheVaga;
import com.rasju.backend.vagas.domain.Vaga;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

class MonidFonteDeVagasTests {

    private static final String RESPOSTA = """
            {"status":"COMPLETED","outcome":"SUCCEEDED","output":{"jobs":[
              {"job_id":"4300001","title":"Dev Java Júnior","company":"Empresa A","location":"São Paulo, Brazil",
               "posted_at":"2026-11-30","link":"https://www.linkedin.com/jobs/view/4300001"},
              {"job_id":"4300002","title":"Dev Backend","company":"Empresa B","location":null,
               "posted_at":null,"link":null},
              {"title":"Sem id","company":"Empresa C"}
            ]}}""";


    private static final String RESPOSTA_DETALHE = """
            {"status":"COMPLETED","output":{"job":{"job_id":"4507060227","title":"Dev","company":"Stone",
              "description":"Sobre a vaga","seniority":"Not Applicable","employment_type":"Full-time",
              "industries":"Technology","applicants":"169 applicants","salary":null,
              "company_url":"https://br.linkedin.com/company/stone-co","company_logo":"https://media.licdn.com/logo.png"}}}""";

    @Test
    void lerVagasConverteOsCamposDaMonid() throws Exception {
        List<Vaga> vagas = MonidFonteDeVagas.lerVagas(new ObjectMapper().readTree(RESPOSTA), "java");

        assertThat(vagas).hasSize(2);
        assertThat(vagas.get(0)).isEqualTo(new Vaga("4300001", "Dev Java Júnior", "Empresa A", "São Paulo, Brazil",
                LocalDate.of(2026, 11, 30), "https://www.linkedin.com/jobs/view/4300001", "java"));
    }

    @Test
    void lerVagasAceitaCamposNulos() throws Exception {
        List<Vaga> vagas = MonidFonteDeVagas.lerVagas(new ObjectMapper().readTree(RESPOSTA), "backend");

        assertThat(vagas.get(1)).isEqualTo(new Vaga("4300002", "Dev Backend", "Empresa B", null, null, null, "backend"));
    }

    @Test
    void lerVagasRecusaRespostaQueNaoFoiConcluida() throws Exception {
        var resposta = new ObjectMapper().readTree("{\"status\":\"FAILED\",\"output\":null}");

        assertThatThrownBy(() -> MonidFonteDeVagas.lerVagas(resposta, "java"))
                .isInstanceOf(VagaBuscaIndisponivelException.class);
    }

    @Test
    void semChaveNaoChamaAMonid() {
        assertThatThrownBy(() -> new MonidFonteDeVagas("", 0.001).buscar("java", null))
                .isInstanceOf(VagaBuscaIndisponivelException.class)
                .hasMessageContaining("chave");
    }

    @Test
    void chamaAMonidComAChaveEOsParametros() {
        MonidFonteDeVagas cliente = new MonidFonteDeVagas("chave", 0.001);
        MockRestServiceServer monid = simularAMonid(cliente);
        monid.expect(requestTo("https://api.monid.ai/v1/run"))
                .andExpect(header("Authorization", "Bearer chave"))
                .andExpect(jsonPath("$.input.queryParams.q").value("java"))
                .andRespond(withSuccess("{\"status\":\"COMPLETED\",\"output\":{}}", MediaType.APPLICATION_JSON));

        cliente.buscar("java", null);

        monid.verify();
    }

    @Test
    void erroHttpViraBuscaIndisponivel() {
        MonidFonteDeVagas cliente = new MonidFonteDeVagas("chave", 0.001);
        simularAMonid(cliente).expect(requestTo("https://api.monid.ai/v1/run"))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThatThrownBy(() -> cliente.buscar("java", null))
                .isInstanceOf(VagaBuscaIndisponivelException.class);
    }

    @Test
    void lerDetalheConverteOsCamposDaMonid() throws Exception {
        DetalheVaga detalhe = MonidFonteDeVagas.lerDetalhe(new ObjectMapper().readTree(RESPOSTA_DETALHE));

        assertThat(detalhe).isEqualTo(new DetalheVaga(
                "Sobre a vaga", "Not Applicable", "Full-time", "Technology", "169 applicants", null,
                "https://media.licdn.com/logo.png", "https://br.linkedin.com/company/stone-co"));
    }

    @Test
    void lerDetalheRecusaRespostaQueNaoFoiConcluida() throws Exception {
        var resposta = new ObjectMapper().readTree("{\"status\":\"FAILED\"}");

        assertThatThrownBy(() -> MonidFonteDeVagas.lerDetalhe(resposta))
                .isInstanceOf(VagaBuscaIndisponivelException.class);
    }

    @Test
    void semChaveNaoBuscaODetalhe() {
        assertThatThrownBy(() -> new MonidFonteDeVagas("", 0.001).buscarDetalhe("1"))
                .isInstanceOf(VagaBuscaIndisponivelException.class)
                .hasMessageContaining("chave");
    }

    @Test
    void buscaODetalheComAChaveEOId() {
        MonidFonteDeVagas cliente = new MonidFonteDeVagas("chave", 0.001);
        MockRestServiceServer monid = simularAMonid(cliente);
        monid.expect(requestTo("https://api.monid.ai/v1/run"))
                .andExpect(header("Authorization", "Bearer chave"))
                .andExpect(jsonPath("$.input.queryParams.job_id").value("1"))
                .andRespond(withSuccess("{\"status\":\"COMPLETED\",\"output\":{}}", MediaType.APPLICATION_JSON));

        cliente.buscarDetalhe("1");

        monid.verify();
    }

    @Test
    void erroHttpNoDetalheViraBuscaIndisponivel() {
        MonidFonteDeVagas cliente = new MonidFonteDeVagas("chave", 0.001);
        simularAMonid(cliente).expect(requestTo("https://api.monid.ai/v1/run"))
                .andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        assertThatThrownBy(() -> cliente.buscarDetalhe("1"))
                .isInstanceOf(VagaBuscaIndisponivelException.class);
    }

    private static MockRestServiceServer simularAMonid(MonidFonteDeVagas cliente) {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://api.monid.ai");
        MockRestServiceServer monid = MockRestServiceServer.bindTo(builder).build();
        ReflectionTestUtils.setField(cliente, "restClient", builder.build());
        return monid;
    }
}
