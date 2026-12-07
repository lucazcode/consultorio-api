package br.com.consultorio.questionario;

import br.com.consultorio.questionario.dto.PerguntaResponse;
import br.com.consultorio.questionario.dto.QuestionarioResponse;
import br.com.consultorio.questionario.dto.QuestionarioResumoResponse;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Mapper manual de modelos de questionário.
 */
@Component
public class QuestionarioMapper {

    /**
     * Converte o modelo completo para o contrato de resposta.
     *
     * @param questionario entidade com perguntas e alternativas acessíveis
     * @return DTO de resposta
     */
    public QuestionarioResponse paraResponse(Questionario questionario) {
        List<PerguntaResponse> perguntas = questionario.getPerguntas().stream()
                .map(this::paraResponse)
                .toList();
        return new QuestionarioResponse(
                questionario.getId(),
                questionario.getTitulo(),
                questionario.getDescricao(),
                questionario.getCriadoEm(),
                perguntas);
    }

    /**
     * Converte o modelo para o item resumido da listagem.
     *
     * @param questionario entidade com perguntas acessíveis
     * @return DTO resumido
     */
    public QuestionarioResumoResponse paraResumo(Questionario questionario) {
        return new QuestionarioResumoResponse(
                questionario.getId(),
                questionario.getTitulo(),
                questionario.getDescricao(),
                questionario.getPerguntas().size(),
                questionario.getCriadoEm());
    }

    private PerguntaResponse paraResponse(Pergunta pergunta) {
        return new PerguntaResponse(
                pergunta.getId(),
                pergunta.getOrdem(),
                pergunta.getEnunciado(),
                pergunta.getTipo(),
                pergunta.isObrigatoria(),
                List.copyOf(pergunta.getOpcoes()));
    }
}
