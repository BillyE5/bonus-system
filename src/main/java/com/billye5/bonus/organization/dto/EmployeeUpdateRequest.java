package com.billye5.bonus.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EmployeeUpdateRequest(                   // 修改員工：員工編號、到職日不給改
        @NotBlank(message = "姓名必填")
        @Size(max = 100, message = "姓名不可超過 {max} 字")
        String name,

        @NotNull(message = "部門必填")
        Long departmentId,

        @NotNull(message = "職級必填")
        Long jobGradeId) {}
