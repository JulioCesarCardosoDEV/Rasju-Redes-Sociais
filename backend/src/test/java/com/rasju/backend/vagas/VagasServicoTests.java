package com.rasju.backend.vagas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.rasju.backend.vagas.application.FonteDeVagas;
import com.rasju.backend.vagas.application.VagaNaoEncontradaException;
import com.rasju.backend.vagas.application.VagasService;
import com.rasju.backend.vagas.domain.DetalheVaga;
import com.rasju.backend.vagas.domain.Vaga;
import com.rasju.backend.vagas.domain.VagaComDetalhe;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class VagasServicoTests {

    private static final String USUARIO = "usuario-vagas-teste";

    @Autowired
    VagasService vagas;

    @MockitoBean
    FonteDeVagas fonte;

    @Test
    void buscaSalvaAsVagasEEntregaAListagem() {
        Vaga vaga = new Vaga("900001", "Dev Fullstack Júnior", "Empresa Teste", "Curitiba, Brazil",
                LocalDate.of(2026, 12, 1), "https://www.linkedin.com/jobs/view/900001", "fullstack");
        when(fonte.buscar(anyString(), any())).thenReturn(List.of(vaga));

        List<Vaga> encontradas = vagas.buscarESalvar(USUARIO, " fullstack ", null);

        assertThat(encontradas).containsExactly(vaga);
        assertThat(vagas.listar(USUARIO)).containsExactly(vaga);
    }

    @Test
    void mesmaVagaEmDuasBuscasFicaGuardadaUmaVez() {
        Vaga vaga = new Vaga("900002", "Dev Java", "Empresa Teste", null, null, null, "java");
        when(fonte.buscar(anyString(), any())).thenReturn(List.of(vaga));

        vagas.buscarESalvar(USUARIO, "java", null);
        vagas.buscarESalvar(USUARIO, "java", "Brasil");

        assertThat(vagas.listar(USUARIO)).hasSize(1);
    }

    @Test
    void termoVazioNaoChamaABusca() {
        assertThatThrownBy(() -> vagas.buscarESalvar(USUARIO, "   ", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void detalheVemDaFonteNaPrimeiraVezESeGuardaParaAsSeguintes() {
        Vaga vaga = new Vaga("900003", "Dev Backend", "Empresa Teste", null, null, null, "backend");
        when(fonte.buscar(anyString(), any())).thenReturn(List.of(vaga));
        vagas.buscarESalvar(USUARIO, "backend", null);

        DetalheVaga detalhe = new DetalheVaga("Descrição", "Júnior", "Full-time", "Tecnologia", "10 applicants",
                null, "https://media.licdn.com/logo.png", "https://empresa.com");
        when(fonte.buscarDetalhe("900003")).thenReturn(detalhe);

        VagaComDetalhe primeira = vagas.detalhar(USUARIO, "900003");
        VagaComDetalhe segunda = vagas.detalhar(USUARIO, "900003");

        assertThat(primeira.detalhe()).isEqualTo(detalhe);
        assertThat(segunda.detalhe()).isEqualTo(detalhe);
        verify(fonte, times(1)).buscarDetalhe("900003");
    }

    @Test
    void vagaDesconhecidaNaoConsultaAFonte() {
        assertThatThrownBy(() -> vagas.detalhar(USUARIO, "inexistente"))
                .isInstanceOf(VagaNaoEncontradaException.class);
    }
}
