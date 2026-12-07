package br.com.consultorio.anotacao;

import br.com.consultorio.anotacao.dto.AnotacaoResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper manual de anotações.
 */
@Component
public class AnotacaoMapper {

    /**
     * Converte a entidade para o contrato de resposta.
     *
     * @param anotacao entidade
     * @return DTO de resposta
     */
    public AnotacaoResponse paraResponse(Anotacao anotacao) {
        return new AnotacaoResponse(anotacao.getId(), anotacao.getTexto(), anotacao.getCriadaEm());
    }
}
