package com.billye5.bonus.organization.repository;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import com.billye5.bonus.AbstractIntegrationTest;
import com.billye5.bonus.organization.entity.Department;

class DepartmentRepositoryTest extends AbstractIntegrationTest {
    
    @Autowired                                   // 讓 Spring 把真的 Repository 注入進來
    DepartmentRepository departmentRepository;

    @Test
    void 繞過Service直接存同名部門_資料庫UNIQUE會擋下() {
        // 準備：先存一個「研發部」
        departmentRepository.saveAndFlush(new Department("研發部"));

        // 執行＋預期：再存一個同名的，應該丟出例外 撞到UNIQUE
        assertThatThrownBy(() -> departmentRepository.saveAndFlush(new Department("研發部")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
