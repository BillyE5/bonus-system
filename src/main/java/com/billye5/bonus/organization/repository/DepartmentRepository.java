package com.billye5.bonus.organization.repository;

import com.billye5.bonus.organization.entity.Department;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);   // 名稱相同、但 id 不是自己的

}