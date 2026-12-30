package com.rasju.backend.linkedin.application.perfil;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta de leitura dos dados importados do LinkedIn (perfil, experiências, formações etc.).
 * A implementação fica na infraestrutura. Só lê: a escrita é da importação.
 */
public interface LinkedinPerfilDadosConsulta {

    /** Lê o resumo da conta de id informado. Vazio se a conta não existir. */
    Optional<LinkedinPerfilDadosImportados> ler(UUID contaId);

    boolean temFoto(UUID contaId);

    Optional<LinkedinFotoPerfil> lerFoto(UUID contaId);

    /** Foto de perfil guardada no banco, em resolução maior que a do login (100x100). */
    record LinkedinFotoPerfil(String tipo, byte[] conteudo) {
    }
}
