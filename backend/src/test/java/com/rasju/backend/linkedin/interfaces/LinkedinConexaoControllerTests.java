package com.rasju.backend.linkedin.interfaces;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.rasju.backend.linkedin.application.conexao.LinkedinConexaoService;
import com.rasju.backend.linkedin.application.perfil.LinkedinPerfilDadosConsulta.LinkedinFotoPerfil;
import com.rasju.backend.linkedin.application.perfil.LinkedinPerfilDadosService;
import com.rasju.backend.linkedin.domain.LinkedinConta;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class LinkedinConexaoControllerTests {

    @Mock
    LinkedinConexaoService conexao;

    @Mock
    LinkedinPerfilDadosService perfil;

    private MockMvc mvc;

    @BeforeEach
    void montarController() {
        mvc = MockMvcBuilders.standaloneSetup(
                new LinkedinConexaoController(conexao, perfil, "usuario", "https://front/config")).build();
    }

    @Test
    void conectarRedirecionaParaOLinkedin() throws Exception {
        when(conexao.gerarLinkDeAutorizacao("usuario")).thenReturn("https://autorizar");

        mvc.perform(get("/linkedin/conectar"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("https://autorizar"));
    }

    @Test
    void contaConectadaVemSemOTokenEComAFotoDoLogin() throws Exception {
        LinkedinConta conta = conta();
        when(conexao.buscarConta("usuario")).thenReturn(Optional.of(conta));
        when(perfil.temFoto(conta.id())).thenReturn(false);

        mvc.perform(get("/linkedin/conta"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Ana"))
                .andExpect(jsonPath("$.urlFoto").value("https://foto-login"))
                .andExpect(jsonPath("$.tokenAcesso").doesNotExist());
    }

    @Test
    void contaPrefereAFotoGuardada() throws Exception {
        LinkedinConta conta = conta();
        when(conexao.buscarConta("usuario")).thenReturn(Optional.of(conta));
        when(perfil.temFoto(conta.id())).thenReturn(true);

        mvc.perform(get("/linkedin/conta")).andExpect(jsonPath("$.urlFoto").value("/linkedin/foto"));
    }

    @Test
    void semContaResponde404() throws Exception {
        when(conexao.buscarConta("usuario")).thenReturn(Optional.empty());
        when(perfil.buscar("usuario")).thenReturn(Optional.empty());
        when(perfil.buscarFoto("usuario")).thenReturn(Optional.empty());

        mvc.perform(get("/linkedin/conta")).andExpect(status().isNotFound());
        mvc.perform(get("/linkedin/perfil")).andExpect(status().isNotFound());
        mvc.perform(get("/linkedin/foto")).andExpect(status().isNotFound());
    }

    @Test
    void entregaAFotoComOTipoDela() throws Exception {
        when(perfil.buscarFoto("usuario")).thenReturn(Optional.of(new LinkedinFotoPerfil("image/png", new byte[] {1, 2})));

        mvc.perform(get("/linkedin/foto"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(new byte[] {1, 2}));
    }

    @Test
    void desconectarResponde204() throws Exception {
        mvc.perform(delete("/linkedin/conta")).andExpect(status().isNoContent());

        verify(conexao).desconectar("usuario");
    }

    @Test
    void callbackComSucessoVoltaParaATela() throws Exception {
        mvc.perform(get("/linkedin/callback").param("code", "c").param("state", "s"))
                .andExpect(redirectedUrl("https://front/config?linkedin=conectado"));

        verify(conexao).conectarContaAutorizada("c", "s");
    }

    @Test
    void callbackComFalhaVoltaComErro() throws Exception {
        doThrow(new IllegalStateException("state inválido")).when(conexao).conectarContaAutorizada(null, null);

        mvc.perform(get("/linkedin/callback"))
                .andExpect(redirectedUrl("https://front/config?linkedin=erro"));
    }

    private LinkedinConta conta() {
        Instant agora = Instant.now();
        return LinkedinConta.conectar("usuario", "membro", "Ana", null, "https://foto-login",
                "token", agora.plusSeconds(60), agora);
    }
}
