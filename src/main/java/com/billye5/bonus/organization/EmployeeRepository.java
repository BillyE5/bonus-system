package com.billye5.bonus.organization;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByDepartmentId(Long departmentId);   // 依 employee.department.id 判斷，Spring Data 自動產生 SQL
}
