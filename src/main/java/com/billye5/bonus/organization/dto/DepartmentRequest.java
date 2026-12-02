package com.billye5.bonus.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartmentRequest(                                  // 新增、修改共用的 JSON 格式
        @NotBlank(message = "部門名稱必填")
        @Size(max = 100, message = "部門名稱不可超過 {max} 字")   // {max} 會被換成 100
        String name) {}
