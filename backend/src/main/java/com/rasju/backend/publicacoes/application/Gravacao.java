package com.rasju.backend.publicacoes.application;

import com.rasju.backend.publicacoes.application.Publicacao.Origem;
import com.rasju.backend.publicacoes.application.Publicacao.Tipo;

/** Dados já validados de uma publicação, prontos para gravar no banco. O urn é nulo se não houver vínculo com a rede. */
public record Gravacao(Tipo tipo, String assunto, String url, PublicacaoImagem imagem, Origem origem, String urn) {
}
