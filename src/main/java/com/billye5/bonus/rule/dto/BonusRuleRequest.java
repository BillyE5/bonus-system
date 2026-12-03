package com.billye5.bonus.rule.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BonusRuleRequest(                        // 一次送出整份規則：主檔＋兩張係數表
        @NotBlank(message = "版本名稱必填")
        @Size(max = 100, message = "版本名稱不可超過 {max} 字")
        String versionName,

        @NotNull(message = "生效日必填")
        LocalDate startDate,

        @NotNull(message = "失效日必填")
        LocalDate endDate,

        @NotNull(message = "獎金基數必填")
        @DecimalMin(value = "0", message = "獎金基數不可為負數")
        @Digits(integer = 10, fraction = 0, message = "獎金基數必須是整數")   // 對應 DECIMAL(10,0)
        BigDecimal baseAmount,

        @NotEmpty(message = "至少要有一個職級係數")
        List<@Valid JobGradeCoefficientRequest> jobGradeCoefficients,   // @Valid：清單裡的每一筆也要驗證

        @NotEmpty(message = "績效係數必填")
        List<@Valid PerformanceCoefficientRequest> performanceCoefficients) {}
