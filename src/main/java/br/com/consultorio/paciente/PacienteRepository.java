package br.com.consultorio.paciente;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositório de pacientes. Todas as consultas de tenant recebem o profissional autenticado.
 */
public interface PacienteRepository extends JpaRepository<Paciente, UUID> {

    @EntityGraph(attributePaths = {"responsavel", "anotacoes", "questionarios"})
    @Query("""
            select distinct p
              from Paciente p
             where p.id = :id
               and p.profissional.id = :profissionalId
            """)
    Optional<Paciente> buscarCompletoPorIdEProfissional(
            @Param("id") UUID id,
            @Param("profissionalId") UUID profissionalId);

    Optional<Paciente> findByIdAndProfissionalId(UUID id, UUID profissionalId);

    Page<Paciente> findAllByProfissionalId(UUID profissionalId, Pageable pageable);

    Page<Paciente> findByProfissionalIdAndNomeContainingIgnoreCase(
            UUID profissionalId,
            String nome,
            Pageable pageable);

    boolean existsByProfissionalIdAndCpf(UUID profissionalId, String cpf);

    boolean existsByProfissionalIdAndCpfAndIdNot(UUID profissionalId, String cpf, UUID id);
}
