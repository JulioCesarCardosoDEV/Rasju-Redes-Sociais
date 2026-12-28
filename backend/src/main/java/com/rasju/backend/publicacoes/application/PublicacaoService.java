package com.rasju.backend.publicacoes.application;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Ponto de entrada das publicações do usuário. */
@Service
public class PublicacaoService {

    private final PublicacaoLeitura leitura;

    public PublicacaoService(PublicacaoLeitura leitura) {
        this.leitura = leitura;
    }

    @Transactional(readOnly = true)
    public List<Publicacao> listar(String usuarioId) {
        return leitura.listarPorUsuario(usuarioId);
    }

    @Transactional(readOnly = true)
    public Optional<PublicacaoImagem> buscarImagem(String usuarioId, long publicacaoId) {
        return leitura.lerImagem(usuarioId, publicacaoId);
    }
}
