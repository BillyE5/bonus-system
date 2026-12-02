package com.billye5.bonus.organization.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record EmployeeRequest(                         // 新增員工：前端送進來的 JSON
        @NotBlank(message = "員工編號必填")
        @Size(max = 10, message = "員工編號不可超過 {max} 字")
        String employeeNo,

        @NotBlank(message = "姓名必填")
        @Size(max = 100, message = "姓名不可超過 {max} 字")
        String name,

        @NotNull(message = "部門必填")
        Long departmentId,                             // 前端只送 id，不送整個部門物件

        @NotNull(message = "職級必填")
        Long jobGradeId,

        @NotNull(message = "到職日必填")
        @PastOrPresent(message = "到職日不可晚於今天")
        LocalDate hireDate) {}
