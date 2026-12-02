package com.billye5.bonus.organization.repository;

import com.billye5.bonus.organization.entity.Employee;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByDepartmentId(Long departmentId);   // 依 employee.department.id 判斷，Spring Data 自動產生 SQL

    boolean existsByEmployeeNo(String employeeNo);

    @Query ("SELECT e FROM Employee e JOIN FETCH e.department JOIN FETCH e.jobGrade")
    List<Employee> findAllWithDepartmentAndJobGrade();
}
