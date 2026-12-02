package com.billye5.bonus.organization.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.billye5.bonus.common.InvalidStateException;

// 純單元測試：不啟動 Spring、不連資料庫，只測 Entity 自己的規則（毫秒級）
class EmployeeTest {

    private Employee newEmployee() {
        return new Employee("E001", "王小明", new Department("研發部"), new JobGrade("專員"), LocalDate.of(2024, 1, 1));
    }

    @Test
    void 新員工預設在職() {
        assertThat(newEmployee().getStatus()).isEqualTo(EmployeeStatus.ACTIVE);
    }

    @Test
    void 離職後狀態變成RESIGNED() {
        Employee employee = newEmployee();

        employee.resign();

        assertThat(employee.getStatus()).isEqualTo(EmployeeStatus.RESIGNED);
    }

    @Test
    void 已離職不能再離職() {
        Employee employee = newEmployee();
        employee.resign();

        assertThatThrownBy(employee::resign)
                .isInstanceOf(InvalidStateException.class)
                .hasMessage("員工已離職");
    }
}
