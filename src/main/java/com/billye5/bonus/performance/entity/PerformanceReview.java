package com.billye5.bonus.performance.entity;

import com.billye5.bonus.organization.entity.Employee;
import com.billye5.bonus.period.entity.BonusPeriod;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PerformanceReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private BonusPeriod bonusPeriod;

    @Enumerated(EnumType.STRING)
    private PerformanceGrade grade;

    public PerformanceReview(Employee employee, BonusPeriod bonusPeriod, PerformanceGrade grade) {
        this.employee = employee;
        this.bonusPeriod = bonusPeriod;
        this.grade = grade;
    }

    public void changeGrade(PerformanceGrade grade) {   // 考績可以改；改完要重新計算獎金（4-4）
        this.grade = grade;
    }
}
