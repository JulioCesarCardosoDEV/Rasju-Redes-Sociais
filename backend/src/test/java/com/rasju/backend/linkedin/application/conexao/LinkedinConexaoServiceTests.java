package com.rasju.backend.linkedin.application.conexao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.rasju.backend.linkedin.domain.LinkedinConta;
import com.rasju.backend.linkedin.domain.LinkedinContaRepositorio;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkedinConexaoServiceTests {

    @Mock
    LinkedinCodigosDeLogin codigosDeLogin;

    @Mock
    LinkedinAutenticacao autenticacao;

    @Mock
    LinkedinContaRepositorio contas;

    @InjectMocks
    LinkedinConexaoService servico;

    @Test
    void gerarLinkDeAutorizacaoDevolveAUrlDeAutorizacaoComOStateGerado() {
        when(codigosDeLogin.gerar("usuario")).thenReturn("estado");
        when(autenticacao.urlDeAutorizacao("estado")).thenReturn("https://autorizar");

        assertThat(servico.gerarLinkDeAutorizacao("usuario")).isEqualTo("https://autorizar");
    }

    @Test
    void gerarLinkDeAutorizacaoExigeUsuario() {
        assertThatThrownBy(() -> servico.gerarLinkDeAutorizacao(" ")).isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(codigosDeLogin, autenticacao);
    }

    @Test
    void contaDesconectadaContaComoAusente() {
        LinkedinConta conta = conta();
        conta.desconectar();
        when(contas.buscarPorUsuario("usuario")).thenReturn(Optional.of(conta));

        assertThat(servico.buscarConta("usuario")).isEmpty();
    }

    @Test
    void desconectarRemoveOTokenESalva() {
        LinkedinConta conta = conta();
        when(contas.buscarPorUsuario("usuario")).thenReturn(Optional.of(conta));

        servico.desconectar("usuario");

        assertThat(conta.conectada()).isFalse();
        verify(contas).salvar(conta);
    }

    @Test
    void desconectarSemContaNaoSalvaNada() {
        when(contas.buscarPorUsuario("usuario")).thenReturn(Optional.empty());

        servico.desconectar("usuario");

        verify(contas, never()).salvar(any());
    }

    @Test
    void conectarContaAutorizadaCriaAContaNova() {
        prepararRetornoDoLinkedin();
        when(contas.buscarPorUsuario("usuario")).thenReturn(Optional.empty());

        servico.conectarContaAutorizada("codigo", "estado");

        ArgumentCaptor<LinkedinConta> salva = ArgumentCaptor.forClass(LinkedinConta.class);
        verify(contas).salvar(salva.capture());
        assertThat(salva.getValue().usuarioId()).isEqualTo("usuario");
        assertThat(salva.getValue().linkedinId()).isEqualTo("membro");
        assertThat(salva.getValue().tokenAcesso()).isEqualTo("token-novo");
    }

    @Test
    void conectarContaAutorizadaAtualizaAContaQueJaExiste() {
        prepararRetornoDoLinkedin();
        LinkedinConta existente = conta();
        existente.desconectar();
        when(contas.buscarPorUsuario("usuario")).thenReturn(Optional.of(existente));

        servico.conectarContaAutorizada("codigo", "estado");

        verify(contas).salvar(existente);
        assertThat(existente.tokenAcesso()).isEqualTo("token-novo");
        assertThat(existente.nome()).isEqualTo("Nome novo");
    }

    @Test
    void conectarContaAutorizadaSemCodigoNaoConsomeOState() {
        assertThatThrownBy(() -> servico.conectarContaAutorizada(null, "estado"))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(codigosDeLogin, autenticacao, contas);
    }

    @Test
    void conectarContaAutorizadaRecusaStateDesconhecido() {
        when(codigosDeLogin.consumir("falso")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.conectarContaAutorizada("codigo", "falso"))
                .isInstanceOf(IllegalStateException.class);
        verifyNoInteractions(autenticacao, contas);
    }

    private void prepararRetornoDoLinkedin() {
        when(codigosDeLogin.consumir("estado")).thenReturn(Optional.of("usuario"));
        when(autenticacao.trocarCodigoPorToken("codigo"))
                .thenReturn(new LinkedinAutenticacao.TokenLinkedin("token-novo", Instant.now().plusSeconds(3600)));
        when(autenticacao.buscarPerfil("token-novo"))
                .thenReturn(new LinkedinAutenticacao.PerfilMembro("membro", "Nome novo", "a@exemplo.com", null));
    }

    private LinkedinConta conta() {
        Instant agora = Instant.now();
        return LinkedinConta.conectar("usuario", "membro", "Ana", null, null, "token", agora.plusSeconds(60), agora);
    }
}
