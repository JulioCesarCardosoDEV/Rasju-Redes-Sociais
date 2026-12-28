package com.rasju.backend.publicacoes.application;

/** Imagem de uma publicação, guardada no nosso banco porque os links da rede expiram. */
public record PublicacaoImagem(String tipo, byte[] conteudo) {
}
