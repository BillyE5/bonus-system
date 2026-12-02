package com.billye5.bonus.organization.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.billye5.bonus.common.BadRequestException;
import com.billye5.bonus.organization.repository.EmployeeRepository;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    EmployeeRepository employeeRepository;

    @Mock
    DepartmentService departmentService;

    @Mock
    JobGradeService jobGradeService;

    @InjectMocks
    EmployeeService employeeService;

    @Test
    void 不在白名單的排序欄位丟BadRequest_而且不查資料庫() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("salary"));

        assertThatThrownBy(() -> employeeService.search(null, null, null, pageable))
                .isInstanceOf(BadRequestException.class);
        verify(employeeRepository, never()).search(any(), any(), any(), any());
    }

    @Test
    void 空白關鍵字當作沒填_傳null給Repository() {
        Pageable pageable = PageRequest.of(0, 20, Sort.by("employeeNo"));
        when(employeeRepository.search(null, null, null, pageable)).thenReturn(Page.empty());

        employeeService.search(null, null, "   ", pageable);

        verify(employeeRepository).search(null, null, null, pageable);
    }
}
