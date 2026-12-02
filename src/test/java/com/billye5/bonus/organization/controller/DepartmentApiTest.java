package com.billye5.bonus.organization.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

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

// 整合測試：從 HTTP 請求一路打到真的 PostgreSQL，驗證狀態碼與錯誤格式
class DepartmentApiTest extends AbstractIntegrationTest {

    @Autowired DepartmentRepository departmentRepository;
    @Autowired JobGradeRepository jobGradeRepository;
    @Autowired EmployeeRepository employeeRepository;

    @Test
    void 新增部門回201() throws Exception {
        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"研發部"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("研發部"));
    }

    @Test
    void 名稱重複回409() throws Exception {
        departmentRepository.save(new Department("研發部"));

        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"研發部"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("部門名稱已存在"));
    }

    @Test
    void 名稱空白回400_並指出是哪個欄位() throws Exception {
        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("部門名稱必填"));
    }

    @Test
    void 查不到回404() throws Exception {
        mockMvc.perform(get("/api/departments/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void 部門底下有員工_刪除回409() throws Exception {
        Department department = departmentRepository.save(new Department("研發部"));
        JobGrade jobGrade = jobGradeRepository.save(new JobGrade("專員"));
        employeeRepository.save(new Employee("E001", "王小明", department, jobGrade, LocalDate.of(2024, 1, 1)));

        mockMvc.perform(delete("/api/departments/{id}", department.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("部門底下還有員工，無法刪除"));
    }
}
