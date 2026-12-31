package com.rasju.backend.vagas.domain;

/** O que o usuário quer ver entre as vagas guardadas. Campo nulo ou em branco não filtra. */
public record FiltroVagas(String busca, String empresa, String localizacao, String termoBusca, Ordem ordem) {

    public enum Ordem {
        RECENTES, ANTIGAS
    }

    public FiltroVagas {
        empresa = limpo(empresa);
        localizacao = limpo(localizacao);
        termoBusca = limpo(termoBusca);
        ordem = ordem == null ? Ordem.RECENTES : ordem;
    }

    public static FiltroVagas vazio() {
        return new FiltroVagas(null, null, null, null, null);
    }

    private static String limpo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.strip();
    }
}
