package br.com.consultorio.common.constantes;

/**
 * Constantes de roteamento da API.
 */
public final class ApiConstants {

    public static final String PREFIXO_API = "/api/v1";
    public static final String AUTH = PREFIXO_API + "/auth";
    public static final String PACIENTES = PREFIXO_API + "/pacientes";
    public static final String ANOTACOES = "/anotacoes";
    public static final String QUESTIONARIOS = "/questionarios";
    public static final String QUESTIONARIOS_MODELOS = PREFIXO_API + QUESTIONARIOS;

    private ApiConstants() {
    }
}
