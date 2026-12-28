package com.rasju.backend.publicacoes.application;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Identificador de uma publicação no LinkedIn (URN), extraído do link público dela. */
public final class UrnLinkedin {

    private static final Pattern PADRAO = Pattern.compile("urn:li:(activity|ugcPost|share):\\d+");

    private UrnLinkedin() {
    }

    /** Procura o URN no link. Vazio se o link não tiver um identificador reconhecível. */
    public static Optional<String> extrairDoLink(String link) {
        if (link == null) {
            return Optional.empty();
        }
        Matcher casamento = PADRAO.matcher(URLDecoder.decode(link, StandardCharsets.UTF_8));
        return casamento.find() ? Optional.of(casamento.group()) : Optional.empty();
    }
}
