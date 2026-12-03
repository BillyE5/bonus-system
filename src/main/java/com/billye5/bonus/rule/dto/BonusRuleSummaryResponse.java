package com.billye5.bonus.rule.dto;

import com.billye5.bonus.rule.entity.BonusRule;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BonusRuleSummaryResponse(               // 列表用：不含係數明細，避免列表也去查子表
        Long id, String versionName, LocalDate startDate, LocalDate endDate, BigDecimal baseAmount) {

    public static BonusRuleSummaryResponse from(BonusRule r) {
        return new BonusRuleSummaryResponse(
                r.getId(), r.getVersionName(), r.getStartDate(), r.getEndDate(), r.getBaseAmount());
    }
}
