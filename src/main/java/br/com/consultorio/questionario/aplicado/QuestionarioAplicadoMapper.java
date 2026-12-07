package br.com.consultorio.questionario.aplicado;

import br.com.consultorio.questionario.aplicado.dto.ItemAplicadoResponse;
import br.com.consultorio.questionario.aplicado.dto.QuestionarioAplicadoResponse;
import br.com.consultorio.questionario.aplicado.dto.QuestionarioAplicadoResumoResponse;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Mapper manual de questionários aplicados.
 */
@Component
public class QuestionarioAplicadoMapper {

    /**
     * Converte o questionário aplicado completo para o contrato de resposta.
     *
     * @param aplicado entidade com itens acessíveis
     * @return DTO de resposta
     */
    public QuestionarioAplicadoResponse paraResponse(QuestionarioAplicado aplicado) {
        List<ItemAplicadoResponse> respostas = aplicado.getItens().stream()
                .map(this::paraResponse)
                .toList();
        return new QuestionarioAplicadoResponse(
                aplicado.getId(),
                aplicado.getQuestionarioId(),
                aplicado.getTitulo(),
                aplicado.getDescricao(),
                aplicado.getAplicadoEm(),
                respostas);
    }

    /**
     * Converte para o resumo exibido na ficha do paciente (sem carregar as respostas).
     *
     * @param aplicado entidade
     * @return DTO resumido
     */
    public QuestionarioAplicadoResumoResponse paraResumo(QuestionarioAplicado aplicado) {
        return new QuestionarioAplicadoResumoResponse(
                aplicado.getId(),
                aplicado.getTitulo(),
                aplicado.getAplicadoEm());
    }

    private ItemAplicadoResponse paraResponse(ItemAplicado item) {
        return new ItemAplicadoResponse(
                item.getOrdem(),
                item.getEnunciado(),
                item.getTipo(),
                item.isObrigatoria(),
                List.copyOf(item.getOpcoes()),
                item.getRespostaTexto(),
                List.copyOf(item.getOpcoesSelecionadas()));
    }
}
