package com.rasju.backend.publicacoes.application.cadastro;

import com.rasju.backend.publicacoes.application.linkedin.PublicacaoNoLinkedinIndisponivelException;
import com.rasju.backend.publicacoes.application.linkedin.PublicadorLinkedin;
import com.rasju.backend.publicacoes.application.cadastro.PedidoCadastroPublicacao.Destino;
import com.rasju.backend.publicacoes.application.cadastro.PublicacaoConsulta.PublicacaoListada;
import com.rasju.backend.publicacoes.application.linkedin.PublicadorLinkedin.PublicacaoCriadaNoLinkedin;
import com.rasju.backend.publicacoes.domain.ConteudoPublicacao;
import com.rasju.backend.publicacoes.domain.Publicacao;
import com.rasju.backend.publicacoes.domain.PublicacaoImagem;
import com.rasju.backend.publicacoes.domain.PublicacaoParaSalvarNoSistema;
import com.rasju.backend.publicacoes.domain.PublicacaoRepositorio;
import com.rasju.backend.publicacoes.domain.TextoPublicacao;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Ponto de entrada das publicações do usuário. */
@Service
public class PublicacaoService {

    private final PublicacaoRepositorio repositorio;
    private final PublicacaoConsulta consulta;
    private final PublicadorLinkedin publicador;

    public PublicacaoService(PublicacaoRepositorio repositorio, PublicacaoConsulta consulta,
                             PublicadorLinkedin publicador) {
        this.repositorio = repositorio;
        this.consulta = consulta;
        this.publicador = publicador;
    }

    @Transactional(readOnly = true)
    public List<PublicacaoListada> listar(String usuarioId) {
        return consulta.listarPorUsuario(usuarioId);
    }

    @Transactional(readOnly = true)
    public List<PublicacaoListada> listar(String usuarioId, FiltroPublicacoes filtro) {
        return consulta.pesquisar(usuarioId, filtro);
    }

    @Transactional(readOnly = true)
    public Optional<PublicacaoImagem> buscarImagem(String usuarioId, long publicacaoId) {
        return repositorio.lerImagem(usuarioId, publicacaoId);
    }

    /** Diz se o usuário pode publicar direto no LinkedIn agora. */
    @Transactional(readOnly = true)
    public boolean publicarNoLinkedinDisponivel(String usuarioId) {
        return publicador.disponivel(usuarioId);
    }

    /**
     * Cadastra a publicação conforme o destino. Para PUBLICAR_NO_LINKEDIN, publica primeiro na rede
     * e só então grava, usando o link e o URN que a rede devolver.
     */
    @Transactional
    public Optional<Long> cadastrar(String usuarioId, PedidoCadastroPublicacao cadastro) {
        ConteudoPublicacao conteudo = ConteudoPublicacao.de(
                cadastro.tipo(), cadastro.assunto(), cadastro.url(), cadastro.imagem());
        Destino destino = cadastro.destino() == null ? Destino.SOMENTE_SISTEMA : cadastro.destino();

        return switch (destino) {
            case SOMENTE_SISTEMA -> repositorio.criar(usuarioId,
                    PublicacaoParaSalvarNoSistema.somenteNoSistema(conteudo));
            case JA_NO_LINKEDIN -> repositorio.criar(usuarioId,
                    PublicacaoParaSalvarNoSistema.jaExistenteNoLinkedin(conteudo));
            case PUBLICAR_NO_LINKEDIN -> {
                if (!publicador.disponivel(usuarioId)) {
                    throw new PublicacaoNoLinkedinIndisponivelException(
                            "Não é possível publicar no LinkedIn agora. "
                                    + "Confira se a conta está conectada e com a permissão de publicação.");
                }
                PublicacaoCriadaNoLinkedin criado =
                        publicador.publicar(usuarioId, conteudo.texto().assunto(), conteudo.imagem());
                yield repositorio.criar(usuarioId, PublicacaoParaSalvarNoSistema.publicadaNoLinkedin(
                        conteudo, criado.link(), criado.urn()));
            }
        };
    }

    /**
     * Remove a publicação do sistema e, se ela tiver vínculo com o LinkedIn, também de lá.
     * Falso se a publicação não existir para o usuário. Se o LinkedIn recusar, nada é apagado aqui.
     */
    @Transactional
    public boolean remover(String usuarioId, long publicacaoId) {
        Optional<Publicacao> publicacao = repositorio.buscar(usuarioId, publicacaoId);
        if (publicacao.isEmpty()) {
            return false;
        }
        if (publicacao.get().vinculadaAoLinkedin()) {
            publicador.remover(usuarioId, publicacao.get().urnRede());
        }
        return repositorio.remover(usuarioId, publicacaoId);
    }

    /**
     * Altera o texto e o link salvos aqui. Métricas, origem e vínculo com o LinkedIn não mudam, e o post
     * na rede não é alterado. Falso se a publicação não existir para o usuário.
     */
    @Transactional
    public boolean atualizar(String usuarioId, long publicacaoId, String assunto, String url) {
        TextoPublicacao texto = new TextoPublicacao(assunto, url);
        return repositorio.atualizar(usuarioId, publicacaoId, texto.assunto(), texto.url());
    }
}
