package com.billye5.bonus.rule.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import com.billye5.bonus.AbstractIntegrationTest;
import com.billye5.bonus.organization.entity.JobGrade;
import com.billye5.bonus.organization.repository.JobGradeRepository;

class BonusRuleApiTest extends AbstractIntegrationTest {

    @Autowired JobGradeRepository jobGradeRepository;

    Long staffId;
    Long managerId;

    @BeforeEach
    void prepareData() {
        staffId = jobGradeRepository.save(new JobGrade("專員")).getId();
        managerId = jobGradeRepository.save(new JobGrade("經理")).getId();
    }

    private String ruleJson(String performancePart) {
        return """
                {
                  "versionName": "2025 版",
                  "startDate": "2025-01-01",
                  "endDate": "2025-12-31",
                  "baseAmount": 30000,
                  "jobGradeCoefficients": [
                    {"jobGradeId": %d, "coefficient": 2.00},
                    {"jobGradeId": %d, "coefficient": 1.00}
                  ],
                  "performanceCoefficients": [%s]
                }
                """.formatted(managerId, staffId, performancePart);
    }

    @Test
    void 新增規則後_查單筆含係數明細() throws Exception {
        String body = ruleJson("""
                {"grade": "D", "coefficient": 0.00}, {"grade": "A", "coefficient": 1.50},
                {"grade": "B", "coefficient": 1.20}, {"grade": "C", "coefficient": 1.00}
                """);
        mockMvc.perform(post("/api/bonus-rules").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/bonus-rules/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobGradeCoefficients", hasSize(2)))
                .andExpect(jsonPath("$.jobGradeCoefficients[0].jobGradeName").value("專員"))   // 依職級 id 排序
                .andExpect(jsonPath("$.performanceCoefficients", hasSize(4)))
                .andExpect(jsonPath("$.performanceCoefficients[0].grade").value("A"));         // 依 A→D 排序
    }

    @Test
    void 績效係數少一級_回400() throws Exception {
        String body = ruleJson("""
                {"grade": "A", "coefficient": 1.50}, {"grade": "B", "coefficient": 1.20},
                {"grade": "C", "coefficient": 1.00}
                """);
        mockMvc.perform(post("/api/bonus-rules").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("績效係數必須包含 A、B、C、D 四個等級"));
    }

    @Test
    void 清單裡的係數是負數_回400並指出是第幾筆() throws Exception {
        String body = ruleJson("""
                {"grade": "A", "coefficient": -1}, {"grade": "B", "coefficient": 1.20},
                {"grade": "C", "coefficient": 1.00}, {"grade": "D", "coefficient": 0.00}
                """);
        mockMvc.perform(post("/api/bonus-rules").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors['performanceCoefficients[0].coefficient']").value("係數不可為負數"));
    }

    @Test
    void 生效期間和現有規則重疊_回409() throws Exception {
        String body = ruleJson("""
                {"grade": "A", "coefficient": 1.50}, {"grade": "B", "coefficient": 1.20},
                {"grade": "C", "coefficient": 1.00}, {"grade": "D", "coefficient": 0.00}
                """);
        mockMvc.perform(post("/api/bonus-rules").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        String overlapping = body.replace("2025 版", "2025 修正版").replace("2025-01-01", "2025-07-01");
        mockMvc.perform(post("/api/bonus-rules").contentType(MediaType.APPLICATION_JSON).content(overlapping))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("生效期間與現有規則重疊"));
    }
}
