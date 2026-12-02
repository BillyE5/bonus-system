package com.billye5.bonus.organization.dto;

import com.billye5.bonus.organization.entity.Employee;
import com.billye5.bonus.organization.entity.EmployeeStatus;

import java.time.LocalDate;

public record EmployeeResponse(                        // 回傳給前端：關聯攤平成 id + 名稱
        Long id,
        String employeeNo,
        String name,
        Long departmentId,
        String departmentName,
        Long jobGradeId,
        String jobGradeName,
        LocalDate hireDate,
        EmployeeStatus status) {

    public static EmployeeResponse from(Employee e) {
        return new EmployeeResponse(
                e.getId(),
                e.getEmployeeNo(),
                e.getName(),
                e.getDepartment().getId(),
                e.getDepartment().getName(),           // ⚠️ 這裡會觸發延遲載入（LAZY）
                e.getJobGrade().getId(),
                e.getJobGrade().getName(),             // ⚠️ 這裡也是
                e.getHireDate(),
                e.getStatus());
    }
}
