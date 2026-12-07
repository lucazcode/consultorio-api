package br.com.consultorio.questionario.aplicado;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório de questionários aplicados a pacientes.
 */
public interface QuestionarioAplicadoRepository extends JpaRepository<QuestionarioAplicado, UUID> {

    @EntityGraph(attributePaths = "itens")
    List<QuestionarioAplicado> findAllByPacienteIdOrderByAplicadoEmDesc(UUID pacienteId);

    @EntityGraph(attributePaths = "itens")
    Optional<QuestionarioAplicado> findByIdAndPacienteId(UUID id, UUID pacienteId);
}
