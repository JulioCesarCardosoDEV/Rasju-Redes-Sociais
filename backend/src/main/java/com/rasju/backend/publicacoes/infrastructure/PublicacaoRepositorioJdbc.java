package com.rasju.backend.publicacoes.infrastructure;

import com.rasju.backend.publicacoes.application.cadastro.PublicacaoConsulta;
import com.rasju.backend.publicacoes.application.cadastro.PublicacaoConsulta.PublicacaoListada;
import com.rasju.backend.publicacoes.domain.Publicacao;
import com.rasju.backend.publicacoes.domain.Publicacao.Origem;
import com.rasju.backend.publicacoes.domain.Publicacao.Rede;
import com.rasju.backend.publicacoes.domain.Publicacao.Tipo;
import com.rasju.backend.publicacoes.domain.PublicacaoImagem;
import com.rasju.backend.publicacoes.domain.PublicacaoParaSalvarNoSistema;
import com.rasju.backend.publicacoes.domain.PublicacaoRepositorio;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Lê e grava as publicações com SQL direto, sem entidade JPA. */
@Repository
public class PublicacaoRepositorioJdbc implements PublicacaoRepositorio, PublicacaoConsulta {

    private static final String SELECAO = """
            SELECT p.id, p.tipo, p.assunto, p.publicado_em_relativo,
                   p.curtidas, p.comentarios, p.compartilhamentos, p.impressoes,
                   EXISTS (SELECT 1 FROM linkedin_publicacao_imagem i WHERE i.publicacao_id = p.id) AS tem_imagem,
                   p.url, p.origem, p.urn_rede
            FROM linkedin_publicacao p
            JOIN linkedin_conta c ON c.id = p.conta_id""";

    private final JdbcTemplate jdbc;

    public PublicacaoRepositorioJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<PublicacaoListada> listarPorUsuario(String usuarioId) {
        // A data importada é só um texto ("há 1 ano"), então vale a ordem da importação
        return jdbc.query(SELECAO + " WHERE c.usuario_id = ? ORDER BY p.id",
                (rs, n) -> new PublicacaoListada(publicacao(rs), rs.getString("publicado_em_relativo")),
                usuarioId);
    }

    @Override
    public Optional<Publicacao> buscar(String usuarioId, long publicacaoId) {
        return jdbc.query(SELECAO + " WHERE c.usuario_id = ? AND p.id = ?",
                (rs, n) -> publicacao(rs), usuarioId, publicacaoId).stream().findFirst();
    }

    @Override
    public Optional<PublicacaoImagem> lerImagem(String usuarioId, long publicacaoId) {
        return jdbc.query("""
                SELECT i.tipo, i.conteudo
                FROM linkedin_publicacao_imagem i
                JOIN linkedin_publicacao p ON p.id = i.publicacao_id
                JOIN linkedin_conta c ON c.id = p.conta_id
                WHERE c.usuario_id = ? AND p.id = ?""",
                (rs, n) -> new PublicacaoImagem(rs.getString("tipo"), rs.getBytes("conteudo")),
                usuarioId, publicacaoId).stream().findFirst();
    }

    @Override
    public Optional<Long> criar(String usuarioId, PublicacaoParaSalvarNoSistema publicacao) {
        Optional<Long> id = jdbc.query("""
                INSERT INTO linkedin_publicacao (conta_id, tipo, assunto, url, origem, urn_rede)
                SELECT c.id, ?, ?, ?, ?, ?
                FROM linkedin_conta c
                WHERE c.usuario_id = ?
                RETURNING id""",
                (rs, n) -> rs.getLong("id"),
                publicacao.tipo().name().toLowerCase(Locale.ROOT),
                publicacao.assunto(),
                publicacao.url(),
                publicacao.origem().name().toLowerCase(Locale.ROOT),
                publicacao.urn(),
                usuarioId).stream().findFirst();

        id.ifPresent(publicacaoId -> {
            if (publicacao.imagem() != null) {
                jdbc.update("INSERT INTO linkedin_publicacao_imagem (publicacao_id, tipo, conteudo) VALUES (?, ?, ?)",
                        publicacaoId, publicacao.imagem().tipo(), publicacao.imagem().conteudo());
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

    private static Publicacao publicacao(ResultSet rs) throws SQLException {
        return new Publicacao(
                rs.getLong("id"),
                Rede.LINKEDIN,
                Tipo.valueOf(rs.getString("tipo").toUpperCase(Locale.ROOT)),
                rs.getString("assunto"),
                rs.getObject("curtidas", Integer.class),
                rs.getObject("comentarios", Integer.class),
                rs.getObject("compartilhamentos", Integer.class),
                rs.getObject("impressoes", Integer.class),
                rs.getBoolean("tem_imagem"),
                rs.getString("url"),
                Origem.valueOf(rs.getString("origem").toUpperCase(Locale.ROOT)),
                rs.getString("urn_rede"));
    }
}
