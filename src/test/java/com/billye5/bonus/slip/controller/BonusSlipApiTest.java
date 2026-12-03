package com.billye5.bonus.slip.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import com.billye5.bonus.AbstractIntegrationTest;
import com.billye5.bonus.organization.entity.Department;
import com.billye5.bonus.organization.entity.Employee;
import com.billye5.bonus.organization.entity.JobGrade;
import com.billye5.bonus.organization.repository.DepartmentRepository;
import com.billye5.bonus.organization.repository.EmployeeRepository;
import com.billye5.bonus.organization.repository.JobGradeRepository;
import com.billye5.bonus.performance.entity.PerformanceGrade;
import com.billye5.bonus.performance.entity.PerformanceReview;
import com.billye5.bonus.performance.repository.PerformanceReviewRepository;
import com.billye5.bonus.period.entity.BonusPeriod;
import com.billye5.bonus.period.repository.BonusPeriodRepository;
import com.billye5.bonus.rule.entity.BonusRule;
import com.billye5.bonus.rule.repository.BonusRuleRepository;
import com.billye5.bonus.slip.entity.BonusSlip;
import com.billye5.bonus.slip.repository.BonusSlipRepository;

/**
 * 情境：規則「2025 版」基數 30000，經理 2.00、專員 1.00，A 1.50、B 1.20、C 1.00、D 0
 *   E001 經理、考績 A → 30000 × 2.00 × 1.50 = 90000 ✅
 *   E002 專員、沒有考績        → 跳過
 *   E003 主任、考績 B，但規則沒有主任係數 → 跳過
 *   E004 已離職                → 不在計算範圍
 */
class BonusSlipApiTest extends AbstractIntegrationTest {

    @Autowired DepartmentRepository departmentRepository;
    @Autowired JobGradeRepository jobGradeRepository;
    @Autowired EmployeeRepository employeeRepository;
    @Autowired BonusPeriodRepository bonusPeriodRepository;
    @Autowired BonusRuleRepository bonusRuleRepository;
    @Autowired PerformanceReviewRepository performanceReviewRepository;
    @Autowired BonusSlipRepository bonusSlipRepository;

    Long periodId;
    PerformanceReview managerReview;

    @BeforeEach
    void prepareData() {
        Department rd = departmentRepository.save(new Department("研發部"));
        JobGrade manager = jobGradeRepository.save(new JobGrade("經理"));
        JobGrade staff = jobGradeRepository.save(new JobGrade("專員"));
        JobGrade supervisor = jobGradeRepository.save(new JobGrade("主任"));

        Employee e1 = employeeRepository.save(new Employee("E001", "陳志明", rd, manager, LocalDate.of(2020, 1, 1)));
        employeeRepository.save(new Employee("E002", "林雅婷", rd, staff, LocalDate.of(2020, 1, 1)));
        Employee e3 = employeeRepository.save(new Employee("E003", "黃俊傑", rd, supervisor, LocalDate.of(2020, 1, 1)));
        Employee e4 = new Employee("E004", "劉冠宇", rd, staff, LocalDate.of(2020, 1, 1));
        e4.resign();
        employeeRepository.save(e4);

        BonusPeriod period = bonusPeriodRepository.save(
                new BonusPeriod("2025 年度", LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)));
        periodId = period.getId();

