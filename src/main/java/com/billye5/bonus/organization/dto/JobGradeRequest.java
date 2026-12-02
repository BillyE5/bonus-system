package com.billye5.bonus.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JobGradeRequest(                                  // 新增的 JSON 格式
        @NotBlank(message = "職級名稱必填")
        @Size(max = 100, message = "職級名稱不可超過 {max} 字")   // {max} 會被換成 100
        String name) {}
