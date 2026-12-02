package com.billye5.bonus.organization.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.billye5.bonus.common.DuplicateNameException;
import com.billye5.bonus.common.NotFoundException;
import com.billye5.bonus.common.ResourceInUseException;
import com.billye5.bonus.organization.entity.Department;
import com.billye5.bonus.organization.repository.DepartmentRepository;
import com.billye5.bonus.organization.repository.EmployeeRepository;

// Service 單元測試：Repository 用 Mockito 假造（mock），只測 Service 裡的判斷邏輯
@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    DepartmentRepository departmentRepository;     // 假的：回傳什麼由測試決定

    @Mock
    EmployeeRepository employeeRepository;

    @InjectMocks
    DepartmentService departmentService;           // 真的：把上面兩個假物件注入進去

    @Test
    void 查不到部門丟NotFound() {
        when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> departmentService.findById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void 修改成別的部門已用的名稱丟DuplicateName() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(new Department("研發部")));
        when(departmentRepository.existsByNameAndIdNot("業務部", 1L)).thenReturn(true);

        assertThatThrownBy(() -> departmentService.update(1L, "業務部"))
                .isInstanceOf(DuplicateNameException.class);
    }

    @Test
    void 部門底下有員工不能刪() {
        when(departmentRepository.findById(1L)).thenReturn(Optional.of(new Department("研發部")));
        when(employeeRepository.existsByDepartmentId(1L)).thenReturn(true);

        assertThatThrownBy(() -> departmentService.delete(1L))
                .isInstanceOf(ResourceInUseException.class);
        verify(departmentRepository, never()).delete(any());   // 確認「真的沒有」執行刪除
    }
}
