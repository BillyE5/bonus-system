package com.billye5.bonus.period.dto;

import com.billye5.bonus.period.entity.BonusPeriod;

import java.time.LocalDate;

public record BonusPeriodResponse(Long id, String name, LocalDate startDate, LocalDate endDate) {

    public static BonusPeriodResponse from(BonusPeriod p) {
        return new BonusPeriodResponse(p.getId(), p.getName(), p.getStartDate(), p.getEndDate());
    }
}
