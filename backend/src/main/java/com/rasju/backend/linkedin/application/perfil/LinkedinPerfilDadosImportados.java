package com.rasju.backend.linkedin.application.perfil;

import java.time.LocalDate;
import java.util.List;

/** Resumo do perfil do LinkedIn para a tela de perfil: os dados importados, já organizados por tipo. */
public record LinkedinPerfilDadosImportados(
        String titulo,
        String local,
        List<Experiencia> experiencias,
        List<Formacao> formacoes,
        List<Certificacao> certificacoes,
        List<String> habilidades,
        List<Idioma> idiomas,
        List<Projeto> projetos) {

    public record Experiencia(String cargo, String empresa, String local, String modalidade,
                              LocalDate inicio, LocalDate fim, boolean atual) {
    }

    public record Formacao(String instituicao, String curso, String grau, LocalDate inicio, LocalDate fim) {
    }

    public record Certificacao(String nome, String emissor, LocalDate emitidaEm, String url) {
    }

    public record Idioma(String idioma, String nivel) {
    }

    public record Projeto(String nome, String descricao, LocalDate inicio, LocalDate fim) {
    }
}