        BonusRule rule = new BonusRule("2025 版", LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31),
                new BigDecimal("30000"));
        rule.addJobGradeCoefficient(manager, new BigDecimal("2.00"));
        rule.addJobGradeCoefficient(staff, new BigDecimal("1.00"));
        rule.addPerformanceCoefficient(PerformanceGrade.A, new BigDecimal("1.50"));
        rule.addPerformanceCoefficient(PerformanceGrade.B, new BigDecimal("1.20"));
        rule.addPerformanceCoefficient(PerformanceGrade.C, new BigDecimal("1.00"));
        rule.addPerformanceCoefficient(PerformanceGrade.D, new BigDecimal("0.00"));
        bonusRuleRepository.save(rule);

        managerReview = performanceReviewRepository.save(new PerformanceReview(e1, period, PerformanceGrade.A));
        performanceReviewRepository.save(new PerformanceReview(e3, period, PerformanceGrade.B));
    }

    private void calculate() throws Exception {
        mockMvc.perform(post("/api/bonus-slips/calculate").param("periodId", periodId.toString()))
                .andExpect(status().isOk());
    }

    @Test
    void 批次計算_算到的人產生獎金單_算不到的列出原因() throws Exception {
        mockMvc.perform(post("/api/bonus-slips/calculate").param("periodId", periodId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ruleVersionName").value("2025 版"))
                .andExpect(jsonPath("$.calculatedCount").value(1))
                .andExpect(jsonPath("$.totalAmount").value(90000))
                .andExpect(jsonPath("$.skipped", hasSize(2)))
                .andExpect(jsonPath("$.skipped[0].reason").value("沒有考績"));

        mockMvc.perform(get("/api/bonus-slips").param("periodId", periodId.toString()))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].employeeNo").value("E001"))
                .andExpect(jsonPath("$[0].amount").value(90000))
                .andExpect(jsonPath("$[0].jobCoefficient").value(2.00));
    }

    @Test
    void 改考績後重算_更新原本的獎金單而不是多一張() throws Exception {
        calculate();
        managerReview.changeGrade(PerformanceGrade.B);          // 考績 A → B
        performanceReviewRepository.save(managerReview);
        calculate();

        mockMvc.perform(get("/api/bonus-slips").param("periodId", periodId.toString()))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].grade").value("B"))
                .andExpect(jsonPath("$[0].amount").value(72000))     // 30000 × 2.00 × 1.20
                .andExpect(jsonPath("$[0].version").value(1));        // 被更新過一次
    }

    @Test
    void 期間沒有對應規則_回409() throws Exception {
        BonusPeriod future = bonusPeriodRepository.save(
                new BonusPeriod("2030 年度", LocalDate.of(2030, 1, 1), LocalDate.of(2030, 12, 31)));

        mockMvc.perform(post("/api/bonus-slips/calculate").param("periodId", future.getId().toString()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("找不到涵蓋期間「2030 年度」的獎金規則"));
    }

    @Test
    void 樂觀鎖_API帶舊的version修改_回409() throws Exception {
        calculate();
        Long slipId = bonusSlipRepository.findAll().getFirst().getId();
        String json = """
                {"amount": 100000, "version": 0}
                """;

        mockMvc.perform(put("/api/bonus-slips/" + slipId).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.version").value(1));          // 第一個人改成功，version 0 → 1

        mockMvc.perform(put("/api/bonus-slips/" + slipId).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());                   // 第二個人還拿著 version 0
    }

    @Test
    void 樂觀鎖_兩個人同時讀到同一張_後存的會失敗() throws Exception {
        calculate();
        Long slipId = bonusSlipRepository.findAll().getFirst().getId();

        // 兩個人各自讀出同一張（測試方法沒有交易，所以是兩份獨立的物件，version 都是 0）
        BonusSlip byAlice = bonusSlipRepository.findById(slipId).orElseThrow();
        BonusSlip byBob = bonusSlipRepository.findById(slipId).orElseThrow();

        byAlice.adjustAmount(new BigDecimal("100000"));
        bonusSlipRepository.save(byAlice);                      // 成功，資料庫 version 變 1

        byBob.adjustAmount(new BigDecimal("80000"));
        assertThatThrownBy(() -> bonusSlipRepository.save(byBob))   // Bob 手上還是 version 0
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);

        assertThat(bonusSlipRepository.findById(slipId).orElseThrow().getAmount())
                .isEqualByComparingTo("100000");                // Bob 沒有蓋掉 Alice 的修改
    }
}
