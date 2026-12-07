package br.com.consultorio.common.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TelefoneUtilsTest {

    @Test
    void deveNormalizarMascaraECodigoDoPais() {
        assertThat(TelefoneUtils.normalizar("(11) 98765-4321")).isEqualTo("11987654321");
        assertThat(TelefoneUtils.normalizar("+55 (11) 98765-4321")).isEqualTo("11987654321");
        assertThat(TelefoneUtils.normalizar("55 11 3456-7890")).isEqualTo("1134567890");
    }

    @Test
    void deveValidarSomenteDezOuOnzeDigitos() {
        assertThat(TelefoneUtils.isValid("(11) 3456-7890")).isTrue();
        assertThat(TelefoneUtils.isValid("(11) 98765-4321")).isTrue();
        assertThat(TelefoneUtils.isValid("123")).isFalse();
        assertThat(TelefoneUtils.isValid("119876543210")).isFalse();
    }
}
