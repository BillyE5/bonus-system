package com.billye5.bonus.slip.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class BonusCalculatorTest {

    private final BonusCalculator calculator = new BonusCalculator();   // 純單元測試：直接 new，不用 Spring

    @Test
    void 一般情況() {
        BigDecimal amount = calculator.calculate(
                new BigDecimal("30000"), new BigDecimal("1.20"), new BigDecimal("1.50"));

        assertThat(amount).isEqualByComparingTo("54000");   // BigDecimal 比大小要用 compareTo，不能用 equals
    }

    @Test
    void 最後才四捨五入() {
        BigDecimal amount = calculator.calculate(
                new BigDecimal("333"), new BigDecimal("1.50"), new BigDecimal("1.50"));

        assertThat(amount).isEqualByComparingTo("749");
    }

    @Test
    void 剛好_5要進位() {
        BigDecimal amount = calculator.calculate(
                new BigDecimal("5"), new BigDecimal("0.50"), new BigDecimal("1.00"));

        assertThat(amount).isEqualByComparingTo("3");
    }

    @Test
    void 績效D係數0() {
        BigDecimal amount = calculator.calculate(
                new BigDecimal("30000"), new BigDecimal("1.20"), new BigDecimal("0.00"));

        assertThat(amount).isEqualByComparingTo("0");
    }

    @Test
    void 負數丟例外() {
        assertThatThrownBy(() -> calculator.calculate(
                new BigDecimal("-1"), new BigDecimal("1.00"), new BigDecimal("1.00")))
        .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void null_丟例外() {
        assertThatThrownBy(() -> calculator.calculate(
                null, new BigDecimal("1.00"), new BigDecimal("1.00")))
        .isInstanceOf(IllegalArgumentException.class);
    }
}
