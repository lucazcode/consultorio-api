package br.com.consultorio.common.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CpfUtilsTest {

    @Test
    void deveAceitarCpfValidoComMascaraESemMascara() {
        assertThat(CpfUtils.isValid("018.464.112-89")).isTrue();
        assertThat(CpfUtils.isValid("01846411289")).isTrue();
    }

    @Test
    void deveRejeitarSequenciasRepetidas() {
        assertThat(CpfUtils.isValid("111.111.111-11")).isFalse();
        assertThat(CpfUtils.isValid("00000000000")).isFalse();
    }

    @Test
    void deveRejeitarCpfComDigitoVerificadorInvalido() {
        assertThat(CpfUtils.isValid("018.464.112-88")).isFalse();
        assertThat(CpfUtils.isValid("12345678900")).isFalse();
    }

    @Test
    void deveRejeitarTamanhoInvalido() {
        assertThat(CpfUtils.isValid("123")).isFalse();
        assertThat(CpfUtils.isValid("018464112890")).isFalse();
        assertThat(CpfUtils.isValid(null)).isFalse();
    }

    @Test
    void deveNormalizarSomenteDigitos() {
        assertThat(CpfUtils.normalizar("018.464.112-89")).isEqualTo("01846411289");
        assertThat(CpfUtils.normalizar(null)).isEmpty();
    }
}
