package com.billye5.bonus.performance.dto;

import com.billye5.bonus.performance.entity.PerformanceGrade;
import com.billye5.bonus.performance.entity.PerformanceReview;

public record PerformanceReviewResponse(
        Long id,
        Long employeeId,
        String employeeNo,
        String employeeName,
        Long bonusPeriodId,
        String bonusPeriodName,
        PerformanceGrade grade) {

    public static PerformanceReviewResponse from(PerformanceReview r) {
        return new PerformanceReviewResponse(
                r.getId(),
                r.getEmployee().getId(),
                r.getEmployee().getEmployeeNo(),
                r.getEmployee().getName(),
                r.getBonusPeriod().getId(),
                r.getBonusPeriod().getName(),
                r.getGrade());
    }
}
