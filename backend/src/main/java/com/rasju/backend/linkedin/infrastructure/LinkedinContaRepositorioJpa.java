package com.rasju.backend.linkedin.infrastructure;

import com.rasju.backend.linkedin.domain.LinkedinConta;
import com.rasju.backend.linkedin.domain.LinkedinContaRepository;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Implementação da porta do domínio usando JPA.
 * Converte entre a LinkedinConta (domínio) e a LinkedinContaEntity (banco).
 */
@Component
public class LinkedinContaRepositorioJpa implements LinkedinContaRepository {

    private final LinkedinContaJpaRepository jpa;

    public LinkedinContaRepositorioJpa(LinkedinContaJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<LinkedinConta> buscarPorUsuario(String usuarioId) {
        return jpa.findByUsuarioId(usuarioId).map(this::paraDominio);
    }

    @Override
    public void salvar(LinkedinConta conta) {
        jpa.save(paraEntidade(conta));
    }

    private LinkedinConta paraDominio(LinkedinContaEntity e) {
        return LinkedinConta.criarObjetoParaAtualizarDadosAPartirDoBanco(e.getId(), e.getUsuarioId(), e.getLinkedinId(), e.getConectadaEm(),
                e.getNome(), e.getEmail(), e.getUrlFoto(), e.getTokenAcesso(), e.getTokenExpiraEm());
    }

    private LinkedinContaEntity paraEntidade(LinkedinConta c) {
        LinkedinContaEntity e = new LinkedinContaEntity();
        e.setId(c.id());
        e.setUsuarioId(c.usuarioId());
        e.setLinkedinId(c.linkedinId());
        e.setConectadaEm(c.conectadaEm());
        e.setNome(c.nome());
        e.setEmail(c.email());
        e.setUrlFoto(c.urlFoto());
        e.setTokenAcesso(c.tokenAcesso());
        e.setTokenExpiraEm(c.tokenExpiraEm());
        return e;
    }
}
