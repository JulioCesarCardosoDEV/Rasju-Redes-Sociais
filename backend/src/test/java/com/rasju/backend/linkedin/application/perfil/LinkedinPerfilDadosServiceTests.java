package com.rasju.backend.linkedin.application.perfil;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.rasju.backend.linkedin.application.conexao.LinkedinConexaoService;
import com.rasju.backend.linkedin.application.perfil.LinkedinPerfilDadosConsulta.LinkedinFotoPerfil;
import com.rasju.backend.linkedin.domain.LinkedinConta;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LinkedinPerfilDadosServiceTests {

    @Mock
    LinkedinConexaoService conexao;

    @Mock
    LinkedinPerfilDadosConsulta consulta;

    @InjectMocks
    LinkedinPerfilDadosService servico;

    @Test
    void semContaConectadaNaoLeOPerfilNemAFoto() {
        when(conexao.buscarConta("usuario")).thenReturn(Optional.empty());

        assertThat(servico.buscar("usuario")).isEmpty();
        assertThat(servico.buscarFoto("usuario")).isEmpty();
        verifyNoInteractions(consulta);
    }

    @Test
    void comContaConectadaEntregaOPerfilEAFotoDela() {
        Instant agora = Instant.now();
        LinkedinConta conta = LinkedinConta.conectar("usuario", "membro", null, null, null,
                "token", agora.plusSeconds(60), agora);
        LinkedinPerfilDadosImportados resumo = new LinkedinPerfilDadosImportados("Dev", "Curitiba",
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of());
        LinkedinFotoPerfil foto = new LinkedinFotoPerfil("image/png", new byte[] {1});
        when(conexao.buscarConta("usuario")).thenReturn(Optional.of(conta));
        when(consulta.ler(conta.id())).thenReturn(Optional.of(resumo));
        when(consulta.lerFoto(conta.id())).thenReturn(Optional.of(foto));

        assertThat(servico.buscar("usuario")).containsSame(resumo);
        assertThat(servico.buscarFoto("usuario")).containsSame(foto);
    }
}
