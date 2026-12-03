package com.billye5.bonus.rule.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public record JobGradeCoefficientRequest(
        @NotNull(message = "職級必填")
        Long jobGradeId,

        @NotNull(message = "係數必填")
        @DecimalMin(value = "0", message = "係數不可為負數")
        @Digits(integer = 3, fraction = 2, message = "係數最多 3 位整數、2 位小數")   // 對應 DECIMAL(5,2)
        BigDecimal coefficient) {}
