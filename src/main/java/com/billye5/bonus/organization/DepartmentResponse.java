package com.billye5.bonus.organization;

public record DepartmentResponse(Long id, String name) {     // API 回傳給前端的格式

    static DepartmentResponse from(Department d) {           // Entity → DTO
        return new DepartmentResponse(d.getId(), d.getName());
    }
}
