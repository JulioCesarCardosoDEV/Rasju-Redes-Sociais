package com.rasju.backend.linkedin.application;

import com.rasju.backend.linkedin.application.conexao.LinkedinConexaoService;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Entrega o resumo do perfil do LinkedIn, só quando a conta está conectada. */
@Service
public class LinkedinPerfilService {

    private final LinkedinConexaoService conexao;
    private final LinkedinPerfilLeitura leitura;

    public LinkedinPerfilService(LinkedinConexaoService conexao, LinkedinPerfilLeitura leitura) {
        this.conexao = conexao;
        this.leitura = leitura;
    }

    @Transactional(readOnly = true)
    public Optional<LinkedinResumoPerfil> buscar(String usuarioId) {
        return conexao.buscarConta(usuarioId)
                .flatMap(conta -> leitura.ler(conta.id()));
    }

    public boolean temFoto(UUID contaId) {
        return leitura.temFoto(contaId);
    }

    @Transactional(readOnly = true)
    public Optional<LinkedinFoto> buscarFoto(String usuarioId) {
        return conexao.buscarConta(usuarioId)
                .flatMap(conta -> leitura.lerFoto(conta.id()));
    }
}
