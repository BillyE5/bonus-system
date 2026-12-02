package com.billye5.bonus.organization.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.billye5.bonus.AbstractIntegrationTest;
import com.billye5.bonus.organization.entity.Department;
import com.billye5.bonus.organization.entity.Employee;
import com.billye5.bonus.organization.entity.JobGrade;
import com.billye5.bonus.organization.repository.DepartmentRepository;
import com.billye5.bonus.organization.repository.EmployeeRepository;
import com.billye5.bonus.organization.repository.JobGradeRepository;

class EmployeeApiTest extends AbstractIntegrationTest {

    @Autowired DepartmentRepository departmentRepository;
    @Autowired JobGradeRepository jobGradeRepository;
    @Autowired EmployeeRepository employeeRepository;

    Department rd;
    Employee wang;

    @BeforeEach
    void prepareData() {                         // 研發部 4 人、業務部 3 人，共 7 人
        rd = departmentRepository.save(new Department("研發部"));
        Department sales = departmentRepository.save(new Department("業務部"));
        JobGrade grade = jobGradeRepository.save(new JobGrade("專員"));
        wang = employeeRepository.save(new Employee("E001", "王小明", rd, grade, LocalDate.of(2024, 1, 1)));
        employeeRepository.save(new Employee("E002", "林雅婷", rd, grade, LocalDate.of(2024, 2, 1)));
        employeeRepository.save(new Employee("E003", "黃俊傑", rd, grade, LocalDate.of(2024, 3, 1)));
        employeeRepository.save(new Employee("E004", "張家豪", rd, grade, LocalDate.of(2024, 4, 1)));
        employeeRepository.save(new Employee("E005", "王建宏", sales, grade, LocalDate.of(2024, 5, 1)));
        employeeRepository.save(new Employee("E006", "吳佩珊", sales, grade, LocalDate.of(2024, 6, 1)));
        employeeRepository.save(new Employee("E007", "劉冠宇", sales, grade, LocalDate.of(2024, 7, 1)));
    }

    @Test
    void 分頁_每頁5筆() throws Exception {
        mockMvc.perform(get("/api/employees").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(5)))
                .andExpect(jsonPath("$.page.totalElements").value(7))
                .andExpect(jsonPath("$.page.totalPages").value(2))
                .andExpect(jsonPath("$.content[0].employeeNo").value("E001"))     // 預設依員工編號排序
                .andExpect(jsonPath("$.content[0].departmentName").value("研發部"));
    }

    @Test
    void 不帶任何條件也能查_troubleshooting006的回歸測試() throws Exception {
        mockMvc.perform(get("/api/employees"))     // keyword 是 null：曾經因為 bytea 型別報錯
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(7));
    }

    @Test
    void 依部門篩選() throws Exception {
        mockMvc.perform(get("/api/employees").param("departmentId", rd.getId().toString()))
                .andExpect(jsonPath("$.page.totalElements").value(4));
    }

    @Test
    void 關鍵字比對姓名() throws Exception {
        mockMvc.perform(get("/api/employees").param("keyword", "王"))
                .andExpect(jsonPath("$.page.totalElements").value(2));
    }

    @Test
    void 依到職日新到舊排序() throws Exception {
        mockMvc.perform(get("/api/employees").param("sort", "hireDate,desc"))
                .andExpect(jsonPath("$.content[0].employeeNo").value("E007"));
    }

    @Test
    void 不支援的排序欄位回400() throws Exception {
        mockMvc.perform(get("/api/employees").param("sort", "salary"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 離職兩次_第二次回409() throws Exception {
        mockMvc.perform(post("/api/employees/{id}/resign", wang.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESIGNED"));

        mockMvc.perform(post("/api/employees/{id}/resign", wang.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("員工已離職"));
    }
}
