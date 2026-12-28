package com.rasju.backend.publicacoes.application;

import com.rasju.backend.publicacoes.application.NovaPublicacao.Destino;
import com.rasju.backend.publicacoes.application.Publicacao.Origem;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Ponto de entrada das publicações do usuário. */
@Service
public class PublicacaoService {

    private static final Set<String> TIPOS_DE_IMAGEM = Set.of("image/png", "image/jpeg", "image/webp");
    private static final int TAMANHO_MAXIMO_IMAGEM = 5 * 1024 * 1024;

    private final PublicacaoLeitura leitura;
    private final PublicacaoEscrita escrita;
    private final PublicacaoNaRede naRede;

    public PublicacaoService(PublicacaoLeitura leitura, PublicacaoEscrita escrita, PublicacaoNaRede naRede) {
        this.leitura = leitura;
        this.escrita = escrita;
        this.naRede = naRede;
    }

    @Transactional(readOnly = true)
    public List<Publicacao> listar(String usuarioId) {
        return leitura.listarPorUsuario(usuarioId);
    }

    @Transactional(readOnly = true)
    public Optional<PublicacaoImagem> buscarImagem(String usuarioId, long publicacaoId) {
        return leitura.lerImagem(usuarioId, publicacaoId);
    }

    /** Diz se o usuário pode publicar direto no LinkedIn agora. */
    @Transactional(readOnly = true)
    public boolean publicarNaRedeDisponivel(String usuarioId) {
        return naRede.disponivel(usuarioId);
    }

    /**
     * Cadastra a publicação conforme o destino. Para PUBLICAR_NO_LINKEDIN, publica primeiro na rede
     * e só então grava, usando o link e o URN que a rede devolver.
     */
    @Transactional
    public Optional<Long> cadastrar(String usuarioId, NovaPublicacao nova) {
        if (nova.tipo() == null) {
            throw new IllegalArgumentException("Informe se a publicação é sua ou compartilhada.");
        }
        if (nova.assunto() == null || nova.assunto().isBlank()) {
            throw new IllegalArgumentException("Informe o texto da publicação.");
        }
        String url = limpar(nova.url());
        if (url != null && !url.startsWith("https://")) {
            throw new IllegalArgumentException("O link precisa começar com https://.");
        }
        PublicacaoImagem imagem = validarImagem(nova.imagem());
        String assunto = nova.assunto().strip();
        Destino destino = nova.destino() == null ? Destino.SOMENTE_SISTEMA : nova.destino();

        return switch (destino) {
            case SOMENTE_SISTEMA -> escrita.criar(usuarioId,
                    new Gravacao(nova.tipo(), assunto, url, imagem, Origem.SISTEMA, null));
            case JA_NO_LINKEDIN -> {
                if (url == null) {
                    throw new IllegalArgumentException("Informe o link da publicação que já está no LinkedIn.");
                }
                String urn = UrnLinkedin.extrairDoLink(url).orElse(null);
                yield escrita.criar(usuarioId, new Gravacao(nova.tipo(), assunto, url, imagem, Origem.LINKEDIN, urn));
            }
            case PUBLICAR_NO_LINKEDIN -> {
                if (!naRede.disponivel(usuarioId)) {
                    throw new PublicacaoNaRedeIndisponivelException(
                            "Não é possível publicar no LinkedIn agora. Confira se a conta está conectada e com a permissão de publicação.");
                }
                PublicacaoCriadaNaRede criada = naRede.publicar(usuarioId, assunto, imagem);
                yield escrita.criar(usuarioId, new Gravacao(nova.tipo(), assunto, criada.link(), imagem,
                        Origem.LINKEDIN, criada.urn()));
            }
        };
    }

    /**
     * Remove a publicação do sistema e, se ela tiver vínculo com o LinkedIn, também de lá.
     * Falso se a publicação não existir para o usuário. Se o LinkedIn recusar, nada é apagado aqui.
     */
    @Transactional
    public boolean remover(String usuarioId, long publicacaoId) {
        Optional<Publicacao> publicacao = leitura.listarPorUsuario(usuarioId).stream()
                .filter(p -> p.id() == publicacaoId)
                .findFirst();
        if (publicacao.isEmpty()) {
            return false;
        }
        if (publicacao.get().urnRede() != null) {
            naRede.remover(usuarioId, publicacao.get().urnRede());
        }
        return escrita.remover(usuarioId, publicacaoId);
    }

    /**
     * Altera o texto e o link salvos aqui. Métricas, origem e vínculo com o LinkedIn não mudam, e o post
     * na rede não é alterado. Falso se a publicação não existir para o usuário.
     */
    @Transactional
    public boolean atualizar(String usuarioId, long publicacaoId, String assunto, String url) {
        if (assunto == null || assunto.isBlank()) {
            throw new IllegalArgumentException("Informe o texto da publicação.");
        }
        String link = limpar(url);
        if (link != null && !link.startsWith("https://")) {
            throw new IllegalArgumentException("O link precisa começar com https://.");
        }
        return escrita.atualizar(usuarioId, publicacaoId, assunto.strip(), link);
    }

    private static PublicacaoImagem validarImagem(PublicacaoImagem imagem) {
        if (imagem == null || imagem.conteudo() == null || imagem.conteudo().length == 0) {
            return null;
        }
        if (!TIPOS_DE_IMAGEM.contains(imagem.tipo())) {
            throw new IllegalArgumentException("A imagem precisa ser PNG, JPEG ou WebP.");
        }
        if (imagem.conteudo().length > TAMANHO_MAXIMO_IMAGEM) {
            throw new IllegalArgumentException("A imagem passa de 5 MB.");
        }
        return imagem;
    }

    private static String limpar(String url) {
        return url == null || url.isBlank() ? null : url.strip();
    }
}
