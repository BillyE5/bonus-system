package com.billye5.bonus.slip.repository;

import com.billye5.bonus.slip.entity.BonusSlip;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BonusSlipRepository extends JpaRepository<BonusSlip, Long> {

    List<BonusSlip> findByBonusPeriodId(Long bonusPeriodId);   // 重算時找已存在的獎金單

    // 查詢顯示用：員工、部門、職級、規則、期間一次 JOIN 拿完
    @Query("""
            SELECT s FROM BonusSlip s
            JOIN FETCH s.employee e
            JOIN FETCH e.department
            JOIN FETCH s.jobGrade
            JOIN FETCH s.bonusRule
            JOIN FETCH s.bonusPeriod p
            WHERE p.id = :periodId
            ORDER BY e.employeeNo
            """)
    List<BonusSlip> findDetailsByPeriodId(Long periodId);

    @Query("""
            SELECT s FROM BonusSlip s
            JOIN FETCH s.employee e
            JOIN FETCH e.department
            JOIN FETCH s.jobGrade
            JOIN FETCH s.bonusRule
            JOIN FETCH s.bonusPeriod p
            WHERE e.id = :employeeId
            ORDER BY p.startDate DESC
            """)
    List<BonusSlip> findDetailsByEmployeeId(Long employeeId);   // 員工查自己的（新到舊）

    @Query("""
            SELECT s FROM BonusSlip s
            JOIN FETCH s.employee e
            JOIN FETCH e.department
            JOIN FETCH s.jobGrade
            JOIN FETCH s.bonusRule
            JOIN FETCH s.bonusPeriod
            WHERE s.id = :id
            """)
    Optional<BonusSlip> findDetailById(Long id);
}
