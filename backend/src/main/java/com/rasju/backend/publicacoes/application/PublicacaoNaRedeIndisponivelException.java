package com.rasju.backend.publicacoes.application;

/** A rede não pode publicar agora. A mensagem é para o usuário ver na tela. */
public class PublicacaoNaRedeIndisponivelException extends RuntimeException {

    public PublicacaoNaRedeIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
