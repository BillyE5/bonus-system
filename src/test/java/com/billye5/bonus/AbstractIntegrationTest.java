package com.billye5.bonus;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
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

    protected MockMvc mockMvc;                 // 預設以 HR 身分發請求（大部分測試在測業務邏輯，不是權限）
    protected MockMvc anonymousMvc;            // 不帶任何身分：測 401、測真正登入流程用

    @BeforeEach
    void resetDatabase() {
        // apply(springSecurity())：讓測試請求也經過 Security Filter Chain，跟正式環境一樣
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .defaultRequest(get("/").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_HR"))))
                .build();
        anonymousMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
        // 每個測試前清空資料，測試之間互不影響；RESTART IDENTITY 讓 id 從 1 開始
        jdbcTemplate.execute("TRUNCATE app_user, bonus_slip, performance_review, rule_performance, rule_job_grade, bonus_rule, bonus_period, employee, job_grade, department RESTART IDENTITY CASCADE");
    }
}
