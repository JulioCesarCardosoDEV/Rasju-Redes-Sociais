package com.rasju.backend.publicacoes.domain;

import java.util.Set;

/** Imagem de uma publicação, guardada no nosso banco porque os links da rede expiram. */
public record PublicacaoImagem(String tipo, byte[] conteudo) {

    private static final Set<String> TIPOS_ACEITOS = Set.of("image/png", "image/jpeg", "image/webp");
    private static final int TAMANHO_MAXIMO = 5 * 1024 * 1024;

    /** Confere uma imagem enviada pelo usuário. Devolve nulo se não veio nenhuma. */
    public static PublicacaoImagem validarEnvio(PublicacaoImagem imagem) {
        if (imagem == null || imagem.conteudo() == null || imagem.conteudo().length == 0) {
            return null;
        }
        if (!TIPOS_ACEITOS.contains(imagem.tipo())) {
            throw new IllegalArgumentException("A imagem precisa ser PNG, JPEG ou WebP.");
        }
        if (imagem.conteudo().length > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException("A imagem passa de 5 MB.");
        }
        return imagem;
    }
}
