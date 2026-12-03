package com.billye5.bonus.period.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BonusPeriodRequest(
        @NotBlank(message = "期間名稱必填")
        @Size(max = 100, message = "期間名稱不可超過 {max} 字")
        String name,

        @NotNull(message = "開始日必填")
        LocalDate startDate,

        @NotNull(message = "結束日必填")
        LocalDate endDate) {}
