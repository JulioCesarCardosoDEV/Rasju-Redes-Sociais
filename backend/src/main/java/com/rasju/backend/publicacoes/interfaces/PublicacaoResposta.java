package com.rasju.backend.publicacoes.interfaces;

import com.rasju.backend.publicacoes.application.cadastro.PublicacaoConsulta.PublicacaoListada;
import com.rasju.backend.publicacoes.domain.Publicacao;
import com.rasju.backend.publicacoes.domain.Publicacao.Origem;
import com.rasju.backend.publicacoes.domain.Publicacao.Rede;
import com.rasju.backend.publicacoes.domain.Publicacao.Tipo;

/** Formato de cada publicação entregue à tela. */
public record PublicacaoResposta(
        long id,
        Rede rede,
        Tipo tipo,
        String assunto,
        String publicadoEmRelativo,
        Integer curtidas,
        Integer comentarios,
        Integer compartilhamentos,
        Integer impressoes,
        boolean temImagem,
        String url,
        Origem origem,
        String urnRede) {

    public static PublicacaoResposta de(PublicacaoListada item) {
        Publicacao p = item.publicacao();
        return new PublicacaoResposta(p.id(), p.rede(), p.tipo(), p.assunto(), item.publicadoEmRelativo(),
                p.curtidas(), p.comentarios(), p.compartilhamentos(), p.impressoes(), p.temImagem(),
                p.url(), p.origem(), p.urnRede());
    }
}
