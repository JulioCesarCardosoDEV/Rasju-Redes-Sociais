package com.rasju.backend.publicacoes.application;

/** Resultado de uma publicação feita na rede: o identificador (URN) e o link público. */
public record PublicacaoCriadaNaRede(String urn, String link) {
}
