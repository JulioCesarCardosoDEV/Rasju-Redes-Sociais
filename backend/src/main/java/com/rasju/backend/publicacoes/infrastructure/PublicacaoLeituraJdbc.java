package com.rasju.backend.publicacoes.infrastructure;

import com.rasju.backend.publicacoes.application.Publicacao;
import com.rasju.backend.publicacoes.application.Publicacao.Origem;
import com.rasju.backend.publicacoes.application.Publicacao.Rede;
import com.rasju.backend.publicacoes.application.Publicacao.Tipo;
import com.rasju.backend.publicacoes.application.PublicacaoImagem;
import com.rasju.backend.publicacoes.application.PublicacaoLeitura;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Lê as publicações importadas do LinkedIn com SQL direto. São só leituras, então não há entidade JPA. */
@Repository
public class PublicacaoLeituraJdbc implements PublicacaoLeitura {

    private final JdbcTemplate jdbc;

    public PublicacaoLeituraJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Publicacao> listarPorUsuario(String usuarioId) {
        // A data importada é só um texto ("há 1 ano"), então vale a ordem da importação
        return jdbc.query("""
                SELECT p.id, p.tipo, p.assunto, p.publicado_em_relativo,
                       p.curtidas, p.comentarios, p.compartilhamentos, p.impressoes,
                       EXISTS (SELECT 1 FROM linkedin_publicacao_imagem i WHERE i.publicacao_id = p.id) AS tem_imagem,
                       p.url, p.origem, p.urn_rede
                FROM linkedin_publicacao p
                JOIN linkedin_conta c ON c.id = p.conta_id
                WHERE c.usuario_id = ?
                ORDER BY p.id""",
                (rs, n) -> publicacao(rs), usuarioId);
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

    private static Publicacao publicacao(ResultSet rs) throws SQLException {
        return new Publicacao(
                rs.getLong("id"),
                Rede.LINKEDIN,
                Tipo.valueOf(rs.getString("tipo").toUpperCase(Locale.ROOT)),
                rs.getString("assunto"),
                rs.getString("publicado_em_relativo"),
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
