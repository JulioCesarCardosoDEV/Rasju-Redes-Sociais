package com.rasju.backend.publicacoes.domain;

/** Texto e link de uma publicação, já limpos e validados. O link é nulo quando não informado. */
public record TextoPublicacao(String assunto, String url) {

    public TextoPublicacao {
        if (assunto == null || assunto.isBlank()) {
            throw new IllegalArgumentException("Informe o texto da publicação.");
        }
        assunto = assunto.strip();
        url = url == null || url.isBlank() ? null : url.strip();
        if (url != null && !url.startsWith("https://")) {
            throw new IllegalArgumentException("O link precisa começar com https://.");
        }
    }
}
