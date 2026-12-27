package com.rasju.backend.linkedin.infrastructure;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório do Spring Data: o Spring gera a implementação das operações a partir dos nomes dos métodos.
 * Quem usa este repositório é o LinkedinContaRepositorioJpa, e não a aplicação.
 */
public interface LinkedinContaJpaRepository extends JpaRepository<LinkedinContaEntity, UUID> {

    Optional<LinkedinContaEntity> findByUsuarioId(String usuarioId);
}
