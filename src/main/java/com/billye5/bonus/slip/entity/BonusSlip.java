package com.billye5.bonus.slip.entity;

import com.billye5.bonus.organization.entity.Employee;
import com.billye5.bonus.organization.entity.JobGrade;
import com.billye5.bonus.performance.entity.PerformanceGrade;
import com.billye5.bonus.period.entity.BonusPeriod;
import com.billye5.bonus.rule.entity.BonusRule;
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

    // 樂觀鎖：每次 UPDATE 時 Hibernate 自動做
    //   UPDATE bonus_slip SET ..., version = 舊值+1 WHERE id = ? AND version = 舊值
    // 更新 0 筆 = 有人先改過 → 丟 ObjectOptimisticLockingFailureException → 409
    @Version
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

    // 重新計算：規則、職級、考績可能都變了，快照整份換掉
    public void recalculate(BonusRule bonusRule, JobGrade jobGrade, PerformanceGrade grade,
                            BigDecimal baseAmount, BigDecimal jobCoefficient,
                            BigDecimal performanceCoefficient, BigDecimal amount) {
        this.bonusRule = bonusRule;
        this.jobGrade = jobGrade;
        this.grade = grade;
        this.baseAmount = baseAmount;
        this.jobCoefficient = jobCoefficient;
        this.performanceCoefficient = performanceCoefficient;
        this.amount = amount;
    }

    public void adjustAmount(BigDecimal amount) {          // HR 手動調整金額（例如特殊加給）
        this.amount = amount;
    }
}
