package com.rasju.backend.vagas.infrastructure;

import com.rasju.backend.compartilhado.infrastructure.TermosDeBusca;
import com.rasju.backend.vagas.domain.DetalheVaga;
import com.rasju.backend.vagas.domain.Empresa;
import com.rasju.backend.vagas.domain.FiltroVagas;
import com.rasju.backend.vagas.domain.FiltroVagas.Ordem;
import com.rasju.backend.vagas.domain.Vaga;
import com.rasju.backend.vagas.domain.VagaComDetalhe;
import com.rasju.backend.vagas.domain.VagasRepositorio;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VagasRepositorioJdbc implements VagasRepositorio {

    private static final String COLUNAS_VAGA =
            "v.job_id, v.titulo, v.empresa, v.localizacao, v.publicada_em, v.link, v.termo_busca, "
                    // O logo de uma vaga aberta vale para as outras vagas da mesma empresa
                    + "(SELECT dl.url_logo FROM linkedin_vaga o JOIN linkedin_vaga_detalhe dl ON dl.vaga_id = o.id "
                    + "WHERE o.usuario_id = v.usuario_id AND o.empresa = v.empresa AND dl.url_logo IS NOT NULL "
                    + "ORDER BY dl.buscado_em DESC LIMIT 1) AS logo_empresa";

    private static final String COLUNAS_DETALHE =
            "d.descricao, d.senioridade, d.tipo_contrato, d.setores, d.candidaturas, d.salario, "
                    + "d.url_logo, d.url_empresa, d.buscado_em";

    private final JdbcTemplate jdbc;

    public VagasRepositorioJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void salvar(String usuarioId, List<Vaga> vagas) {
        for (Vaga vaga : vagas) {
            jdbc.update("""
                    INSERT INTO linkedin_vaga (usuario_id, job_id, titulo, empresa, localizacao, publicada_em, link, termo_busca)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    ON CONFLICT (usuario_id, job_id) DO NOTHING""",
                    usuarioId, vaga.jobId(), vaga.titulo(), vaga.empresa(), vaga.localizacao(),
                    vaga.publicadaEm() == null ? null : Date.valueOf(vaga.publicadaEm()),
                    vaga.link(), vaga.termoBusca());
        }
    }

    @Override
    public List<Vaga> listar(String usuarioId, FiltroVagas filtro) {
        StringBuilder sql = new StringBuilder("SELECT ").append(COLUNAS_VAGA)
                .append(" FROM linkedin_vaga v WHERE v.usuario_id = ?");
        List<Object> parametros = new ArrayList<>();
        parametros.add(usuarioId);

        // Cada palavra pode estar na vaga ou nos detalhes; o UNION deixa cada tabela usar o seu índice
        for (String termo : TermosDeBusca.de(filtro.busca())) {
            sql.append(' ').append("""
                     AND v.id IN (
                        SELECT id FROM linkedin_vaga
                        WHERE busca @@ (to_tsquery('rasju_pt', ?) || to_tsquery('rasju_simples', ?))
                        UNION
                        SELECT vaga_id FROM linkedin_vaga_detalhe
                        WHERE busca @@ (to_tsquery('rasju_pt', ?) || to_tsquery('rasju_simples', ?)))""");
            parametros.addAll(Collections.nCopies(4, termo));
        }
        if (filtro.empresa() != null) {
            sql.append(" AND v.empresa = ?");
            parametros.add(filtro.empresa());
        }
        if (filtro.localizacao() != null) {
            sql.append(" AND v.localizacao = ?");
            parametros.add(filtro.localizacao());
        }
        if (filtro.termoBusca() != null) {
            sql.append(" AND v.termo_busca = ?");
            parametros.add(filtro.termoBusca());
        }
        sql.append(filtro.ordem() == Ordem.ANTIGAS
                ? " ORDER BY v.publicada_em ASC NULLS LAST, v.id"
                : " ORDER BY v.publicada_em DESC NULLS LAST, v.id");

        return jdbc.query(sql.toString(), (rs, n) -> vaga(rs), parametros.toArray());
    }

    @Override
    public Optional<VagaComDetalhe> buscar(String usuarioId, String jobId) {
        return jdbc.query(
                "SELECT " + COLUNAS_VAGA + ", " + COLUNAS_DETALHE + " FROM linkedin_vaga v "
                        + "LEFT JOIN linkedin_vaga_detalhe d ON d.vaga_id = v.id "
                        + "WHERE v.usuario_id = ? AND v.job_id = ?",
                (rs, n) -> new VagaComDetalhe(vaga(rs), detalheSePreenchido(rs)),
                usuarioId, jobId).stream().findFirst();
    }

    @Override
    public void salvarDetalhe(String usuarioId, String jobId, DetalheVaga detalhe) {
        jdbc.update("""
                INSERT INTO linkedin_vaga_detalhe (vaga_id, descricao, senioridade, tipo_contrato, setores,
                                                   candidaturas, salario, url_logo, url_empresa, buscado_em)
                SELECT v.id, ?, ?, ?, ?, ?, ?, ?, ?, now()
                FROM linkedin_vaga v
                WHERE v.usuario_id = ? AND v.job_id = ?
                ON CONFLICT (vaga_id) DO UPDATE SET
                    descricao = EXCLUDED.descricao, senioridade = EXCLUDED.senioridade,
                    tipo_contrato = EXCLUDED.tipo_contrato, setores = EXCLUDED.setores,
                    candidaturas = EXCLUDED.candidaturas, salario = EXCLUDED.salario,
                    url_logo = EXCLUDED.url_logo, url_empresa = EXCLUDED.url_empresa,
                    buscado_em = EXCLUDED.buscado_em""",
                detalhe.descricao(), detalhe.senioridade(), detalhe.tipoContrato(), detalhe.setores(),
                detalhe.candidaturas(), detalhe.salario(), detalhe.urlLogo(), detalhe.urlEmpresa(),
                usuarioId, jobId);
    }

    @Override
    public List<Empresa> listarEmpresas(String usuarioId) {
        return jdbc.query("""
                SELECT v.empresa, count(*) AS vagas,
                       (array_agg(d.url_logo ORDER BY d.buscado_em DESC) FILTER (WHERE d.url_logo IS NOT NULL))[1] AS url_logo,
                       (array_agg(d.url_empresa ORDER BY d.buscado_em DESC) FILTER (WHERE d.url_empresa IS NOT NULL))[1] AS url_empresa,
                       (array_agg(d.setores ORDER BY d.buscado_em DESC) FILTER (WHERE d.setores IS NOT NULL))[1] AS setores
                FROM linkedin_vaga v
                LEFT JOIN linkedin_vaga_detalhe d ON d.vaga_id = v.id
                WHERE v.usuario_id = ?
                GROUP BY v.empresa
                ORDER BY count(*) DESC, v.empresa""",
                (rs, n) -> new Empresa(rs.getString("empresa"), rs.getInt("vagas"), rs.getString("url_logo"),
                        rs.getString("url_empresa"), rs.getString("setores")),
                usuarioId);
    }

    private static Vaga vaga(ResultSet rs) throws SQLException {
        Date publicada = rs.getDate("publicada_em");
        return new Vaga(
                rs.getString("job_id"),
                rs.getString("titulo"),
                rs.getString("empresa"),
                rs.getString("localizacao"),
                publicada == null ? null : publicada.toLocalDate(),
                rs.getString("link"),
                rs.getString("termo_busca"),
                rs.getString("logo_empresa"));
    }

    /** Nulo enquanto os detalhes não foram buscados na fonte. */
    private static DetalheVaga detalheSePreenchido(ResultSet rs) throws SQLException {
        if (rs.getTimestamp("buscado_em") == null) {
            return null;
        }
        return new DetalheVaga(
                rs.getString("descricao"),
                rs.getString("senioridade"),
                rs.getString("tipo_contrato"),
                rs.getString("setores"),
                rs.getString("candidaturas"),
                rs.getString("salario"),
                rs.getString("url_logo"),
                rs.getString("url_empresa"));
    }
}
