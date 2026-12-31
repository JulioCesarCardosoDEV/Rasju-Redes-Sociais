package com.rasju.backend.vagas.interfaces;

import com.rasju.backend.vagas.application.VagasService;
import com.rasju.backend.vagas.domain.Empresa;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/empresas")
public class EmpresaController {

    private final VagasService vagas;
    private final String usuarioDeTeste;

    public EmpresaController(VagasService vagas, @Value("${linkedin.usuario-de-teste}") String usuarioDeTeste) {
        this.vagas = vagas;
        this.usuarioDeTeste = usuarioDeTeste;
    }

    /** Empresas das vagas guardadas do usuário, da que tem mais vagas para a que tem menos. */
    @GetMapping
    public List<Empresa> listar() {
        return vagas.listarEmpresas(usuarioDeTeste);
    }
}
