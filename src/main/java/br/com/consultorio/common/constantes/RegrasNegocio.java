package br.com.consultorio.common.constantes;

/**
 * Constantes de regras de negócio compartilhadas pela aplicação.
 */
public final class RegrasNegocio {

    public static final int IDADE_MAIORIDADE = 18;
    public static final int TAMANHO_CPF = 11;
    public static final int TAMANHO_TELEFONE_MINIMO = 10;
    public static final int TAMANHO_TELEFONE_MAXIMO = 11;
    public static final int TAMANHO_MAXIMO_NOME = 150;
    public static final int TAMANHO_MAXIMO_RG = 20;
    public static final int TAMANHO_MAXIMO_ENDERECO = 255;
    public static final int TAMANHO_MAXIMO_EMAIL = 150;
    public static final int TAMANHO_MAXIMO_TITULO = 150;
    public static final int TAMANHO_MAXIMO_DETALHES = 4000;
    public static final int TAMANHO_MAXIMO_MOTIVO_CONSULTA = 5000;
    public static final int TAMANHO_MAXIMO_DESCRICAO_QUESTIONARIO = 2000;
    public static final int TAMANHO_MAXIMO_ENUNCIADO = 500;
    public static final int TAMANHO_MAXIMO_ALTERNATIVA = 200;
    public static final int TAMANHO_MAXIMO_RESPOSTA_TEXTO = 5000;
    public static final int MAXIMO_PERGUNTAS_QUESTIONARIO = 50;
    public static final int MAXIMO_ALTERNATIVAS_PERGUNTA = 20;
    public static final int MINIMO_ALTERNATIVAS_ESCOLHA = 2;
    public static final String CODIGO_PAIS_BRASIL = "55";

    private RegrasNegocio() {
    }
}
