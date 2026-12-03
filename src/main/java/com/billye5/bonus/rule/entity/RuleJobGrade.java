package com.billye5.bonus.rule.entity;

import com.billye5.bonus.organization.entity.JobGrade;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RuleJobGrade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private BonusRule bonusRule;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private JobGrade jobGrade;

    private BigDecimal coefficient;

    public RuleJobGrade(BonusRule bonusRule, JobGrade jobGrade, BigDecimal coefficient) {
        this.bonusRule = bonusRule;
        this.jobGrade = jobGrade;
        this.coefficient = coefficient;
    }
}
