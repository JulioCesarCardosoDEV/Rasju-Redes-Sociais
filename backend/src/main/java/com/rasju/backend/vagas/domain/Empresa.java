package com.rasju.backend.vagas.domain;

/**
 * Empresa que aparece nas vagas guardadas. Logo, endereço e setores ficam nulos até alguma vaga dela
 * ter os detalhes buscados.
 */
public record Empresa(String nome, int vagas, String urlLogo, String urlEmpresa, String setores) {
}
