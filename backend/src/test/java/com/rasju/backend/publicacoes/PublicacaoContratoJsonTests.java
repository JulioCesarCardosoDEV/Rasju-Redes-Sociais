package com.rasju.backend.publicacoes;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/** Garante o formato que a tela recebe na listagem. Usa o PostgreSQL do docker-compose. */
@SpringBootTest(properties = "linkedin.usuario-de-teste=teste-contrato-json")
@Transactional
class PublicacaoContratoJsonTests {

    @Autowired
    WebApplicationContext contexto;

    @Autowired
    JdbcTemplate jdbc;

    @Test
    void listaComOsMesmosCamposQueATelaEspera() throws Exception {
        UUID conta = UUID.randomUUID();
        jdbc.update("INSERT INTO linkedin_conta (id, usuario_id, linkedin_id, conectada_em) VALUES (?, ?, ?, now())",
                conta, "teste-contrato-json", "membro-" + conta);
        Long id = jdbc.queryForObject("""
                INSERT INTO linkedin_publicacao (conta_id, tipo, assunto, publicado_em_relativo, curtidas)
                VALUES (?, 'propria', 'Texto', 'há 1 ano', 3) RETURNING id""", Long.class, conta);

        MockMvcBuilders.webAppContextSetup(contexto).build()
                .perform(get("/api/publicacoes"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [{"id": %d, "rede": "LINKEDIN", "tipo": "PROPRIA", "assunto": "Texto",
                          "publicadoEmRelativo": "há 1 ano", "curtidas": 3, "comentarios": null,
                          "compartilhamentos": null, "impressoes": null, "temImagem": false, "url": null,
                          "origem": "LINKEDIN", "urnRede": null}]""".formatted(id), JsonCompareMode.STRICT));
    }
}
