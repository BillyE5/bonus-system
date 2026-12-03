package com.billye5.bonus.performance.dto;

import com.billye5.bonus.performance.entity.PerformanceGrade;

import jakarta.validation.constraints.NotNull;

public record PerformanceReviewRequest(
        @NotNull(message = "員工必填")
        Long employeeId,

        @NotNull(message = "獎金期間必填")
        Long bonusPeriodId,

        @NotNull(message = "績效等級必填")
        PerformanceGrade grade) {}                     // JSON 送 "A"～"D"，其他值會變成 400 JSON 格式錯誤
