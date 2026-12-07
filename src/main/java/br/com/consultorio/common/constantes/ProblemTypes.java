package br.com.consultorio.common.constantes;

/**
 * URIs de tipo dos problemas retornados no formato RFC 7807.
 */
public final class ProblemTypes {

    private static final String BASE = "https://consultorio.local/errors/";

    public static final String DADOS_INVALIDOS = BASE + "dados-invalidos";
    public static final String REQUISICAO_INVALIDA = BASE + "requisicao-invalida";
    public static final String NAO_AUTENTICADO = BASE + "nao-autenticado";
    public static final String ACESSO_NEGADO = BASE + "acesso-negado";
    public static final String NAO_ENCONTRADO = BASE + "nao-encontrado";
    public static final String CONFLITO = BASE + "conflito";
    public static final String MUITAS_TENTATIVAS = BASE + "muitas-tentativas";
    public static final String ERRO_INTERNO = BASE + "erro-interno";

    private ProblemTypes() {
    }
}
