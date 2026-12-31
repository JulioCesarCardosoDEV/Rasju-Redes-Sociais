package com.rasju.backend.vagas.interfaces;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.rasju.backend.vagas.application.VagaBuscaIndisponivelException;
import com.rasju.backend.vagas.application.VagaNaoEncontradaException;
import com.rasju.backend.vagas.application.VagasService;
import com.rasju.backend.vagas.domain.FiltroVagas;
import com.rasju.backend.vagas.domain.Vaga;
import com.rasju.backend.vagas.domain.VagaComDetalhe;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class VagaControllerTests {

    private static final Vaga VAGA = new Vaga("1", "Dev", "Empresa", null, null, null, "java");
    private static final String BUSCA = "{\"termo\":\"java\"}";

    @Mock
    VagasService vagas;

    private MockMvc mvc;

    @BeforeEach
    void montarController() {
        mvc = MockMvcBuilders.standaloneSetup(new VagaController(vagas, "usuario")).build();
    }

    @Test
    void listaEDetalhaAsVagas() throws Exception {
        when(vagas.listar("usuario", FiltroVagas.vazio())).thenReturn(List.of(VAGA));
        when(vagas.detalhar("usuario", "1")).thenReturn(new VagaComDetalhe(VAGA, null));

        mvc.perform(get("/api/vagas")).andExpect(jsonPath("$[0].jobId").value("1"));
        mvc.perform(get("/api/vagas/1")).andExpect(jsonPath("$.vaga.titulo").value("Dev"));
    }

    @Test
    void buscaDevolveAsVagasEncontradas() throws Exception {
        when(vagas.buscarESalvar("usuario", "java", null)).thenReturn(List.of(VAGA));

        mvc.perform(post("/api/vagas/busca").contentType(MediaType.APPLICATION_JSON).content(BUSCA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].jobId").value("1"));
    }

    @Test
    void termoInvalidoResponde400() throws Exception {
        when(vagas.buscarESalvar("usuario", "java", null))
                .thenThrow(new IllegalArgumentException("Informe o que procurar."));

        mvc.perform(post("/api/vagas/busca").contentType(MediaType.APPLICATION_JSON).content(BUSCA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Informe o que procurar."));
    }

    @Test
    void vagaDesconhecidaResponde404() throws Exception {
        when(vagas.detalhar("usuario", "9")).thenThrow(new VagaNaoEncontradaException("Vaga não encontrada."));

        mvc.perform(get("/api/vagas/9")).andExpect(status().isNotFound());
    }

    @Test
    void fonteForaDoArResponde503() throws Exception {
        when(vagas.buscarESalvar("usuario", "java", null))
                .thenThrow(new VagaBuscaIndisponivelException("A busca falhou."));

        mvc.perform(post("/api/vagas/busca").contentType(MediaType.APPLICATION_JSON).content(BUSCA))
                .andExpect(status().isServiceUnavailable());
    }
}
