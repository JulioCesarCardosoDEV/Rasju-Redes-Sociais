package com.rasju.backend.vagas.domain;

/** Detalhes de uma vaga, buscados na fonte quando o usuário abre a vaga. Todos os campos podem ser nulos. */
public record DetalheVaga(
        String descricao,
        String senioridade,
        String tipoContrato,
        String setores,
        String candidaturas,
        String salario,
        String urlLogo,
        String urlEmpresa) {
}
