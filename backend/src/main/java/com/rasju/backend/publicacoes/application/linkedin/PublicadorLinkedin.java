package com.rasju.backend.publicacoes.application.linkedin;

import com.rasju.backend.publicacoes.domain.PublicacaoImagem;

/**
 * Porta para publicar, e remover, na rede social do próprio usuário. A implementação de cada rede
 * fica na integração dela (ex.: linkedin). Esta porta não sabe de tokens nem de endereços da rede.
 */
public interface PublicadorLinkedin {

    /** Diz se é possível publicar agora: conta conectada, token válido e permissão de publicação. */
    boolean disponivel(String usuarioId);

    /** Publica o texto (e a imagem, se houver) e devolve o identificador e o link da publicação criada. */
    PublicacaoCriadaNoLinkedin publicar(String usuarioId, String texto, PublicacaoImagem imagem);

    /** Remove a publicação da rede pelo identificador. Não falha se ela já tiver sido removida. */
    void remover(String usuarioId, String urn);

    /** Resultado de uma publicação feita na rede: o identificador (URN) e o link público. */
    record PublicacaoCriadaNoLinkedin(String urn, String link) {
    }
}
