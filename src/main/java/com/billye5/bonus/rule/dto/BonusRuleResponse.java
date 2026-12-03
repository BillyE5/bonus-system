package com.billye5.bonus.rule.dto;

import com.billye5.bonus.performance.entity.PerformanceGrade;
import com.billye5.bonus.rule.entity.BonusRule;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public record BonusRuleResponse(                       // 單筆用：含係數明細
        Long id,
        String versionName,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal baseAmount,
        List<JobGradeCoefficient> jobGradeCoefficients,
        List<PerformanceCoefficient> performanceCoefficients) {

    public record JobGradeCoefficient(Long jobGradeId, String jobGradeName, BigDecimal coefficient) {}

    public record PerformanceCoefficient(PerformanceGrade grade, BigDecimal coefficient) {}

    public static BonusRuleResponse from(BonusRule r) {
        return new BonusRuleResponse(
                r.getId(), r.getVersionName(), r.getStartDate(), r.getEndDate(), r.getBaseAmount(),
                r.getJobGradeCoefficients().stream()
                        .map(c -> new JobGradeCoefficient(
                                c.getJobGrade().getId(), c.getJobGrade().getName(), c.getCoefficient()))
                        .sorted(Comparator.comparing(JobGradeCoefficient::jobGradeId))
                        .toList(),
                r.getPerformanceCoefficients().stream()
                        .map(c -> new PerformanceCoefficient(c.getGrade(), c.getCoefficient()))
                        .sorted(Comparator.comparing(PerformanceCoefficient::grade))   // enum 依宣告順序 A→D
                        .toList());
    }
}
