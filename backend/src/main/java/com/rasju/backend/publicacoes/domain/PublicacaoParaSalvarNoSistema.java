package com.rasju.backend.publicacoes.domain;

import com.rasju.backend.publicacoes.domain.Publicacao.Origem;
import com.rasju.backend.publicacoes.domain.Publicacao.Tipo;

/**
 * Dados já validados de uma publicação, prontos para gravar no banco.
 * O urn é nulo se não houver vínculo com a rede.
 */
public record PublicacaoParaSalvarNoSistema(
        Tipo tipo, String assunto, String url, PublicacaoImagem imagem, Origem origem, String urn) {

    /** Publicação que fica só no sistema. */
    public static PublicacaoParaSalvarNoSistema somenteNoSistema(ConteudoPublicacao conteudo) {
        return de(conteudo, conteudo.texto().url(), Origem.SISTEMA, null);
    }

    /** Publicação que o usuário já tinha no LinkedIn. O link é obrigatório. */
    public static PublicacaoParaSalvarNoSistema jaExistenteNoLinkedin(ConteudoPublicacao conteudo) {
        String link = conteudo.texto().url();
        if (link == null) {
            throw new IllegalArgumentException("Informe o link da publicação que já está no LinkedIn.");
        }
        return de(conteudo, link, Origem.LINKEDIN, UrnLinkedin.extrairDoLink(link).orElse(null));
    }

    /** Publicação que o sistema acabou de publicar no LinkedIn, com o link e o URN devolvidos. */
    public static PublicacaoParaSalvarNoSistema publicadaNoLinkedin(
            ConteudoPublicacao conteudo, String link, String urn) {
        return de(conteudo, link, Origem.LINKEDIN, urn);
    }

    private static PublicacaoParaSalvarNoSistema de(
            ConteudoPublicacao conteudo, String link, Origem origem, String urn) {
        return new PublicacaoParaSalvarNoSistema(
                conteudo.tipo(), conteudo.texto().assunto(), link, conteudo.imagem(), origem, urn);
    }
}
