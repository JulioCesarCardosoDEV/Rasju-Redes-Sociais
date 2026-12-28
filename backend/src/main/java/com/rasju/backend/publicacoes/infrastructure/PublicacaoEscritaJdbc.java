package com.rasju.backend.publicacoes.infrastructure;

import com.rasju.backend.publicacoes.application.Gravacao;
import com.rasju.backend.publicacoes.application.PublicacaoEscrita;
import java.util.Locale;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PublicacaoEscritaJdbc implements PublicacaoEscrita {

    private final JdbcTemplate jdbc;

    public PublicacaoEscritaJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Long> criar(String usuarioId, Gravacao gravacao) {
        Optional<Long> id = jdbc.query("""
                INSERT INTO linkedin_publicacao (conta_id, tipo, assunto, url, origem, urn_rede)
                SELECT c.id, ?, ?, ?, ?, ?
                FROM linkedin_conta c
                WHERE c.usuario_id = ?
                RETURNING id""",
                (rs, n) -> rs.getLong("id"),
                gravacao.tipo().name().toLowerCase(Locale.ROOT),
                gravacao.assunto(),
                gravacao.url(),
                gravacao.origem().name().toLowerCase(Locale.ROOT),
                gravacao.urn(),
                usuarioId).stream().findFirst();

        id.ifPresent(publicacaoId -> {
            if (gravacao.imagem() != null) {
                jdbc.update("INSERT INTO linkedin_publicacao_imagem (publicacao_id, tipo, conteudo) VALUES (?, ?, ?)",
                        publicacaoId, gravacao.imagem().tipo(), gravacao.imagem().conteudo());
            }
        });
        return id;
    }

    @Override
    public boolean remover(String usuarioId, long publicacaoId) {
        return jdbc.update("""
                DELETE FROM linkedin_publicacao p
                USING linkedin_conta c
                WHERE c.id = p.conta_id AND c.usuario_id = ? AND p.id = ?""",
                usuarioId, publicacaoId) > 0;
    }

    @Override
    public boolean atualizar(String usuarioId, long publicacaoId, String assunto, String url) {
        return jdbc.update("""
                UPDATE linkedin_publicacao p
                SET assunto = ?, url = ?
                FROM linkedin_conta c
                WHERE c.id = p.conta_id AND c.usuario_id = ? AND p.id = ?""",
                assunto, url, usuarioId, publicacaoId) > 0;
    }
}
