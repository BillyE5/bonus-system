package com.billye5.bonus.performance.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.billye5.bonus.AbstractIntegrationTest;
import com.billye5.bonus.organization.entity.Department;
import com.billye5.bonus.organization.entity.Employee;
import com.billye5.bonus.organization.entity.JobGrade;
import com.billye5.bonus.organization.repository.DepartmentRepository;
import com.billye5.bonus.organization.repository.EmployeeRepository;
import com.billye5.bonus.organization.repository.JobGradeRepository;
import com.billye5.bonus.period.entity.BonusPeriod;
import com.billye5.bonus.period.repository.BonusPeriodRepository;

class PerformanceReviewApiTest extends AbstractIntegrationTest {

    @Autowired DepartmentRepository departmentRepository;
    @Autowired JobGradeRepository jobGradeRepository;
    @Autowired EmployeeRepository employeeRepository;
    @Autowired BonusPeriodRepository bonusPeriodRepository;

    Long activeId;
    Long resignedId;
    Long periodId;

    @BeforeEach
    void prepareData() {
        Department rd = departmentRepository.save(new Department("研發部"));
        JobGrade grade = jobGradeRepository.save(new JobGrade("專員"));
        activeId = employeeRepository.save(new Employee("E001", "王小明", rd, grade, LocalDate.of(2024, 1, 1))).getId();
        Employee resigned = new Employee("E002", "林雅婷", rd, grade, LocalDate.of(2024, 1, 1));
        resigned.resign();
        resignedId = employeeRepository.save(resigned).getId();
        periodId = bonusPeriodRepository.save(
                new BonusPeriod("2025 年度", LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31))).getId();
    }

    private String json(Long employeeId) {
        return """
                {"employeeId": %d, "bonusPeriodId": %d, "grade": "A"}
                """.formatted(employeeId, periodId);
    }

    @Test
    void 同一員工同一期間打兩次考績_第二次回409() throws Exception {
        mockMvc.perform(post("/api/performance-reviews").contentType(MediaType.APPLICATION_JSON).content(json(activeId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeName").value("王小明"));

        mockMvc.perform(post("/api/performance-reviews").contentType(MediaType.APPLICATION_JSON).content(json(activeId)))
                .andExpect(status().isConflict());
    }

    @Test
    void 已離職員工不可打考績_回409() throws Exception {
        mockMvc.perform(post("/api/performance-reviews").contentType(MediaType.APPLICATION_JSON).content(json(resignedId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("已離職員工不可新增考績"));
    }
}
