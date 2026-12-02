package com.billye5.bonus.organization.dto;

import com.billye5.bonus.organization.entity.Department;

public record DepartmentResponse(Long id, String name) {     // API 回傳給前端的格式

    public static DepartmentResponse from(Department d) {           // Entity → DTO
        return new DepartmentResponse(d.getId(), d.getName());
    }
}
