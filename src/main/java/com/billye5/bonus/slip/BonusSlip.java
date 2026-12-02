package com.billye5.bonus.slip;

import com.billye5.bonus.organization.entity.Employee;
import com.billye5.bonus.organization.entity.JobGrade;
import com.billye5.bonus.performance.PerformanceGrade;
import com.billye5.bonus.period.BonusPeriod;
import com.billye5.bonus.rule.BonusRule;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BonusSlip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private BonusPeriod bonusPeriod;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private BonusRule bonusRule;

    // 以下是計算當下的快照，之後員工升職或績效修改都不影響舊獎金單
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private JobGrade jobGrade;

    @Enumerated(EnumType.STRING)
    private PerformanceGrade grade;

    private BigDecimal baseAmount;

    private BigDecimal jobCoefficient;

    private BigDecimal performanceCoefficient;

    private BigDecimal amount;

    // Phase 4 做樂觀鎖時再加註解
    private int version;

    public BonusSlip(Employee employee, BonusPeriod bonusPeriod, BonusRule bonusRule,
                     JobGrade jobGrade, PerformanceGrade grade, BigDecimal baseAmount,
                     BigDecimal jobCoefficient, BigDecimal performanceCoefficient, BigDecimal amount) {
        this.employee = employee;
        this.bonusPeriod = bonusPeriod;
        this.bonusRule = bonusRule;
        this.jobGrade = jobGrade;
        this.grade = grade;
        this.baseAmount = baseAmount;
        this.jobCoefficient = jobCoefficient;
        this.performanceCoefficient = performanceCoefficient;
        this.amount = amount;
    }
}
