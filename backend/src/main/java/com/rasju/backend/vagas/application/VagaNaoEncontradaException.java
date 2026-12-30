package com.rasju.backend.vagas.application;

/** A vaga não está guardada para este usuário. */
public class VagaNaoEncontradaException extends RuntimeException {

    public VagaNaoEncontradaException(String mensagem) {
        super(mensagem);
    }
}
