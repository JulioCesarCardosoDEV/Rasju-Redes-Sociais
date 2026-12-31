package com.rasju.backend.publicacoes.application.cadastro;

import com.rasju.backend.publicacoes.domain.Publicacao.Tipo;
import com.rasju.backend.publicacoes.domain.PublicacaoImagem;

/**
 * Pedido de cadastro de uma publicação feita pelo usuário. A url e a imagem são opcionais.
 * O destino diz se ela fica só no sistema, se já está na rede ou se deve ser publicada agora.
 */
public record PedidoCadastroPublicacao(
        Tipo tipo, String assunto, String url, PublicacaoImagem imagem, Destino destino) {

    public enum Destino {
        /** Fica só no sistema. */
        SOMENTE_SISTEMA,
        /** Já existe na rede; o usuário informa o link. */
        JA_NO_LINKEDIN,
        /** Ainda não existe na rede; o sistema publica e guarda o link. */
        PUBLICAR_NO_LINKEDIN
    }
}
