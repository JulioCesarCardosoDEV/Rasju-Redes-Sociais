package com.rasju.backend.linkedin.infrastructure.conexao;

import com.rasju.backend.linkedin.domain.LinkedinConta;
import com.rasju.backend.linkedin.domain.LinkedinContaRepositorio;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Lê e grava a conta do LinkedIn (tabela linkedin_conta) com SQL direto. */
@Repository
public class LinkedinContaRepositorioJdbc implements LinkedinContaRepositorio {

    private final JdbcTemplate jdbc;

    public LinkedinContaRepositorioJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<LinkedinConta> buscarPorUsuario(String usuarioId) {
        return jdbc.query("""
                SELECT id, usuario_id, linkedin_id, conectada_em, nome, email, url_foto, token_acesso, token_expira_em
                FROM linkedin_conta
                WHERE usuario_id = ?""",
                (rs, n) -> conta(rs), usuarioId).stream().findFirst();
    }

    /** Insere a conta nova ou, se o id já existir, atualiza a mesma linha. */
    @Override
    public void salvar(LinkedinConta conta) {
        jdbc.update("""
                INSERT INTO linkedin_conta (id, usuario_id, linkedin_id, conectada_em, nome, email, url_foto,
                                            token_acesso, token_expira_em)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE SET
                    usuario_id = EXCLUDED.usuario_id, linkedin_id = EXCLUDED.linkedin_id,
                    conectada_em = EXCLUDED.conectada_em, nome = EXCLUDED.nome, email = EXCLUDED.email,
                    url_foto = EXCLUDED.url_foto, token_acesso = EXCLUDED.token_acesso,
                    token_expira_em = EXCLUDED.token_expira_em""",
                conta.id(), conta.usuarioId(), conta.linkedinId(), paraBanco(conta.conectadaEm()),
                conta.nome(), conta.email(), conta.urlFoto(), conta.tokenAcesso(), paraBanco(conta.tokenExpiraEm()));
    }

    private static LinkedinConta conta(ResultSet rs) throws SQLException {
        return LinkedinConta.criarObjetoParaAtualizarDadosAPartirDoBanco(
                rs.getObject("id", UUID.class),
                rs.getString("usuario_id"),
                rs.getString("linkedin_id"),
                instante(rs, "conectada_em"),
                rs.getString("nome"),
                rs.getString("email"),
                rs.getString("url_foto"),
                rs.getString("token_acesso"),
                instante(rs, "token_expira_em"));
    }

    // O driver do PostgreSQL não aceita Instant direto
    private static OffsetDateTime paraBanco(Instant instante) {
        return instante == null ? null : instante.atOffset(ZoneOffset.UTC);
    }

    private static Instant instante(ResultSet rs, String coluna) throws SQLException {
        OffsetDateTime valor = rs.getObject(coluna, OffsetDateTime.class);
        return valor == null ? null : valor.toInstant();
    }
}
