package com.billye5.bonus.organization.service;

import com.billye5.bonus.organization.dto.DepartmentResponse;
import com.billye5.bonus.organization.entity.Department;
import com.billye5.bonus.organization.repository.DepartmentRepository;
import com.billye5.bonus.organization.repository.EmployeeRepository;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.billye5.bonus.common.DuplicateNameException;
import com.billye5.bonus.common.NotFoundException;
import com.billye5.bonus.common.ResourceInUseException;

@Service
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository,
                             EmployeeRepository employeeRepository) {  // 建構子注入
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional(readOnly = true)          // 只查詢
    public List<DepartmentResponse> findAll() {
        return departmentRepository.findAll().stream()
                .map(DepartmentResponse::from)              // 每一筆 Entity 轉成 DTO
                .toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse findById(Long id) {
        return DepartmentResponse.from(getById(id));
    }

    public Department getById(Long id) {                      // 給 EmployeeService 取 Entity 用（不同 package，所以要 public）
        return departmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("找不到部門 id=" + id));   // Optional 沒值就丟 404
    }

    @Transactional
    public DepartmentResponse create(String name) {
        if (departmentRepository.existsByName(name)) {
            throw new DuplicateNameException("部門名稱已存在");
        }
        return DepartmentResponse.from(departmentRepository.save(new Department(name)));
    }

    @Transactional
    public DepartmentResponse update(Long id, String name) {
        Department department = getById(id);
        if (departmentRepository.existsByNameAndIdNot(name, id)) {    // 排除自己，否則名稱沒改也會被當重複
            throw new DuplicateNameException("部門名稱已存在");
        }
        department.rename(name);
        return DepartmentResponse.from(department);   // 不用 save()：交易結束時 JPA 發現欄位變了，自動 UPDATE（dirty checking）
    }

    @Transactional
    public void delete(Long id) {
        Department department = getById(id);
        if (employeeRepository.existsByDepartmentId(id)) {           // 先檢查，避免撞到外鍵變成 500
            throw new ResourceInUseException("部門底下還有員工，無法刪除");
        }
        departmentRepository.delete(department);
    }
}
