package br.com.consultorio.common.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class IdadeUtilsTest {

    @Test
    void deveCalcularIdadeEmAnosCompletos() {
        LocalDate nascimento = LocalDate.of(1992, 5, 10);
        assertThat(IdadeUtils.calcularIdade(nascimento, LocalDate.of(2026, 5, 9))).isEqualTo(33);
        assertThat(IdadeUtils.calcularIdade(nascimento, LocalDate.of(2026, 5, 10))).isEqualTo(34);
    }

    @Test
    void deveIdentificarMaioridadeNoDiaDoAniversario() {
        LocalDate nascimento = LocalDate.of(2008, 5, 10);
        assertThat(IdadeUtils.ehMenorDeIdade(nascimento, LocalDate.of(2026, 5, 9))).isTrue();
        assertThat(IdadeUtils.ehMenorDeIdade(nascimento, LocalDate.of(2026, 5, 10))).isFalse();
        assertThat(IdadeUtils.ehMaiorDeIdade(nascimento, LocalDate.of(2026, 5, 10))).isTrue();
    }

    @Test
    void deveRejeitarDataFuturaENula() {
        LocalDate hoje = LocalDate.of(2026, 5, 10);
        assertThatThrownBy(() -> IdadeUtils.calcularIdade(hoje.plusDays(1), hoje))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("futura");
        assertThatThrownBy(() -> IdadeUtils.calcularIdade(null, hoje))
                .isInstanceOf(NullPointerException.class);
    }
}
