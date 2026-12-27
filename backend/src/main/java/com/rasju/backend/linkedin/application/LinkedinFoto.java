package com.rasju.backend.linkedin.application;

/** Foto de perfil guardada no nosso banco, em resolução maior que a do login (100x100). */
public record LinkedinFoto(String tipo, byte[] conteudo) {
}
