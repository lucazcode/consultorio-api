package br.com.consultorio.common.util;

import br.com.consultorio.common.constantes.RegrasNegocio;
import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

/**
 * Utilitário puro para cálculo de idade e maioridade.
 */
public final class IdadeUtils {

    private IdadeUtils() {
    }

    /**
     * Calcula a idade em anos completos na data de referência.
     *
     * @param dataNascimento data de nascimento
     * @param dataReferencia data usada como "hoje"
     * @return idade em anos completos
     * @throws IllegalArgumentException quando alguma data é nula ou o nascimento é futuro
     */
    public static int calcularIdade(LocalDate dataNascimento, LocalDate dataReferencia) {
        Objects.requireNonNull(dataNascimento, "dataNascimento é obrigatória");
        Objects.requireNonNull(dataReferencia, "dataReferencia é obrigatória");
        if (dataNascimento.isAfter(dataReferencia)) {
            throw new IllegalArgumentException("A data de nascimento não pode ser futura.");
        }
        return Period.between(dataNascimento, dataReferencia).getYears();
    }

    /**
     * Indica se a pessoa é menor de idade na data de referência.
     *
     * @param dataNascimento data de nascimento
     * @param dataReferencia data usada como "hoje"
     * @return {@code true} quando a idade é menor que 18 anos
     */
    public static boolean ehMenorDeIdade(LocalDate dataNascimento, LocalDate dataReferencia) {
        return calcularIdade(dataNascimento, dataReferencia) < RegrasNegocio.IDADE_MAIORIDADE;
    }

    /**
     * Indica se a pessoa é maior de idade na data de referência.
     *
     * @param dataNascimento data de nascimento
     * @param dataReferencia data usada como "hoje"
     * @return {@code true} quando a idade é maior ou igual a 18 anos
     */
    public static boolean ehMaiorDeIdade(LocalDate dataNascimento, LocalDate dataReferencia) {
        return !ehMenorDeIdade(dataNascimento, dataReferencia);
    }
}
