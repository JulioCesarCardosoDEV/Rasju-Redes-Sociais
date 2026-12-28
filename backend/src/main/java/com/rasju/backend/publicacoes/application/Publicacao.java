package com.rasju.backend.publicacoes.application;

/**
 * Uma publicação do usuário em uma rede social.
 * As métricas são nulas quando a rede não informou o valor, o que é diferente de zero.
 * A url é nula quando a publicação não tem link cadastrado.
 * A origem diz se a publicação veio da rede (importada) ou foi cadastrada aqui.
 * O urnRede é o identificador da publicação na rede; nulo quando não há vínculo com ela.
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
        boolean temImagem,
        String url,
        Origem origem,
        String urnRede) {

    public enum Rede { LINKEDIN }

    /** PROPRIA: escrita pelo usuário. COMPARTILHADA: de outra pessoa, com as métricas da publicação original. */
    public enum Tipo { PROPRIA, COMPARTILHADA }

    /** LINKEDIN: importada da rede. SISTEMA: cadastrada no Rasju. */
    public enum Origem { LINKEDIN, SISTEMA }
}
