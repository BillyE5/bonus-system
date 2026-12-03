package com.billye5.bonus.rule.entity;

import com.billye5.bonus.performance.entity.PerformanceGrade;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RulePerformance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private BonusRule bonusRule;

    @Enumerated(EnumType.STRING)
    private PerformanceGrade grade;

    private BigDecimal coefficient;

    public RulePerformance(BonusRule bonusRule, PerformanceGrade grade, BigDecimal coefficient) {
        this.bonusRule = bonusRule;
        this.grade = grade;
        this.coefficient = coefficient;
    }
}
