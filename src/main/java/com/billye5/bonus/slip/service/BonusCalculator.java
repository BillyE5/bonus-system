package com.billye5.bonus.slip.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

/**
 * 獎金計算公式：獎金 = 基數 × 職級係數 × 績效係數
 * 純計算，不碰資料庫，所以可以用單元測試把所有情境測完。
 */
@Component
public class BonusCalculator {

    public BigDecimal calculate(BigDecimal baseAmount, BigDecimal jobCoefficient, BigDecimal performanceCoefficient) {
        if (isNullOrNegative(baseAmount) || isNullOrNegative(jobCoefficient) || isNullOrNegative(performanceCoefficient)) {
            throw new IllegalArgumentException("基數、職級係數、績效係數 有為空或是負數");
        }
        BigDecimal temp = baseAmount.multiply(jobCoefficient).multiply(performanceCoefficient);
        return temp.setScale(0, RoundingMode.HALF_UP);

    }

    private static boolean isNullOrNegative(BigDecimal value) {
        return value == null || value.compareTo(BigDecimal.ZERO) < 0;
    }
}
