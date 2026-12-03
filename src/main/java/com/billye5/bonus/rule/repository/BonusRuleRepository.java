package com.billye5.bonus.rule.repository;

import com.billye5.bonus.rule.entity.BonusRule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BonusRuleRepository extends JpaRepository<BonusRule, Long> {

    boolean existsByVersionName(String versionName);

    // 查單筆規則＋職級係數＋職級名稱，一次 JOIN 拿完，避免每個係數再查一次職級（N+1）
    // 注意：只 FETCH 一個 List。兩個 List 同時 JOIN FETCH 會丟 MultipleBagFetchException
    //       績效係數留給延遲載入，多 1 條 SQL，但它不會再往下查別的表
    @Query("""
            SELECT r FROM BonusRule r
            LEFT JOIN FETCH r.jobGradeCoefficients jc
            LEFT JOIN FETCH jc.jobGrade
            WHERE r.id = :id
            """)
    Optional<BonusRule> findDetailById(Long id);

    // 兩段期間「有交集」的判斷：A 開始 <= B 結束 且 A 結束 >= B 開始
    //   規則A  |-------|
    //   規則B        |-------|     ← 有重疊
    @Query("""
            SELECT COUNT(r) > 0 FROM BonusRule r
            WHERE r.startDate <= :endDate AND r.endDate >= :startDate
            """)
    boolean existsOverlapping(LocalDate startDate, LocalDate endDate);

    // 找「完整涵蓋」這段期間的規則：規則開始 <= 期間開始 且 規則結束 >= 期間結束
    @Query("""
            SELECT r FROM BonusRule r
            WHERE r.startDate <= :startDate AND r.endDate >= :endDate
            """)
    List<BonusRule> findCovering(LocalDate startDate, LocalDate endDate);
}
