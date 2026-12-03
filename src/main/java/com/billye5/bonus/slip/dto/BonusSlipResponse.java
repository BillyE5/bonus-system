package com.billye5.bonus.slip.dto;

import com.billye5.bonus.performance.entity.PerformanceGrade;
import com.billye5.bonus.slip.entity.BonusSlip;

import java.math.BigDecimal;

public record BonusSlipResponse(
        Long id,
        Long bonusPeriodId,
        String bonusPeriodName,
        Long employeeId,
        String employeeNo,
        String employeeName,
        String departmentName,
        String jobGradeName,                           // 計算當下的職級（快照）
        PerformanceGrade grade,
        String ruleVersionName,
        BigDecimal baseAmount,
        BigDecimal jobCoefficient,
        BigDecimal performanceCoefficient,
        BigDecimal amount,
        int version) {                                 // 前端修改時要帶回來（樂觀鎖）

    public static BonusSlipResponse from(BonusSlip s) {
        return new BonusSlipResponse(
                s.getId(),
                s.getBonusPeriod().getId(),
                s.getBonusPeriod().getName(),
                s.getEmployee().getId(),
                s.getEmployee().getEmployeeNo(),
                s.getEmployee().getName(),
                s.getEmployee().getDepartment().getName(),
                s.getJobGrade().getName(),
                s.getGrade(),
                s.getBonusRule().getVersionName(),
                s.getBaseAmount(),
                s.getJobCoefficient(),
                s.getPerformanceCoefficient(),
                s.getAmount(),
                s.getVersion());
    }
}
