package com.rasju.backend.publicacoes.application.linkedin;

/** A rede não pode publicar agora. A mensagem é para o usuário ver na tela. */
public class PublicacaoNoLinkedinIndisponivelException extends RuntimeException {

    public PublicacaoNoLinkedinIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
