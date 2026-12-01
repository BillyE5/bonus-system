package com.billye5.bonus.rule;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BonusRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String versionName;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal baseAmount;

    // 反向查詢用：bonus_rule 表沒有這個欄位，外鍵在子表
    @OneToMany(mappedBy = "bonusRule")
    private List<RuleJobGrade> jobGradeCoefficients = new ArrayList<>();

    @OneToMany(mappedBy = "bonusRule")
    private List<RulePerformance> performanceCoefficients = new ArrayList<>();

    public BonusRule(String versionName, LocalDate startDate, LocalDate endDate, BigDecimal baseAmount) {
        this.versionName = versionName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.baseAmount = baseAmount;
    }
}
