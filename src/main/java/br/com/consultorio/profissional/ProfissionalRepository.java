package br.com.consultorio.profissional;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório de profissionais.
 */
public interface ProfissionalRepository extends JpaRepository<Profissional, UUID> {

    Optional<Profissional> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
