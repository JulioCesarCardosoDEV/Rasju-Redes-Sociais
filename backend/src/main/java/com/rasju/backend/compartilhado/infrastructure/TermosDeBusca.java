package com.rasju.backend.compartilhado.infrastructure;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;

/** Transforma o texto digitado em termos de busca por começo de palavra, no formato do to_tsquery. */
public final class TermosDeBusca {

    private static final int MAXIMO_DE_PALAVRAS = 8;

    private TermosDeBusca() {
    }

    /** Só letras e números passam, então o resultado nunca quebra a sintaxe do to_tsquery. */
    public static List<String> de(String texto) {
        if (texto == null) {
            return List.of();
        }
        return Arrays.stream(Normalizer.normalize(texto, Normalizer.Form.NFC).split("[^\\p{L}\\p{N}]+"))
                .filter(palavra -> !palavra.isEmpty())
                .limit(MAXIMO_DE_PALAVRAS)
                .map(palavra -> palavra + ":*")
                .toList();
    }
}
