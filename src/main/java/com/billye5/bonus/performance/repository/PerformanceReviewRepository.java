package com.billye5.bonus.performance.repository;

import com.billye5.bonus.performance.entity.PerformanceReview;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PerformanceReviewRepository extends JpaRepository<PerformanceReview, Long> {

    boolean existsByEmployeeIdAndBonusPeriodId(Long employeeId, Long bonusPeriodId);

    // 某期間的全部考績：回傳時要顯示員工編號、姓名、期間名稱 → JOIN FETCH 一次拿完
    @Query("""
            SELECT r FROM PerformanceReview r
            JOIN FETCH r.employee e
            JOIN FETCH r.bonusPeriod p
            WHERE p.id = :periodId
            ORDER BY e.employeeNo
            """)
    List<PerformanceReview> findByPeriodId(Long periodId);

    @Query("""
            SELECT r FROM PerformanceReview r
            JOIN FETCH r.employee
            JOIN FETCH r.bonusPeriod
            WHERE r.id = :id
            """)
    Optional<PerformanceReview> findDetailById(Long id);
}
