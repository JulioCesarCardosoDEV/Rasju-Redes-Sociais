package com.rasju.backend.linkedin.application.conexao;

import java.util.Optional;

/**
 * Guarda o "state", o código de segurança de um login do LinkedIn que ainda não terminou.
 *
 * Para autorizar o app, o usuário sai do sistema, vai ao LinkedIn e volta pelo callback. O state vai na ida
 * e o LinkedIn o devolve na volta, o que permite saber quem começou aquele login e recusar retornos que não
 * começaram aqui (proteção contra CSRF).
 *
 *   1. Ao clicar em conectar, gerar cria o código e anota o usuário.
 *   2. O código vai no endereço da tela de autorização do LinkedIn.
 *   3. Na volta, consumir confere o código e devolve o usuário.
 *
 * Não guarda a conta conectada nem o token: isso fica no LinkedinContaRepositorio.
 */
public interface LinkedinCodigosDeLogin {

    /** Cria um código aleatório para o login que o usuário está começando. */
    String gerar(String usuarioId);

    /**
     * Confere o código devolvido pelo LinkedIn e o apaga, então cada um vale uma única vez.
     * Devolve o usuário que começou o login, ou vazio se o código for desconhecido, já usado ou vencido.
     */
    Optional<String> consumir(String state);
}
