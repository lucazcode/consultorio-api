package br.com.consultorio.questionario;

/**
 * Tipos de pergunta disponíveis na criação do questionário, no estilo de um formulário.
 */
public enum TipoPergunta {

    /** Caixa de resposta em texto livre. */
    TEXTO,

    /** Várias alternativas, das quais somente uma pode ser escolhida. */
    MULTIPLA_ESCOLHA,

    /** Várias alternativas, das quais uma ou mais podem ser marcadas. */
    CAIXAS_SELECAO;

    /**
     * Indica se a pergunta é respondida escolhendo alternativas.
     *
     * @return {@code true} para múltipla escolha e caixas de seleção
     */
    public boolean ehDeEscolha() {
        return this != TEXTO;
    }
}
