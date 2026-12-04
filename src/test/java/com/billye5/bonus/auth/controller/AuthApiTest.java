package com.billye5.bonus.auth.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.billye5.bonus.AbstractIntegrationTest;
import com.billye5.bonus.auth.entity.AppUser;
import com.billye5.bonus.auth.entity.Role;
import com.billye5.bonus.auth.repository.AppUserRepository;
import com.billye5.bonus.organization.entity.Department;
import com.billye5.bonus.organization.entity.Employee;
import com.billye5.bonus.organization.entity.JobGrade;
import com.billye5.bonus.organization.repository.DepartmentRepository;
import com.billye5.bonus.organization.repository.EmployeeRepository;
import com.billye5.bonus.organization.repository.JobGradeRepository;

import com.jayway.jsonpath.JsonPath;

/**
 * 走真正的登入流程：登入拿 token → 帶 token 呼叫 API（用 anonymousMvc，不用預設的 HR 身分）
 *
 *               沒 token   EMPLOYEE   HR
 *   /api/employees   401       403      200
 *   /bonus-slips/me  401       200      403
 */
class AuthApiTest extends AbstractIntegrationTest {

    @Autowired AppUserRepository appUserRepository;
    @Autowired DepartmentRepository departmentRepository;
    @Autowired JobGradeRepository jobGradeRepository;
    @Autowired EmployeeRepository employeeRepository;
    @Autowired PasswordEncoder passwordEncoder;

    @BeforeEach
    void prepareUsers() {
        Department rd = departmentRepository.save(new Department("研發部"));
        JobGrade staff = jobGradeRepository.save(new JobGrade("專員"));
        Employee alice = employeeRepository.save(new Employee("E001", "Alice", rd, staff, LocalDate.of(2024, 1, 1)));

        appUserRepository.save(new AppUser("hr", passwordEncoder.encode("hr-pass"), Role.HR, null));
        appUserRepository.save(new AppUser("alice", passwordEncoder.encode("alice-pass"), Role.EMPLOYEE, alice));
    }

    @Test
    void 沒帶token_回401() throws Exception {
        anonymousMvc.perform(get("/api/employees"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 密碼錯誤_回401() throws Exception {
        anonymousMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username": "hr", "password": "wrong"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("帳號或密碼錯誤"));
    }

    @Test
    void HR登入後_可以查員工() throws Exception {
        String token = login("hr", "hr-pass");

        anonymousMvc.perform(get("/api/employees").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        anonymousMvc.perform(get("/api/bonus-slips/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());                 // HR 沒有綁員工，不能用 /me
    }

    @Test
    void 員工登入後_只能查自己的獎金單() throws Exception {
        String token = login("alice", "alice-pass");

        anonymousMvc.perform(get("/api/employees").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());                 // 有登入（不是 401），但權限不足 → 403
        anonymousMvc.perform(get("/api/bonus-slips/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void 竄改過的token_回401() throws Exception {
        String token = login("alice", "alice-pass");
        String tampered = token.substring(0, token.length() - 2) + "xx";   // 改掉簽章的最後兩個字

        anonymousMvc.perform(get("/api/bonus-slips/me").header("Authorization", "Bearer " + tampered))
                .andExpect(status().isUnauthorized());
    }

    private String login(String username, String password) throws Exception {
        String body = anonymousMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\": \"%s\", \"password\": \"%s\"}".formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accessToken");
    }
}
