package br.com.consultorio.common.util;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Utilitários puros de normalização textual.
 */
public final class TextoUtils {

    private static final Pattern NAO_DIGITOS = Pattern.compile("\\D+");
    private static final Pattern ESPACOS = Pattern.compile("\\s+");

    private TextoUtils() {
    }

    /**
     * Mantém somente os dígitos de um texto.
     *
     * @param valor texto de entrada, possivelmente nulo
     * @return somente dígitos, ou string vazia quando a entrada é nula
     */
    public static String somenteDigitos(String valor) {
        if (valor == null) {
            return "";
        }
        return NAO_DIGITOS.matcher(valor).replaceAll("");
    }

    /**
     * Remove espaços nas extremidades e converte texto em branco para {@code null}.
     *
     * @param valor texto de entrada
     * @return texto normalizado ou {@code null}
     */
    public static String trimParaNulo(String valor) {
        if (valor == null) {
            return null;
        }
        String normalizado = valor.trim();
        return normalizado.isEmpty() ? null : normalizado;
    }

    /**
     * Normaliza espaços internos e das extremidades.
     *
     * @param valor texto de entrada
     * @return texto com espaços simples ou {@code null}
     */
    public static String normalizarEspacos(String valor) {
        String semExtremidades = trimParaNulo(valor);
        if (semExtremidades == null) {
            return null;
        }
        return ESPACOS.matcher(semExtremidades).replaceAll(" ");
    }

    /**
     * Normaliza e-mail para comparação e armazenamento.
     *
     * @param email e-mail de entrada
     * @return e-mail em minúsculas, sem espaços, ou {@code null}
     */
    public static String normalizarEmail(String email) {
        String normalizado = trimParaNulo(email);
        return normalizado == null ? null : normalizado.toLowerCase(Locale.ROOT);
    }
}
