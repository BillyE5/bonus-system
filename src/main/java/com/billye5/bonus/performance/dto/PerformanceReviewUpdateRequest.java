package com.billye5.bonus.performance.dto;

import com.billye5.bonus.performance.entity.PerformanceGrade;

import jakarta.validation.constraints.NotNull;

public record PerformanceReviewUpdateRequest(          // 修改只能改等級；員工、期間不能換（要換就刪掉重建）
        @NotNull(message = "績效等級必填")
        PerformanceGrade grade) {}
