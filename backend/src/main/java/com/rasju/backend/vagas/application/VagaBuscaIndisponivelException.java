package com.rasju.backend.vagas.application;

/** A fonte de vagas não respondeu, recusou a chamada ou não está configurada. */
public class VagaBuscaIndisponivelException extends RuntimeException {

    public VagaBuscaIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

    public VagaBuscaIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
