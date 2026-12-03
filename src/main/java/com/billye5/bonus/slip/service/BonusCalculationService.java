package com.billye5.bonus.slip.service;

import com.billye5.bonus.organization.entity.Employee;
import com.billye5.bonus.organization.entity.EmployeeStatus;
import com.billye5.bonus.organization.repository.EmployeeRepository;
import com.billye5.bonus.performance.entity.PerformanceGrade;
import com.billye5.bonus.performance.entity.PerformanceReview;
import com.billye5.bonus.performance.repository.PerformanceReviewRepository;
import com.billye5.bonus.period.entity.BonusPeriod;
import com.billye5.bonus.period.service.BonusPeriodService;
import com.billye5.bonus.rule.entity.BonusRule;
import com.billye5.bonus.rule.entity.RuleJobGrade;
import com.billye5.bonus.rule.entity.RulePerformance;
import com.billye5.bonus.rule.service.BonusRuleService;
import com.billye5.bonus.slip.dto.CalculationResultResponse;
import com.billye5.bonus.slip.dto.CalculationResultResponse.Skipped;
import com.billye5.bonus.slip.entity.BonusSlip;
import com.billye5.bonus.slip.repository.BonusSlipRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 批次計算某期間全部在職員工的獎金。
 *
 * 流程：期間 → 找規則 → 一次撈齊所有資料放進 Map → 迴圈逐人計算 → 新增或更新獎金單
 * 整個方法是一個交易：中間任何一步丟例外，全部回滾，不會只算一半。
 */
@Service
public class BonusCalculationService {

    private final BonusPeriodService bonusPeriodService;
    private final BonusRuleService bonusRuleService;
    private final EmployeeRepository employeeRepository;
    private final PerformanceReviewRepository performanceReviewRepository;
    private final BonusSlipRepository bonusSlipRepository;
    private final BonusCalculator bonusCalculator;

    public BonusCalculationService(BonusPeriodService bonusPeriodService,
                                   BonusRuleService bonusRuleService,
                                   EmployeeRepository employeeRepository,
                                   PerformanceReviewRepository performanceReviewRepository,
                                   BonusSlipRepository bonusSlipRepository,
                                   BonusCalculator bonusCalculator) {
        this.bonusPeriodService = bonusPeriodService;
        this.bonusRuleService = bonusRuleService;
        this.employeeRepository = employeeRepository;
        this.performanceReviewRepository = performanceReviewRepository;
        this.bonusSlipRepository = bonusSlipRepository;
        this.bonusCalculator = bonusCalculator;
    }

    @Transactional
    public CalculationResultResponse calculate(Long periodId) {
        BonusPeriod period = bonusPeriodService.getById(periodId);
        BonusRule rule = bonusRuleService.findApplicableRule(period);     // 找不到或重疊 → 409

        // ① 迴圈前先把資料一次撈齊、轉成 Map；迴圈裡只查 Map，不查資料庫（避免 N+1）
        Map<Long, BigDecimal> jobCoefficients = rule.getJobGradeCoefficients().stream()
                .collect(Collectors.toMap(c -> c.getJobGrade().getId(), RuleJobGrade::getCoefficient));
        Map<PerformanceGrade, BigDecimal> performanceCoefficients = rule.getPerformanceCoefficients().stream()
                .collect(Collectors.toMap(RulePerformance::getGrade, RulePerformance::getCoefficient));
        Map<Long, PerformanceGrade> gradeByEmployee = performanceReviewRepository.findByPeriodId(periodId).stream()
                .collect(Collectors.toMap(r -> r.getEmployee().getId(), PerformanceReview::getGrade));
        Map<Long, BonusSlip> existingSlips = bonusSlipRepository.findByBonusPeriodId(periodId).stream()
                .collect(Collectors.toMap(s -> s.getEmployee().getId(), Function.identity()));

        List<Employee> employees = employeeRepository.findAllWithJobGradeByStatus(EmployeeStatus.ACTIVE);

        // ② 逐人計算
        List<Skipped> skipped = new ArrayList<>();
        List<BonusSlip> newSlips = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int count = 0;

        for (Employee e : employees) {
            PerformanceGrade grade = gradeByEmployee.get(e.getId());
            if (grade == null) {
                skipped.add(new Skipped(e.getEmployeeNo(), e.getName(), "沒有考績"));
                continue;
            }
            BigDecimal jobCoefficient = jobCoefficients.get(e.getJobGrade().getId());
            if (jobCoefficient == null) {
                skipped.add(new Skipped(e.getEmployeeNo(), e.getName(),
                        "規則「" + rule.getVersionName() + "」沒有職級「" + e.getJobGrade().getName() + "」的係數"));
                continue;
            }
            BigDecimal performanceCoefficient = performanceCoefficients.get(grade);   // 新增規則時已確保 A–D 都有
            BigDecimal amount = bonusCalculator.calculate(rule.getBaseAmount(), jobCoefficient, performanceCoefficient);

            // ③ 重算：已經有獎金單就更新（version 會 +1），沒有才新增；不會產生兩張
            BonusSlip slip = existingSlips.get(e.getId());
            if (slip == null) {
                newSlips.add(new BonusSlip(e, period, rule, e.getJobGrade(), grade,
                        rule.getBaseAmount(), jobCoefficient, performanceCoefficient, amount));
            } else {
                slip.recalculate(rule, e.getJobGrade(), grade,
                        rule.getBaseAmount(), jobCoefficient, performanceCoefficient, amount);   // Dirty checking
            }
            total = total.add(amount);
            count++;
        }
        bonusSlipRepository.saveAll(newSlips);

        return new CalculationResultResponse(
                period.getId(), period.getName(), rule.getVersionName(), count, total, skipped);
    }
}
