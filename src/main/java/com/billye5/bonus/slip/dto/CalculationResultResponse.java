package com.billye5.bonus.slip.dto;

import java.math.BigDecimal;
import java.util.List;

public record CalculationResultResponse(               // 批次計算的結果摘要
        Long bonusPeriodId,
        String bonusPeriodName,
        String ruleVersionName,
        int calculatedCount,
        BigDecimal totalAmount,
        List<Skipped> skipped) {                       // 沒算到的人和原因，讓 HR 知道要補什麼

    public record Skipped(String employeeNo, String employeeName, String reason) {}
}
