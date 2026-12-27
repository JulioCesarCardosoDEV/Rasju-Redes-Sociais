package com.rasju.backend.linkedin.application;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta de leitura dos dados importados do LinkedIn (perfil, experiências, formações etc.).
 * A implementação fica na infraestrutura. Só lê: a escrita é da importação.
 */
public interface LinkedinPerfilLeitura {

    /** Lê o resumo da conta de id informado. Vazio se a conta não existir. */
    Optional<LinkedinResumoPerfil> ler(UUID contaId);

    boolean temFoto(UUID contaId);

    Optional<LinkedinFoto> lerFoto(UUID contaId);
}
