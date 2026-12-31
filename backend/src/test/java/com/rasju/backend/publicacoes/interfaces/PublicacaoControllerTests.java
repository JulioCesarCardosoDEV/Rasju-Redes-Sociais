package com.rasju.backend.publicacoes.interfaces;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.rasju.backend.publicacoes.application.cadastro.PedidoCadastroPublicacao;
import com.rasju.backend.publicacoes.application.linkedin.PublicacaoNoLinkedinIndisponivelException;
import com.rasju.backend.publicacoes.application.cadastro.PublicacaoService;
import com.rasju.backend.publicacoes.domain.PublicacaoImagem;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class PublicacaoControllerTests {

    @Mock
    PublicacaoService publicacoes;

    private MockMvc mvc;

    @BeforeEach
    void montarController() {
        mvc = MockMvcBuilders.standaloneSetup(new PublicacaoController(publicacoes, "usuario")).build();
    }

    @Test
    void informaSePodePublicarNoLinkedin() throws Exception {
        when(publicacoes.publicarNoLinkedinDisponivel("usuario")).thenReturn(true);

        mvc.perform(get("/api/publicacoes/destinos"))
                .andExpect(jsonPath("$.publicarNoLinkedin").value(true));
    }

    @Test
    void cadastrarResponde201ComOIdERepassaAImagem() throws Exception {
        when(publicacoes.cadastrar(eq("usuario"), any())).thenReturn(Optional.of(7L));

        mvc.perform(multipart("/api/publicacoes")
                        .file(new MockMultipartFile("imagem", "foto.png", "image/png", new byte[] {1, 2}))
                        .param("tipo", "PROPRIA")
                        .param("assunto", "Olá"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/publicacoes/7"))
                .andExpect(jsonPath("$.id").value(7));

        ArgumentCaptor<PedidoCadastroPublicacao> pedido = ArgumentCaptor.forClass(PedidoCadastroPublicacao.class);
        verify(publicacoes).cadastrar(eq("usuario"), pedido.capture());
        assertThat(pedido.getValue().assunto()).isEqualTo("Olá");
        assertThat(pedido.getValue().imagem().tipo()).isEqualTo("image/png");
        assertThat(pedido.getValue().imagem().conteudo()).containsExactly(1, 2);
    }

    @Test
    void cadastrarSemContaResponde409() throws Exception {
        when(publicacoes.cadastrar(eq("usuario"), any())).thenReturn(Optional.empty());

        mvc.perform(multipart("/api/publicacoes").param("tipo", "PROPRIA").param("assunto", "Olá"))
                .andExpect(status().isConflict());
    }

    @Test
    void cadastrarComDadosInvalidosResponde400ComAMensagem() throws Exception {
        when(publicacoes.cadastrar(eq("usuario"), any())).thenThrow(new IllegalArgumentException("Informe o texto."));

        mvc.perform(multipart("/api/publicacoes").param("tipo", "PROPRIA").param("assunto", " "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Informe o texto."));
    }

    @Test
    void recusaDoLinkedinResponde409ComAMensagem() throws Exception {
        when(publicacoes.remover("usuario", 7)).thenThrow(new PublicacaoNoLinkedinIndisponivelException("Reconecte."));

        mvc.perform(delete("/api/publicacoes/7"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("Reconecte."));
    }

    @Test
    void atualizarResponde204Ou404() throws Exception {
        when(publicacoes.atualizar("usuario", 7, "Novo", null)).thenReturn(true);
        when(publicacoes.atualizar("usuario", 8, "Novo", null)).thenReturn(false);

        mvc.perform(put("/api/publicacoes/7").contentType(MediaType.APPLICATION_JSON).content("{\"assunto\":\"Novo\"}"))
                .andExpect(status().isNoContent());
        mvc.perform(put("/api/publicacoes/8").contentType(MediaType.APPLICATION_JSON).content("{\"assunto\":\"Novo\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void removerResponde204Ou404() throws Exception {
        when(publicacoes.remover("usuario", 7)).thenReturn(true);
        when(publicacoes.remover("usuario", 8)).thenReturn(false);

        mvc.perform(delete("/api/publicacoes/7")).andExpect(status().isNoContent());
        mvc.perform(delete("/api/publicacoes/8")).andExpect(status().isNotFound());
    }

    @Test
    void entregaAImagemOu404() throws Exception {
        when(publicacoes.buscarImagem("usuario", 7))
                .thenReturn(Optional.of(new PublicacaoImagem("image/webp", new byte[] {3})));
        when(publicacoes.buscarImagem("usuario", 8)).thenReturn(Optional.empty());

        mvc.perform(get("/api/publicacoes/7/imagem"))
                .andExpect(content().contentType("image/webp"))
                .andExpect(content().bytes(new byte[] {3}));
        mvc.perform(get("/api/publicacoes/8/imagem")).andExpect(status().isNotFound());
    }
}
