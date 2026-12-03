package com.billye5.bonus.period.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.billye5.bonus.AbstractIntegrationTest;

class BonusPeriodApiTest extends AbstractIntegrationTest {

    @Test
    void 新增期間() throws Exception {
        mockMvc.perform(post("/api/bonus-periods").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name": "2025 年度", "startDate": "2025-01-01", "endDate": "2025-12-31"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("2025 年度"));
    }

    @Test
    void 開始日晚於結束日_回400() throws Exception {
        mockMvc.perform(post("/api/bonus-periods").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name": "錯誤期間", "startDate": "2025-12-31", "endDate": "2025-01-01"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("開始日不可晚於結束日"));
    }
}
