package com.billye5.bonus.organization;

import java.util.List;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import com.billye5.bonus.common.DuplicateNameException;

@Service
public class DepartmentService {
    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {  // 建構子注入
        this.departmentRepository = departmentRepository;
    }

    @Transactional(readOnly = true)          // 只查詢
    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    @Transactional
    public Department create(String name) {
        if (departmentRepository.existsByName(name)) {
            throw new DuplicateNameException("部門名稱已存在");
        }
        return departmentRepository.save(new Department(name));
    }
}
