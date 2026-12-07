package br.com.consultorio.questionario;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório de modelos de questionário. Toda consulta é restrita ao profissional dono.
 */
public interface QuestionarioRepository extends JpaRepository<Questionario, UUID> {

    @EntityGraph(attributePaths = "perguntas")
    List<Questionario> findAllByProfissionalIdOrderByCriadoEmDesc(UUID profissionalId);

    Optional<Questionario> findByIdAndProfissionalId(UUID id, UUID profissionalId);
}
