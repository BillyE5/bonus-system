package com.billye5.bonus.rule.entity;

import com.billye5.bonus.organization.entity.JobGrade;
import com.billye5.bonus.performance.entity.PerformanceGrade;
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
    // cascade = PERSIST：存規則時，一起存底下的係數（係數不會單獨存在）
    @OneToMany(mappedBy = "bonusRule", cascade = CascadeType.PERSIST)
    private List<RuleJobGrade> jobGradeCoefficients = new ArrayList<>();

    @OneToMany(mappedBy = "bonusRule", cascade = CascadeType.PERSIST)
    private List<RulePerformance> performanceCoefficients = new ArrayList<>();

    public BonusRule(String versionName, LocalDate startDate, LocalDate endDate, BigDecimal baseAmount) {
        this.versionName = versionName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.baseAmount = baseAmount;
    }

    // 雙向關聯：兩邊都要設定。子表的 bonusRule 才是真正寫進資料庫外鍵的那一邊
    public void addJobGradeCoefficient(JobGrade jobGrade, BigDecimal coefficient) {
        jobGradeCoefficients.add(new RuleJobGrade(this, jobGrade, coefficient));
    }

    public void addPerformanceCoefficient(PerformanceGrade grade, BigDecimal coefficient) {
        performanceCoefficients.add(new RulePerformance(this, grade, coefficient));
    }
}
