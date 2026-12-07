package br.com.consultorio.anotacao;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório de anotações.
 */
public interface AnotacaoRepository extends JpaRepository<Anotacao, UUID> {

    List<Anotacao> findAllByPacienteIdOrderByCriadaEmDesc(UUID pacienteId);
}
