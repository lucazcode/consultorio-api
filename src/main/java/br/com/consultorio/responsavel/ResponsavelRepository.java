package br.com.consultorio.responsavel;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório de responsáveis. O ciclo de vida é controlado pelo paciente.
 */
public interface ResponsavelRepository extends JpaRepository<Responsavel, UUID> {
}
