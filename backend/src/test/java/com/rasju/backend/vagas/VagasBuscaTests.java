package com.rasju.backend.vagas;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.rasju.backend.vagas.domain.DetalheVaga;
import com.rasju.backend.vagas.domain.Empresa;
import com.rasju.backend.vagas.domain.FiltroVagas;
import com.rasju.backend.vagas.domain.FiltroVagas.Ordem;
import com.rasju.backend.vagas.domain.Vaga;
import com.rasju.backend.vagas.domain.VagasRepositorio;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/** Usa o PostgreSQL do docker-compose. O @Transactional desfaz tudo no fim de cada teste. */
@SpringBootTest
@Transactional
class VagasBuscaTests {

    @Autowired
    VagasRepositorio repositorio;

    private final String usuario = "teste-" + UUID.randomUUID();

    @BeforeEach
    void criarVagas() {
        repositorio.salvar(usuario, List.of(
                new Vaga("1", "Desenvolvedor Java Júnior", "Inter", "Belo Horizonte", LocalDate.of(2026, 1, 1), null, "java"),
                new Vaga("2", "Engenheiro de Software", "Stone", "Brasil", LocalDate.of(2026, 2, 1), null, "backend")));
    }

    @Test
    void achaPorTituloEmpresaOuLocal() {
        assertThat(ids(new FiltroVagas("junior", null, null, null, null))).containsExactly("1");
        assertThat(ids(new FiltroVagas("ston", null, null, null, null))).containsExactly("2");
        assertThat(ids(new FiltroVagas("belo desenv", null, null, null, null))).containsExactly("1");
    }

    @Test
    void achaPelaDescricaoQuandoOsDetalhesJaForamGuardados() {
        repositorio.salvarDetalhe(usuario, "2",
                new DetalheVaga("Experiência com Kotlin", null, null, null, null, null, null, null));

        assertThat(ids(new FiltroVagas("kotlin", null, null, null, null))).containsExactly("2");
        assertThat(ids(new FiltroVagas("kotlin stone", null, null, null, null))).containsExactly("2");
    }

    @Test
    void filtraEOrdena() {
        assertThat(ids(new FiltroVagas(null, "Inter", null, null, null))).containsExactly("1");
        assertThat(ids(new FiltroVagas(null, null, "Brasil", "backend", null))).containsExactly("2");
        assertThat(ids(FiltroVagas.vazio())).containsExactly("2", "1");
        assertThat(ids(new FiltroVagas(null, null, null, null, Ordem.ANTIGAS))).containsExactly("1", "2");
    }

    @Test
    void logoDeUmaVagaAbertaValeParaAsOutrasDaEmpresa() {
        repositorio.salvar(usuario, List.of(new Vaga("3", "Analista", "Inter", null, null, null, "java")));
        repositorio.salvarDetalhe(usuario, "1",
                new DetalheVaga(null, null, null, null, null, null, "https://exemplo.com/logo.png", null));

        assertThat(repositorio.listar(usuario, new FiltroVagas(null, "Inter", null, null, null)))
                .extracting(Vaga::urlLogo)
                .containsExactly("https://exemplo.com/logo.png", "https://exemplo.com/logo.png");
    }

    @Test
    void agrupaAsVagasPorEmpresa() {
        repositorio.salvar(usuario, List.of(new Vaga("3", "Analista", "Inter", null, null, null, "java")));

        assertThat(repositorio.listarEmpresas(usuario))
                .extracting(Empresa::nome, Empresa::vagas)
                .containsExactly(tuple("Inter", 2), tuple("Stone", 1));
    }

    private List<String> ids(FiltroVagas filtro) {
        return repositorio.listar(usuario, filtro).stream().map(Vaga::jobId).toList();
    }
}
