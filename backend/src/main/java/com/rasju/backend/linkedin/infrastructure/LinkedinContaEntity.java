package com.rasju.backend.linkedin.infrastructure;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Representação da conta do LinkedIn no banco (tabela linkedin_conta).
 * É separada da LinkedinConta do domínio: esta cuida só de como o dado é guardado.
 */
@Entity
@Table(name = "linkedin_conta")
public class LinkedinContaEntity {

    @Id
    private UUID id;

    @Column(name = "usuario_id", nullable = false, unique = true)
    private String usuarioId;

    @Column(name = "linkedin_id", nullable = false)
    private String linkedinId;

    @Column(name = "conectada_em", nullable = false)
    private Instant conectadaEm;

    private String nome;
    private String email;

    @Column(name = "url_foto")
    private String urlFoto;

    /** Nulo quando a conta está desconectada. Os dados pessoais acima continuam guardados. */
    @Column(name = "token_acesso", length = 2048)
    private String tokenAcesso;

    @Column(name = "token_expira_em")
    private Instant tokenExpiraEm;

    /** Exigido pelo JPA. Não usar no código de negócio. */
    protected LinkedinContaEntity() {
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }
    public String getLinkedinId() { return linkedinId; }
    public void setLinkedinId(String linkedinId) { this.linkedinId = linkedinId; }
    public Instant getConectadaEm() { return conectadaEm; }
    public void setConectadaEm(Instant conectadaEm) { this.conectadaEm = conectadaEm; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getUrlFoto() { return urlFoto; }
    public void setUrlFoto(String urlFoto) { this.urlFoto = urlFoto; }
    public String getTokenAcesso() { return tokenAcesso; }
    public void setTokenAcesso(String tokenAcesso) { this.tokenAcesso = tokenAcesso; }
    public Instant getTokenExpiraEm() { return tokenExpiraEm; }
    public void setTokenExpiraEm(Instant tokenExpiraEm) { this.tokenExpiraEm = tokenExpiraEm; }
}
