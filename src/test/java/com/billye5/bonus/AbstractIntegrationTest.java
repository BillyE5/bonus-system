package com.billye5.bonus;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * 整合測試的共同父類別：
 * - 啟動完整的 Spring（Controller → Service → Repository 全部是真的）
 * - 資料庫是 Testcontainers 臨時開的 PostgreSQL
 * - 設定都一樣，Spring 會重複使用同一個 context 和容器，不會每個測試類別都重開
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    protected MockMvc mockMvc;                 // 不用真的開 port，直接把 HTTP 請求送進 Spring MVC

    @BeforeEach
    void resetDatabase() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        // 每個測試前清空資料，測試之間互不影響；RESTART IDENTITY 讓 id 從 1 開始
        jdbcTemplate.execute("TRUNCATE bonus_slip, performance_review, rule_performance, rule_job_grade, bonus_rule, bonus_period, employee, job_grade, department RESTART IDENTITY CASCADE");
    }
}
