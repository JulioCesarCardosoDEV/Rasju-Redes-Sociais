package com.rasju.backend.vagas.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.rasju.backend.vagas.domain.DetalheVaga;
import com.rasju.backend.vagas.domain.Vaga;
import com.rasju.backend.vagas.domain.VagaComDetalhe;
import com.rasju.backend.vagas.domain.VagasRepositorio;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VagasServiceTests {

    private static final Vaga VAGA = new Vaga("1", "Dev", "Empresa", null, null, null, "java");
    private static final DetalheVaga DETALHE =
            new DetalheVaga("Descrição", null, null, null, null, null, null, null);

    @Mock
    FonteDeVagas fonte;

    @Mock
    VagasRepositorio repositorio;

    @InjectMocks
    VagasService servico;

    @Test
    void buscaComOCriterioLimpoESalvaOEncontrado() {
        when(fonte.buscar("java", null)).thenReturn(List.of(VAGA));

        assertThat(servico.buscarESalvar("usuario", " java ", " ")).containsExactly(VAGA);
        verify(repositorio).salvar("usuario", List.of(VAGA));
    }

    @Test
    void falhaNaBuscaNaoSalvaNada() {
        when(fonte.buscar("java", null)).thenThrow(new VagaBuscaIndisponivelException("fora do ar"));

        assertThatThrownBy(() -> servico.buscarESalvar("usuario", "java", null))
                .isInstanceOf(VagaBuscaIndisponivelException.class);
        verifyNoInteractions(repositorio);
    }

    @Test
    void detalheGuardadoNaoConsultaAFonte() {
        when(repositorio.buscar("usuario", "1")).thenReturn(Optional.of(new VagaComDetalhe(VAGA, DETALHE)));

        assertThat(servico.detalhar("usuario", "1").detalhe()).isEqualTo(DETALHE);
        verifyNoInteractions(fonte);
    }

    @Test
    void detalheNovoVemDaFonteEEhGuardado() {
        when(repositorio.buscar("usuario", "1")).thenReturn(Optional.of(new VagaComDetalhe(VAGA, null)));
        when(fonte.buscarDetalhe("1")).thenReturn(DETALHE);

        assertThat(servico.detalhar("usuario", "1")).isEqualTo(new VagaComDetalhe(VAGA, DETALHE));
        verify(repositorio).salvarDetalhe("usuario", "1", DETALHE);
    }

    @Test
    void pedidosSimultaneosDaMesmaVagaConsultamAFonteUmaVez() throws Exception {
        CountDownLatch consultando = new CountDownLatch(1);
        CountDownLatch liberar = new CountDownLatch(1);
        when(repositorio.buscar("usuario", "1")).thenReturn(Optional.of(new VagaComDetalhe(VAGA, null)));
        when(fonte.buscarDetalhe("1")).thenAnswer(chamada -> {
            consultando.countDown();
            liberar.await(5, TimeUnit.SECONDS);
            return DETALHE;
        });

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<VagaComDetalhe> primeiro = executor.submit(() -> servico.detalhar("usuario", "1"));
            consultando.await(5, TimeUnit.SECONDS);
            Future<VagaComDetalhe> segundo = executor.submit(() -> servico.detalhar("usuario", "1"));
            Thread.sleep(200);
            liberar.countDown();

            assertThat(primeiro.get().detalhe()).isEqualTo(DETALHE);
            assertThat(segundo.get().detalhe()).isEqualTo(DETALHE);
        }
        verify(fonte).buscarDetalhe("1");
        verify(repositorio).salvarDetalhe("usuario", "1", DETALHE);
    }

    @Test
    void falhaNaFonteNaoImpedeUmaNovaTentativa() {
        when(repositorio.buscar("usuario", "1")).thenReturn(Optional.of(new VagaComDetalhe(VAGA, null)));
        when(fonte.buscarDetalhe("1"))
                .thenThrow(new VagaBuscaIndisponivelException("fora do ar"))
                .thenReturn(DETALHE);

        assertThatThrownBy(() -> servico.detalhar("usuario", "1"))
                .isInstanceOf(VagaBuscaIndisponivelException.class);
        assertThat(servico.detalhar("usuario", "1").detalhe()).isEqualTo(DETALHE);
    }

    @Test
    void vagaDesconhecidaNaoConsultaAFonte() {
        when(repositorio.buscar("usuario", "9")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.detalhar("usuario", "9"))
                .isInstanceOf(VagaNaoEncontradaException.class);
        verifyNoInteractions(fonte);
        verify(repositorio).buscar("usuario", "9");
        verifyNoMoreInteractions(repositorio);
    }
}
