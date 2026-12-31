package com.rasju.backend.publicacoes.application.cadastro;

import com.rasju.backend.publicacoes.application.linkedin.PublicacaoNoLinkedinIndisponivelException;
import com.rasju.backend.publicacoes.application.linkedin.PublicadorLinkedin;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.rasju.backend.publicacoes.application.cadastro.PedidoCadastroPublicacao.Destino;
import com.rasju.backend.publicacoes.application.linkedin.PublicadorLinkedin.PublicacaoCriadaNoLinkedin;
import com.rasju.backend.publicacoes.domain.Publicacao;
import com.rasju.backend.publicacoes.domain.Publicacao.Origem;
import com.rasju.backend.publicacoes.domain.Publicacao.Rede;
import com.rasju.backend.publicacoes.domain.Publicacao.Tipo;
import com.rasju.backend.publicacoes.domain.PublicacaoParaSalvarNoSistema;
import com.rasju.backend.publicacoes.domain.PublicacaoRepositorio;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PublicacaoServiceTests {

    @Mock
    PublicacaoRepositorio repositorio;

    @Mock
    PublicacaoConsulta consulta;

    @Mock
    PublicadorLinkedin publicador;

    @InjectMocks
    PublicacaoService servico;

    @Test
    void semDestinoGravaSoNoSistema() {
        when(repositorio.criar(anyString(), any())).thenReturn(Optional.of(1L));

        assertThat(servico.cadastrar("usuario", pedido(null))).contains(1L);

        ArgumentCaptor<PublicacaoParaSalvarNoSistema> salva =
                ArgumentCaptor.forClass(PublicacaoParaSalvarNoSistema.class);
        verify(repositorio).criar(anyString(), salva.capture());
        assertThat(salva.getValue().origem()).isEqualTo(Origem.SISTEMA);
        verifyNoInteractions(publicador);
    }

    @Test
    void publicaNoLinkedinAntesDeGravar() {
        when(publicador.disponivel("usuario")).thenReturn(true);
        when(publicador.publicar("usuario", "Olá", null))
                .thenReturn(new PublicacaoCriadaNoLinkedin("urn:li:share:1", "https://link"));
        when(repositorio.criar(anyString(), any())).thenReturn(Optional.of(1L));

        servico.cadastrar("usuario", pedido(Destino.PUBLICAR_NO_LINKEDIN));

        ArgumentCaptor<PublicacaoParaSalvarNoSistema> salva =
                ArgumentCaptor.forClass(PublicacaoParaSalvarNoSistema.class);
        InOrder ordem = inOrder(publicador, repositorio);
        ordem.verify(publicador).publicar("usuario", "Olá", null);
        ordem.verify(repositorio).criar(anyString(), salva.capture());
        assertThat(salva.getValue().urn()).isEqualTo("urn:li:share:1");
        assertThat(salva.getValue().url()).isEqualTo("https://link");
    }

    @Test
    void falhaAoPublicarNaoGravaNada() {
        when(publicador.disponivel("usuario")).thenReturn(true);
        when(publicador.publicar("usuario", "Olá", null))
                .thenThrow(new PublicacaoNoLinkedinIndisponivelException("recusada"));

        assertThatThrownBy(() -> servico.cadastrar("usuario", pedido(Destino.PUBLICAR_NO_LINKEDIN)))
                .isInstanceOf(PublicacaoNoLinkedinIndisponivelException.class);
        verifyNoInteractions(repositorio);
    }

    @Test
    void publicadorIndisponivelNaoPublicaNemGrava() {
        when(publicador.disponivel("usuario")).thenReturn(false);

        assertThatThrownBy(() -> servico.cadastrar("usuario", pedido(Destino.PUBLICAR_NO_LINKEDIN)))
                .isInstanceOf(PublicacaoNoLinkedinIndisponivelException.class);
        verify(publicador, never()).publicar(anyString(), anyString(), any());
        verifyNoInteractions(repositorio);
    }

    @Test
    void removePrimeiroDoLinkedinQuandoHaVinculo() {
        when(repositorio.buscar("usuario", 1)).thenReturn(Optional.of(publicacao("urn:li:share:1")));
        when(repositorio.remover("usuario", 1)).thenReturn(true);

        assertThat(servico.remover("usuario", 1)).isTrue();

        InOrder ordem = inOrder(publicador, repositorio);
        ordem.verify(publicador).remover("usuario", "urn:li:share:1");
        ordem.verify(repositorio).remover("usuario", 1);
    }

    @Test
    void recusaDoLinkedinNaoApagaDoSistema() {
        when(repositorio.buscar("usuario", 1)).thenReturn(Optional.of(publicacao("urn:li:share:1")));
        doThrow(new PublicacaoNoLinkedinIndisponivelException("recusada"))
                .when(publicador).remover("usuario", "urn:li:share:1");

        assertThatThrownBy(() -> servico.remover("usuario", 1))
                .isInstanceOf(PublicacaoNoLinkedinIndisponivelException.class);
        verify(repositorio, never()).remover(anyString(), anyLong());
    }

    @Test
    void semVinculoRemoveSoDoSistema() {
        when(repositorio.buscar("usuario", 1)).thenReturn(Optional.of(publicacao(null)));
        when(repositorio.remover("usuario", 1)).thenReturn(true);

        assertThat(servico.remover("usuario", 1)).isTrue();
        verifyNoInteractions(publicador);
    }

    @Test
    void removerPublicacaoInexistenteDevolveFalso() {
        when(repositorio.buscar("usuario", 1)).thenReturn(Optional.empty());

        assertThat(servico.remover("usuario", 1)).isFalse();
        verify(repositorio, never()).remover(anyString(), anyLong());
        verifyNoInteractions(publicador);
    }

    @Test
    void atualizarGravaTextoELinkLimpos() {
        when(repositorio.atualizar("usuario", 1, "Olá", null)).thenReturn(true);

        assertThat(servico.atualizar("usuario", 1, " Olá ", " ")).isTrue();
    }

    @Test
    void atualizarComDadosInvalidosNaoGrava() {
        assertThatThrownBy(() -> servico.atualizar("usuario", 1, " ", null))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(repositorio);
    }

    private PedidoCadastroPublicacao pedido(Destino destino) {
        return new PedidoCadastroPublicacao(Tipo.PROPRIA, "Olá", null, null, destino);
    }

    private Publicacao publicacao(String urn) {
        return new Publicacao(1, Rede.LINKEDIN, Tipo.PROPRIA, "Olá", null, null, null, null,
                false, null, Origem.SISTEMA, urn);
    }
}
