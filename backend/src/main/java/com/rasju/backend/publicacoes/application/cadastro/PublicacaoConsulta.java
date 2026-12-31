package com.rasju.backend.publicacoes.application.cadastro;

import com.rasju.backend.publicacoes.domain.Publicacao;
import java.util.List;

/** Porta de consulta para a tela. A implementação fica na infraestrutura. */
public interface PublicacaoConsulta {

    /** Publicações do usuário que passam no filtro. Lista vazia se não houver nenhuma. */
    List<PublicacaoListada> pesquisar(String usuarioId, FiltroPublicacoes filtro);

    /** Publicações do usuário. Lista vazia se não houver nenhuma. */
    default List<PublicacaoListada> listarPorUsuario(String usuarioId) {
        return pesquisar(usuarioId, FiltroPublicacoes.vazio());
    }

    /**
     * Item da listagem: a publicação e o texto de data que veio da importação (ex.: "há 1 ano").
     * O texto é só para exibir, por isso fica fora do domínio. É nulo quando não foi importado.
     */
    record PublicacaoListada(Publicacao publicacao, String publicadoEmRelativo) {
    }
}
