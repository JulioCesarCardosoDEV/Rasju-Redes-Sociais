package com.rasju.backend.linkedin.infrastructure.perfil;

import com.rasju.backend.linkedin.application.perfil.LinkedinPerfilDadosConsulta;
import com.rasju.backend.linkedin.application.perfil.LinkedinPerfilDadosImportados;
import com.rasju.backend.linkedin.application.perfil.LinkedinPerfilDadosImportados.Certificacao;
import com.rasju.backend.linkedin.application.perfil.LinkedinPerfilDadosImportados.Experiencia;
import com.rasju.backend.linkedin.application.perfil.LinkedinPerfilDadosImportados.Formacao;
import com.rasju.backend.linkedin.application.perfil.LinkedinPerfilDadosImportados.Idioma;
import com.rasju.backend.linkedin.application.perfil.LinkedinPerfilDadosImportados.Projeto;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Lê as tabelas linkedin_* com SQL direto. São só leituras, então não há entidades JPA para elas.
 * Cada lista tem a ordem que faz sentido para a tela: o mais recente primeiro.
 */
@Repository
public class LinkedinPerfilDadosConsultaJdbc implements LinkedinPerfilDadosConsulta {

    private final JdbcTemplate jdbc;

    public LinkedinPerfilDadosConsultaJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<LinkedinPerfilDadosImportados> ler(UUID contaId) {
        // LEFT JOIN de título e local: a tabela de perfil pode não ter linha para a conta
        List<String[]> perfil = jdbc.query(
                "SELECT titulo, local FROM linkedin_perfil WHERE conta_id = ?",
                (rs, n) -> new String[] {rs.getString("titulo"), rs.getString("local")},
                contaId);
        String titulo = perfil.isEmpty() ? null : perfil.get(0)[0];
        String local = perfil.isEmpty() ? null : perfil.get(0)[1];

        return Optional.of(new LinkedinPerfilDadosImportados(
                titulo,
                local,
                jdbc.query("""
                        SELECT cargo, empresa, local, modalidade, inicio, fim, atual
                        FROM linkedin_experiencia WHERE conta_id = ?
                        ORDER BY atual DESC, inicio DESC NULLS LAST""",
                        (rs, n) -> experiencia(rs), contaId),
                jdbc.query("""
                        SELECT instituicao, curso, grau, inicio, fim
                        FROM linkedin_formacao WHERE conta_id = ?
                        ORDER BY inicio DESC NULLS LAST""",
                        (rs, n) -> formacao(rs), contaId),
                jdbc.query("""
                        SELECT nome, emissor, emitida_em, url
                        FROM linkedin_certificacao WHERE conta_id = ?
                        ORDER BY emitida_em DESC NULLS LAST""",
                        (rs, n) -> certificacao(rs), contaId),
                jdbc.queryForList(
                        "SELECT nome FROM linkedin_habilidade WHERE conta_id = ? ORDER BY nome",
                        String.class, contaId),
                jdbc.query(
                        "SELECT idioma, nivel FROM linkedin_idioma WHERE conta_id = ? ORDER BY idioma",
                        (rs, n) -> new Idioma(rs.getString("idioma"), rs.getString("nivel")), contaId),
                jdbc.query("""
                        SELECT nome, descricao, inicio, fim
                        FROM linkedin_projeto WHERE conta_id = ?
                        ORDER BY inicio DESC NULLS LAST""",
                        (rs, n) -> projeto(rs), contaId)));
    }

    @Override
    public boolean temFoto(UUID contaId) {
        return Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM linkedin_foto WHERE conta_id = ?)", Boolean.class, contaId));
    }

    @Override
    public Optional<LinkedinFotoPerfil> lerFoto(UUID contaId) {
        return jdbc.query(
                "SELECT tipo, conteudo FROM linkedin_foto WHERE conta_id = ?",
                (rs, n) -> new LinkedinFotoPerfil(rs.getString("tipo"), rs.getBytes("conteudo")),
                contaId).stream().findFirst();
    }

    private static Experiencia experiencia(ResultSet rs) throws SQLException {
        return new Experiencia(
                rs.getString("cargo"),
                rs.getString("empresa"),
                rs.getString("local"),
                rs.getString("modalidade"),
                rs.getObject("inicio", LocalDate.class),
                rs.getObject("fim", LocalDate.class),
                rs.getBoolean("atual"));
    }

    private static Formacao formacao(ResultSet rs) throws SQLException {
        return new Formacao(
                rs.getString("instituicao"),
                rs.getString("curso"),
                rs.getString("grau"),
                rs.getObject("inicio", LocalDate.class),
                rs.getObject("fim", LocalDate.class));
    }

    private static Certificacao certificacao(ResultSet rs) throws SQLException {
        return new Certificacao(
                rs.getString("nome"),
                rs.getString("emissor"),
                rs.getObject("emitida_em", LocalDate.class),
                rs.getString("url"));
    }

    private static Projeto projeto(ResultSet rs) throws SQLException {
        return new Projeto(
                rs.getString("nome"),
                rs.getString("descricao"),
                rs.getObject("inicio", LocalDate.class),
                rs.getObject("fim", LocalDate.class));
    }
}
