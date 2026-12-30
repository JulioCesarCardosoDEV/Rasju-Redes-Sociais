package com.rasju.backend.linkedin.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Aggregate da integração com o LinkedIn: a conta do LinkedIn conectada a um usuário do sistema.
 * Guarda os dados trazidos do LinkedIn e o token de acesso, com a validade dele.
 * Só é possível fazer conexão com a própria conta.
 */
public class LinkedinConta {

    private final UUID id;
    private final String usuarioId;
    private final String linkedinId;   // OpenID Connect: identificador do membro no LinkedIn
    private final Instant conectadaEm;
    private String nome;
    private String email;
    private String urlFoto;
    private String tokenAcesso;
    private Instant tokenExpiraEm;

    private LinkedinConta(UUID id, String usuarioId, String linkedinId, Instant conectadaEm,
                          String nome, String email, String urlFoto,
                          String tokenAcesso, Instant tokenExpiraEm) {
        this.id = id;
        this.usuarioId = usuarioId;
        this.linkedinId = linkedinId;
        this.conectadaEm = conectadaEm;
        this.nome = nome;
        this.email = email;
        this.urlFoto = urlFoto;
        this.tokenAcesso = tokenAcesso;
        this.tokenExpiraEm = tokenExpiraEm;
    }

    /** Cria uma nova conexão. É o único jeito de criar uma conta nova, e ele valida os dados obrigatórios. */
    public static LinkedinConta conectar(String usuarioId, String linkedinId, String nome, String email,
                                         String urlFoto, String tokenAcesso, Instant tokenExpiraEm,
                                         Instant agora) {
        exigirTexto(usuarioId, "usuarioId");
        exigirTexto(linkedinId, "linkedinId");
        exigirTexto(tokenAcesso, "tokenAcesso");
        Objects.requireNonNull(tokenExpiraEm, "tokenExpiraEm");
        Objects.requireNonNull(agora, "agora");
        if (!tokenExpiraEm.isAfter(agora)) {
            throw new IllegalArgumentException("O token já nasce expirado");
        }
        return new LinkedinConta(UUID.randomUUID(), usuarioId, linkedinId, agora,
                nome, email, urlFoto, tokenAcesso, tokenExpiraEm);
    }

    /**
     * Cria o objeto de uma conta que já existe no banco, com o mesmo id e a mesma data de conexão,
     * para que ela possa ser alterada (token, perfil) e salva de volta na mesma linha.
     * Não valida de novo como o conectar, porque um token salvo pode já ter expirado.
     * Uso exclusivo da camada de persistência.
     */
    public static LinkedinConta criarObjetoParaAtualizarDadosAPartirDoBanco(UUID id, String usuarioId, String linkedinId, Instant conectadaEm,
                                          String nome, String email, String urlFoto,
                                          String tokenAcesso, Instant tokenExpiraEm) {
        return new LinkedinConta(id, usuarioId, linkedinId, conectadaEm,
                nome, email, urlFoto, tokenAcesso, tokenExpiraEm);
    }

    /** Troca o token quando o usuário reconecta ou quando o token é renovado. */
    public void atualizarToken(String novoToken, Instant novaExpiracao, Instant agora) {
        exigirTexto(novoToken, "novoToken");
        Objects.requireNonNull(novaExpiracao, "novaExpiracao");
        if (!novaExpiracao.isAfter(agora)) {
            throw new IllegalArgumentException("A nova expiração precisa estar no futuro");
        }
        this.tokenAcesso = novoToken;
        this.tokenExpiraEm = novaExpiracao;
    }

    /** Atualiza o perfil com os dados mais recentes vindos do LinkedIn. */
    public void atualizarPerfil(String nome, String email, String urlFoto) {
        this.nome = nome;
        this.email = email;
        this.urlFoto = urlFoto;
    }

    /**
     * Desconecta a conta: apaga só o token. Os dados pessoais (nome, e-mail, foto) continuam guardados,
     * para que o usuário volte a conectar sem perder o que já foi importado.
     */
    public void desconectar() {
        this.tokenAcesso = null;
        this.tokenExpiraEm = null;
    }

    /** Diz se a conta tem um token guardado, ou seja, se está conectada no momento. */
    public boolean conectada() {
        return tokenAcesso != null;
    }

    /** Sem token, a conta conta como expirada. */
    public boolean tokenExpirado(Instant agora) {
        return tokenExpiraEm == null || !agora.isBefore(tokenExpiraEm);
    }

    /** Conectada e com o token ainda na validade: só assim dá para agir em nome do membro. */
    public boolean tokenValido(Instant agora) {
        return conectada() && !tokenExpirado(agora);
    }

    private static void exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " é obrigatório");
        }
    }

    public UUID id() { return id; }
    public String usuarioId() { return usuarioId; }
    public String linkedinId() { return linkedinId; }
    public Instant conectadaEm() { return conectadaEm; }
    public String nome() { return nome; }
    public String email() { return email; }
    public String urlFoto() { return urlFoto; }
    public String tokenAcesso() { return tokenAcesso; }
    public Instant tokenExpiraEm() { return tokenExpiraEm; }
}
