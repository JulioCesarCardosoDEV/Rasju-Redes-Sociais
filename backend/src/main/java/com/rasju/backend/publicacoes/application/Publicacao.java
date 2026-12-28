package com.rasju.backend.publicacoes.application;

/**
 * Uma publicação do usuário em uma rede social.
 * As métricas são nulas quando a rede não informou o valor, o que é diferente de zero.
 */
public record Publicacao(
        long id,
        Rede rede,
        Tipo tipo,
        String assunto,
        String publicadoEmRelativo,
        Integer curtidas,
        Integer comentarios,
        Integer compartilhamentos,
        Integer impressoes,
        boolean temImagem) {

    public enum Rede { LINKEDIN }

    /** PROPRIA: escrita pelo usuário. COMPARTILHADA: de outra pessoa, com as métricas da publicação original. */
    public enum Tipo { PROPRIA, COMPARTILHADA }
}
