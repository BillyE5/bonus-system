package com.billye5.bonus.rule.dto;

import com.billye5.bonus.performance.entity.PerformanceGrade;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public record PerformanceCoefficientRequest(
        @NotNull(message = "績效等級必填")
        PerformanceGrade grade,

        @NotNull(message = "係數必填")
        @DecimalMin(value = "0", message = "係數不可為負數")
        @Digits(integer = 3, fraction = 2, message = "係數最多 3 位整數、2 位小數")
        BigDecimal coefficient) {}
