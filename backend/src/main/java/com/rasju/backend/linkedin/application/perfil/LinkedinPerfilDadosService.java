package com.rasju.backend.linkedin.application.perfil;

import com.rasju.backend.linkedin.application.conexao.LinkedinConexaoService;
import com.rasju.backend.linkedin.application.perfil.LinkedinPerfilDadosConsulta.LinkedinFotoPerfil;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Entrega o resumo do perfil do LinkedIn, só quando a conta está conectada. */
@Service
public class LinkedinPerfilDadosService {

    private final LinkedinConexaoService conexao;
    private final LinkedinPerfilDadosConsulta consulta;

    public LinkedinPerfilDadosService(LinkedinConexaoService conexao, LinkedinPerfilDadosConsulta consulta) {
        this.conexao = conexao;
        this.consulta = consulta;
    }

    @Transactional(readOnly = true)
    public Optional<LinkedinPerfilDadosImportados> buscar(String usuarioId) {
        return conexao.buscarConta(usuarioId)
                .flatMap(conta -> consulta.ler(conta.id()));
    }

    public boolean temFoto(UUID contaId) {
        return consulta.temFoto(contaId);
    }

    @Transactional(readOnly = true)
    public Optional<LinkedinFotoPerfil> buscarFoto(String usuarioId) {
        return conexao.buscarConta(usuarioId)
                .flatMap(conta -> consulta.lerFoto(conta.id()));
    }
}
